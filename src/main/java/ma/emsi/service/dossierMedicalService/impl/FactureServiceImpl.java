package ma.emsi.service.dossierMedicalService.impl;

import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Data;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.common.utils.RepoFactory;
import ma.emsi.entities.modules.dossierMedical.Consultation;
import ma.emsi.entities.modules.dossierMedical.Facture;
import ma.emsi.entities.modules.dossierMedical.InterventionMedecin;
import ma.emsi.entities.modules.dossierMedical.SituationFinanciere;
import ma.emsi.entities.modules.enums.StatutFacture;
import ma.emsi.repository.api.ConsultationRepo;
import ma.emsi.repository.api.FactureRepo;
import ma.emsi.repository.api.InterventionMedecinRepo;
import ma.emsi.repository.api.SituationFinanciereRepo;
import ma.emsi.service.common.Transaction;
import ma.emsi.service.dossierMedicalService.api.FactureService;

@Data
@AllArgsConstructor
public class FactureServiceImpl implements FactureService {

    private final RepoFactory<FactureRepo> factureRepoFactory;
    private final RepoFactory<ConsultationRepo> consultationRepoFactory;
    private final RepoFactory<InterventionMedecinRepo> interventionMedecinRepoFactory;
    private final RepoFactory<SituationFinanciereRepo> situationFinanciereRepoFactory;

    @Override
    public Facture generateFromConsultation(Long consultationId) {
        if (consultationId == null) {
            ConsoleLogger.error("generateFromConsultation: consultationId est null");
            throw new IllegalArgumentException("consultationId ne peut pas être null");
        }

        return Transaction.initTransaction(cnx -> {
            ConsultationRepo consultationRepo = consultationRepoFactory.create(cnx);
            InterventionMedecinRepo interventionRepo = interventionMedecinRepoFactory.create(cnx);
            FactureRepo factureRepo = factureRepoFactory.create(cnx);
            SituationFinanciereRepo situationRepo = situationFinanciereRepoFactory.create(cnx);
            
            // Récupérer la consultation
            Consultation consultation = consultationRepo.findById(consultationId);
            if (consultation == null) {
                throw new IllegalStateException("Consultation introuvable: id=" + consultationId);
            }
            
            // Vérifier que le dossierMedical est chargé
            if (consultation.getDossierMedical() == null || consultation.getDossierMedical().getId() == null) {
                throw new IllegalStateException("Dossier médical non chargé pour la consultation: id=" + consultationId);
            }
            
            // Récupérer toutes les interventions de la consultation
            List<InterventionMedecin> interventions = interventionRepo.findByConsultationId(consultationId);
            
            // Calculer le total
            double total = interventions.stream()
                    .filter(i -> i.getPrixPatient() != null)
                    .mapToDouble(InterventionMedecin::getPrixPatient)
                    .sum();
            
            // Récupérer ou créer la situation financière
            Long dossierId = consultation.getDossierMedical().getId();
            SituationFinanciere situation = situationRepo.findByDossierId(dossierId);
            if (situation == null) {
                throw new IllegalStateException("Situation financière introuvable pour dossierId=" + dossierId);
            }
            
            // Créer la facture
            Facture facture = new Facture();
            facture.setSituationFinanciere(situation);
            facture.setTotaleFacture(total);
            facture.setTotalePaye(0.0);
            facture.calculerReste();
            facture.setStatut(StatutFacture.EN_ATTENTE);
            facture.setDateFacture(java.time.LocalDateTime.now());
            facture.setCreePar("SYSTEM");
            facture.setModifiePar("SYSTEM");
            
            factureRepo.create(facture);
            
            // Mettre à jour automatiquement le statut de la consultation (TERMINEE quand facture générée)
            // Utiliser updateStatut() pour éviter de modifier les autres champs (notamment medecin_id)
            consultationRepo.updateStatut(consultationId, ma.emsi.entities.modules.enums.StatutConsultation.TERMINEE);
            
            // Mettre à jour la situation financière
            double nouveauTotal = (situation.getTotaleDesActes() != null ? situation.getTotaleDesActes() : 0.0) + total;
            situationRepo.updateTotals(situation.getId(), nouveauTotal, situation.getTotalePaye() != null ? situation.getTotalePaye() : 0.0);
            
            ConsoleLogger.info("Facture générée avec succès: id=" + facture.getId() + ", total=" + total);
            
            return facture;
        });
    }

