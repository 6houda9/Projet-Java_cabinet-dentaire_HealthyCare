package ma.emsi.service.caisseService.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Data;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.common.utils.RepoFactory;
import ma.emsi.mvc.dto.dossierMedicalDtos.FactureDTO;
import ma.emsi.mvc.dto.dossierMedicalDtos.SituationFinanciereDTO;
import ma.emsi.repository.api.FactureRepo;
import ma.emsi.repository.api.SituationFinanciereRepo;
import ma.emsi.repository.api.ConsultationRepo;
import ma.emsi.repository.api.StaffRepo;
import ma.emsi.repository.api.CabinetMedicalRepo;
import ma.emsi.repository.api.RevenuesRepo;
import ma.emsi.service.common.Transaction;
import ma.emsi.service.caisseService.api.CaisseService;
import ma.emsi.service.dossierMedicalService.api.SituationFinanciereService;
import ma.emsi.entities.modules.dossierMedical.Facture;
import ma.emsi.entities.modules.dossierMedical.SituationFinanciere;
import ma.emsi.entities.modules.dossierMedical.Consultation;
import ma.emsi.entities.modules.cabinet.Revenues;
import ma.emsi.entities.modules.cabinet.CabinetMedical;
import ma.emsi.entities.modules.enums.StatutFacture;

@Data
@AllArgsConstructor
public class CaisseServiceImpl implements CaisseService {

    private final RepoFactory<FactureRepo> factureRepoFactory;
    private final RepoFactory<SituationFinanciereRepo> situationFinanciereRepoFactory;
    private final RepoFactory<ConsultationRepo> consultationRepoFactory;
    private final RepoFactory<StaffRepo> staffRepoFactory;
    private final RepoFactory<CabinetMedicalRepo> cabinetRepoFactory;
    private final RepoFactory<RevenuesRepo> revenuesRepoFactory;
    private final SituationFinanciereService situationFinanciereService;