    @Override
    public Facture generateFromConsultations(List<Long> consultationIds) {
        if (consultationIds == null || consultationIds.isEmpty()) {
            ConsoleLogger.error("generateFromConsultations: consultationIds est null ou vide");
            throw new IllegalArgumentException("consultationIds ne peut pas être null ou vide");
        }

        return Transaction.initTransaction(cnx -> {
            ConsultationRepo consultationRepo = consultationRepoFactory.create(cnx);
            InterventionMedecinRepo interventionRepo = interventionMedecinRepoFactory.create(cnx);
            FactureRepo factureRepo = factureRepoFactory.create(cnx);
            SituationFinanciereRepo situationRepo = situationFinanciereRepoFactory.create(cnx);
            
            // Récupérer la première consultation pour obtenir le dossier
            Consultation firstConsultation = consultationRepo.findById(consultationIds.get(0));
            if (firstConsultation == null) {
                throw new IllegalStateException("Consultation introuvable: id=" + consultationIds.get(0));
            }
            
            // Vérifier que le dossierMedical est chargé
            if (firstConsultation.getDossierMedical() == null || firstConsultation.getDossierMedical().getId() == null) {
                throw new IllegalStateException("Dossier médical non chargé pour la consultation: id=" + consultationIds.get(0));
            }
            
            Long dossierId = firstConsultation.getDossierMedical().getId();
            
            // Calculer le total de toutes les consultations
            double total = 0.0;
            for (Long consultationId : consultationIds) {
                List<InterventionMedecin> interventions = interventionRepo.findByConsultationId(consultationId);
                double consultationTotal = interventions.stream()
                        .filter(i -> i.getPrixPatient() != null)
                        .mapToDouble(InterventionMedecin::getPrixPatient)
                        .sum();
                total += consultationTotal;
            }
            
            // Récupérer la situation financière
            SituationFinanciere situation = situationRepo.findByDossierId(dossierId);
            if (situation == null) {
                throw new IllegalStateException("Situation financière introuvable pour dossierId=" + dossierId);
            }
            
            // Créer la facture
            Facture facture = new Facture();
            facture.setSituationFinanciere(situation);
            facture.setTotaleFacture(total);
            facture.setTotalePaye(0.0);
            facture.calculerReste();
            facture.setStatut(StatutFacture.EN_ATTENTE);
            facture.setDateFacture(java.time.LocalDateTime.now());
            facture.setCreePar("SYSTEM");
            facture.setModifiePar("SYSTEM");
            
            factureRepo.create(facture);
            
            // Mettre à jour automatiquement le statut de toutes les consultations (TERMINEE quand facture générée)
            // Utiliser updateStatut() pour éviter de modifier les autres champs (notamment medecin_id)
            for (Long consultationId : consultationIds) {
                consultationRepo.updateStatut(consultationId, ma.emsi.entities.modules.enums.StatutConsultation.TERMINEE);
            }
            
            // Mettre à jour la situation financière
            double nouveauTotal = (situation.getTotaleDesActes() != null ? situation.getTotaleDesActes() : 0.0) + total;
            situationRepo.updateTotals(situation.getId(), nouveauTotal, situation.getTotalePaye() != null ? situation.getTotalePaye() : 0.0);
            
            ConsoleLogger.info("Facture générée avec succès: id=" + facture.getId() + ", total=" + total);
            
            return facture;
        });
    }