    @Override
    public FactureDTO enregistrerPaiement(Long factureId, BigDecimal montant, String modePaiement, String creePar) {
        return Transaction.initTransaction(cnx -> {
            FactureRepo factureRepo = factureRepoFactory.create(cnx);
            SituationFinanciereRepo situationRepo = situationFinanciereRepoFactory.create(cnx);
            
            Facture facture = factureRepo.findById(factureId);
            if (facture == null) {
                throw new IllegalArgumentException("Facture non trouvée avec l'ID: " + factureId);
            }
            
            // Vérifier que la situationFinanciere est chargée
            if (facture.getSituationFinanciere() == null || facture.getSituationFinanciere().getId() == null) {
                // Si la situationFinanciere n'est pas chargée, la charger depuis la base de données
                // En fait, si elle est null, c'est un problème car elle devrait toujours être présente
                throw new IllegalStateException("La facture n'a pas de situation financière associée. ID facture: " + factureId);
            }
            
            Double nouveauTotalPaye = (facture.getTotalePaye() != null ? facture.getTotalePaye() : 0.0) + montant.doubleValue();
            facture.setTotalePaye(nouveauTotalPaye);
            facture.setReste((facture.getTotaleFacture() != null ? facture.getTotaleFacture() : 0.0) - nouveauTotalPaye);
            
            // Mettre à jour le statut
            if (facture.getReste() <= 0) {
                facture.setStatut(StatutFacture.PAYEE);
            } else {
                facture.setStatut(StatutFacture.PARTIELLEMENT_PAYEE);
            }
            
            facture.setModifiePar(creePar);
            factureRepo.update(facture);
            
            // Mettre à jour la situation financière directement avec le repository
            // Charger la situation financière pour obtenir les totaux actuels
            SituationFinanciere situation = situationRepo.findById(facture.getSituationFinanciere().getId());
            if (situation == null) {
                throw new IllegalStateException("Situation financière introuvable pour situationId=" + facture.getSituationFinanciere().getId());
            }
            
            // Calculer le nouveau total payé pour la situation financière
            double nouveauTotalPayeSituation = (situation.getTotalePaye() != null ? situation.getTotalePaye() : 0.0) + montant.doubleValue();
            
            // Mettre à jour directement avec le repository
            situationRepo.updateTotals(situation.getId(), 
                situation.getTotaleDesActes(), 
                nouveauTotalPayeSituation);
            
            // Créer automatiquement un revenu pour le cabinet
            // Charger le dossier médical depuis la situation financière
            Long situationId = facture.getSituationFinanciere().getId();
            
            // Charger directement le dossier_medical_id depuis la base
            String sqlGetDossierId = "SELECT dossier_medical_id FROM SituationsFinancieres WHERE id = ?";
            Long dossierId = null;
            try (java.sql.PreparedStatement ps = cnx.prepareStatement(sqlGetDossierId)) {
                ps.setLong(1, situationId);
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        dossierId = rs.getLong("dossier_medical_id");
                        if (rs.wasNull()) dossierId = null;
                    }
                }
            }
            
            if (dossierId != null) {
                createRevenueFromPayment(cnx, dossierId, montant, creePar);
            } else {
                ConsoleLogger.warn("Impossible de créer un revenu: dossier médical non trouvé pour la situation financière " + situationId);
            }
            
            // Recharger la facture depuis la base de données pour avoir les données à jour
            Facture factureMiseAJour = factureRepo.findById(factureId);
            if (factureMiseAJour == null) {
                throw new IllegalStateException("Facture introuvable après mise à jour: id=" + factureId);
            }
            
            ConsoleLogger.info("Paiement enregistré pour la facture " + factureId + ": " + montant);
            
            return toFactureDTO(factureMiseAJour);
        });
    }

    @Override
    public List<FactureDTO> getFacturesEnAttente() {
        return Transaction.initTransaction(cnx -> {
            FactureRepo factureRepo = factureRepoFactory.create(cnx);
            List<Facture> factures = factureRepo.findAll().stream()
                .filter(f -> f.getStatut() == StatutFacture.EN_ATTENTE || f.getStatut() == StatutFacture.PARTIELLEMENT_PAYEE)
                .collect(Collectors.toList());
            return factures.stream().map(this::toFactureDTO).collect(Collectors.toList());
        });
    }

    @Override
    public List<FactureDTO> getFacturesByPatient(Long patientId) {
        // TODO: Implémenter si nécessaire une relation directe Patient -> Facture
        // Pour l'instant, on peut utiliser SituationFinanciere -> DossierMedical -> Patient
        return List.of(); // Placeholder
    }

    @Override
    public List<FactureDTO> getFacturesByPeriod(LocalDateTime start, LocalDateTime end) {
        return Transaction.initTransaction(cnx -> {
            FactureRepo factureRepo = factureRepoFactory.create(cnx);
            List<Facture> factures = factureRepo.findAll().stream()
                .filter(f -> {
                    LocalDateTime dateFacture = f.getDateFacture();
                    return dateFacture != null && dateFacture.isAfter(start) && dateFacture.isBefore(end);
                })
                .collect(Collectors.toList());
            return factures.stream().map(this::toFactureDTO).collect(Collectors.toList());
        });
    }

    @Override
    public BigDecimal getTotalEncaissementsJour(LocalDateTime date) {
        LocalDateTime start = date.withHour(0).withMinute(0).withSecond(0);
        LocalDateTime end = date.withHour(23).withMinute(59).withSecond(59);
        
        List<FactureDTO> factures = getFacturesByPeriod(start, end);
        return factures.stream()
            .filter(f -> f.statut() == StatutFacture.PAYEE || f.statut() == StatutFacture.PARTIELLEMENT_PAYEE)
            .map(f -> f.totalePaye() != null ? BigDecimal.valueOf(f.totalePaye()) : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal getTotalEncaissementsMois(int mois, int annee) {
        LocalDateTime start = LocalDateTime.of(annee, mois, 1, 0, 0);
        LocalDateTime end = start.plusMonths(1).minusSeconds(1);
        
        List<FactureDTO> factures = getFacturesByPeriod(start, end);
        return factures.stream()
            .filter(f -> f.statut() == StatutFacture.PAYEE || f.statut() == StatutFacture.PARTIELLEMENT_PAYEE)
            .map(f -> f.totalePaye() != null ? BigDecimal.valueOf(f.totalePaye()) : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public List<SituationFinanciereDTO> getSituationsEnRetard() {
        return Transaction.initTransaction(cnx -> {
            SituationFinanciereRepo situationRepo = situationFinanciereRepoFactory.create(cnx);
            List<ma.emsi.entities.modules.dossierMedical.SituationFinanciere> situations = 
                situationRepo.findAll().stream()
                    .filter(s -> s.getStatut() == ma.emsi.entities.modules.enums.StatutSituationFinanciere.IMPAYE)
                    .collect(Collectors.toList());
            
            return situations.stream()
                .map(s -> new SituationFinanciereDTO(
                    s.getId(),
                    s.getDossierMedical() != null ? s.getDossierMedical().getId() : null,
                    s.getTotaleDesActes(),
                    s.getTotalePaye(),
                    s.getReste(),
                    s.getCredit(),
                    s.getStatut(),
                    s.isEnPromo(),
                    s.getFactures() != null ? s.getFactures().size() : 0
                ))
                .collect(Collectors.toList());
        });
    }

    @Override
    public String genererRecu(Long factureId) {
        return Transaction.initTransaction(cnx -> {
            FactureRepo factureRepo = factureRepoFactory.create(cnx);
            Facture facture = factureRepo.findById(factureId);
            if (facture == null) {
                throw new IllegalArgumentException("Facture non trouvée");
            }
            
            // TODO: Générer un reçu formaté (PDF ou texte)
            return String.format("REÇU DE PAIEMENT\nFacture #%d\nMontant: %s\nDate: %s",
                facture.getId(), facture.getTotalePaye(), facture.getDateFacture());
        });
    }

    /**
     * Crée automatiquement un revenu dans le cabinet lors d'un paiement
     */
    private void createRevenueFromPayment(java.sql.Connection cnx, Long dossierId, BigDecimal montant, String creePar) {
        try {
            ConsultationRepo consultationRepo = consultationRepoFactory.create(cnx);
            StaffRepo staffRepo = staffRepoFactory.create(cnx);
            CabinetMedicalRepo cabinetRepo = cabinetRepoFactory.create(cnx);
            
            // Récupérer la première consultation du dossier pour obtenir le médecin
            List<Consultation> consultations = consultationRepo.findByDossierId(dossierId);
            if (consultations == null || consultations.isEmpty()) {
                ConsoleLogger.warn("Impossible de créer un revenu: aucune consultation trouvée pour le dossier " + dossierId);
                // Utiliser le premier cabinet disponible comme fallback
                List<CabinetMedical> cabinets = cabinetRepo.findAll();
                if (!cabinets.isEmpty()) {
                    createRevenueForCabinet(cnx, cabinets.get(0).getId(), montant, "Paiement", creePar);
                }
                return;
            }
            
            // Récupérer le médecin de la première consultation
            Consultation firstConsultation = consultations.get(0);
            if (firstConsultation.getMedecin() == null || firstConsultation.getMedecin().getId() == null) {
                ConsoleLogger.warn("Impossible de créer un revenu: médecin non trouvé pour la consultation " + firstConsultation.getId());
                // Utiliser le premier cabinet disponible comme fallback
                List<CabinetMedical> cabinets = cabinetRepo.findAll();
                if (!cabinets.isEmpty()) {
                    createRevenueForCabinet(cnx, cabinets.get(0).getId(), montant, "Paiement", creePar);
                }
                return;
            }
            
            Long medecinId = firstConsultation.getMedecin().getId();
            
            // Récupérer directement le cabinet_id depuis Staffs
            String sqlGetCabinetId = "SELECT cabinet_id FROM Staffs WHERE id = ?";
            Long cabinetId = null;
            try (java.sql.PreparedStatement ps = cnx.prepareStatement(sqlGetCabinetId)) {
                ps.setLong(1, medecinId);
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        cabinetId = rs.getLong("cabinet_id");
                        if (rs.wasNull()) cabinetId = null;
                    }
                }
            }
            
            if (cabinetId == null) {
                ConsoleLogger.warn("Impossible de créer un revenu: cabinet non trouvé pour le médecin " + medecinId);
                // Utiliser le premier cabinet disponible comme fallback
                List<CabinetMedical> cabinets = cabinetRepo.findAll();
                if (!cabinets.isEmpty()) {
                    createRevenueForCabinet(cnx, cabinets.get(0).getId(), montant, "Paiement", creePar);
                }
                return;
            }
            
            createRevenueForCabinet(cnx, cabinetId, montant, "Paiement", creePar);
            
        } catch (Exception e) {
            ConsoleLogger.error("Erreur lors de la création automatique du revenu pour le paiement", e);
            e.printStackTrace();
            // Ne pas faire échouer le paiement si la création du revenu échoue
        }
    }
    
    /**
     * Crée un revenu pour un cabinet donné
     */
    private void createRevenueForCabinet(java.sql.Connection cnx, Long cabinetId, BigDecimal montant, String titre, String creePar) {
        try {
            CabinetMedicalRepo cabinetRepo = cabinetRepoFactory.create(cnx);
            RevenuesRepo revenuesRepo = revenuesRepoFactory.create(cnx);
            
            CabinetMedical cabinet = cabinetRepo.findById(cabinetId);
            if (cabinet == null) {
                ConsoleLogger.warn("Cabinet introuvable avec l'ID: " + cabinetId);
                return;
            }
            
            // Créer le revenu
            Revenues revenue = Revenues.builder()
                .cabinet(cabinet)
                .titre(titre)
                .description("Paiement de " + String.format("%.2f MAD", montant.doubleValue()))
                .montant(montant.doubleValue())
                .date(LocalDateTime.now())
                .creePar(creePar)
                .modifiePar(creePar)
                .build();
            
            revenuesRepo.create(revenue);
            ConsoleLogger.info("Revenu créé automatiquement pour le cabinet " + cabinetId + ": " + montant + " MAD");
        } catch (Exception e) {
            ConsoleLogger.error("Erreur lors de la création du revenu pour le cabinet " + cabinetId, e);
            e.printStackTrace();
        }
    }

    private FactureDTO toFactureDTO(Facture facture) {
        String patientNom = null;
        if (facture.getSituationFinanciere() != null && 
            facture.getSituationFinanciere().getDossierMedical() != null &&
            facture.getSituationFinanciere().getDossierMedical().getPatient() != null) {
            patientNom = facture.getSituationFinanciere().getDossierMedical().getPatient().getNom();
        }
        
        return new FactureDTO(
            facture.getId(),
            facture.getSituationFinanciere() != null ? facture.getSituationFinanciere().getId() : null,
            facture.getTotaleFacture() != null ? facture.getTotaleFacture() : 0.0,
            facture.getTotalePaye() != null ? facture.getTotalePaye() : 0.0,
            facture.getReste() != null ? facture.getReste() : 0.0,
            facture.getStatut(),
            facture.getDateFacture(),
            patientNom
        );
    }
}