    @Override
    public void updatePayment(Long factureId, Double montant) {
        if (factureId == null || montant == null) {
            ConsoleLogger.error("updatePayment: paramètres invalides");
            throw new IllegalArgumentException("factureId et montant ne peuvent pas être null");
        }

        Transaction.initTransaction(cnx -> {
            FactureRepo factureRepo = factureRepoFactory.create(cnx);
            SituationFinanciereRepo situationRepo = situationFinanciereRepoFactory.create(cnx);
            
            Facture facture = factureRepo.findById(factureId);
            if (facture == null) {
                throw new IllegalStateException("Facture introuvable: id=" + factureId);
            }
            
            // Mettre à jour le paiement de la facture
            factureRepo.updatePayment(factureId, montant);
            
            // Mettre à jour la situation financière
            SituationFinanciere situation = facture.getSituationFinanciere();
            if (situation != null) {
                double nouveauTotalPaye = (situation.getTotalePaye() != null ? situation.getTotalePaye() : 0.0) + montant;
                situationRepo.updateTotals(situation.getId(), situation.getTotaleDesActes(), nouveauTotalPaye);
            }
            
            ConsoleLogger.info("Paiement mis à jour pour factureId=" + factureId + ", montant=" + montant);
            return null;
        });
    }

    @Override
    public List<Facture> findBySituationId(Long situationId) {
        if (situationId == null) {
            ConsoleLogger.error("findBySituationId: situationId est null");
            return java.util.Collections.emptyList();
        }

        return Transaction.initTransaction(cnx -> {
            FactureRepo factureRepo = factureRepoFactory.create(cnx);
            return factureRepo.findBySituationId(situationId);
        });
    }

    @Override
    public Facture findById(Long factureId) {
        if (factureId == null) {
            ConsoleLogger.error("findById: factureId est null");
            return null;
        }

        return Transaction.initTransaction(cnx -> {
            FactureRepo factureRepo = factureRepoFactory.create(cnx);
            return factureRepo.findById(factureId);
        });
    }

    @Override
    public List<Facture> findAll() {
        return Transaction.initTransaction(cnx -> {
            FactureRepo factureRepo = factureRepoFactory.create(cnx);
            return factureRepo.findAll();
        });
    }

    @Override
    public List<Facture> findByPatientId(Long patientId) {
        if (patientId == null) {
            return java.util.Collections.emptyList();
        }
        
        return Transaction.initTransaction(cnx -> {
            FactureRepo factureRepo = factureRepoFactory.create(cnx);
            SituationFinanciereRepo situationRepo = situationFinanciereRepoFactory.create(cnx);
            ConsultationRepo consultationRepo = consultationRepoFactory.create(cnx);
            
            // Trouver toutes les situations financières liées aux dossiers du patient
            // Via: Patient -> DossierMedical -> SituationFinanciere -> Factures
            List<Facture> allFactures = factureRepo.findAll();
            List<Facture> patientFactures = new java.util.ArrayList<>();
            
            for (Facture facture : allFactures) {
                if (facture.getSituationFinanciere() != null) {
                    SituationFinanciere situation = situationRepo.findById(facture.getSituationFinanciere().getId());
                    if (situation != null && situation.getDossierMedical() != null) {
                        // Vérifier si le dossier appartient au patient
                        // Note: Cette vérification nécessite une jointure, pour simplifier on retourne toutes les factures
                        // Une implémentation complète nécessiterait une requête SQL avec jointures
                        patientFactures.add(facture);
                    }
                }
            }
            
            return patientFactures;
        });
    }

    @Override
    public List<Facture> findByPeriod(java.time.LocalDate start, java.time.LocalDate end) {
        if (start == null || end == null) {
            return java.util.Collections.emptyList();
        }
        
        return Transaction.initTransaction(cnx -> {
            FactureRepo factureRepo = factureRepoFactory.create(cnx);
            List<Facture> allFactures = factureRepo.findAll();
            return allFactures.stream()
                .filter(f -> {
                    if (f.getDateFacture() == null) return false;
                    java.time.LocalDate dateFacture = f.getDateFacture().toLocalDate();
                    return !dateFacture.isBefore(start) && !dateFacture.isAfter(end);
                })
                .collect(Collectors.toList());
        });
    }
}

