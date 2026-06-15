package ma.emsi.service.agendaService.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.common.utils.RepoFactory;
import ma.emsi.entities.modules.agenda.AgendaMensuel;
import ma.emsi.entities.modules.agenda.RDV;
import ma.emsi.entities.modules.enums.Mois;
import ma.emsi.entities.modules.enums.StatutRDV;
import ma.emsi.repository.api.AgendaMensuelRepo;
import ma.emsi.repository.api.RDVRepo;
import ma.emsi.service.common.Transaction;
import ma.emsi.service.agendaService.api.AgendaService;

@Data
@AllArgsConstructor
public class AgendaServiceImpl implements AgendaService {

    private final RepoFactory<AgendaMensuelRepo> agendaRepoFactory;
    private final RepoFactory<RDVRepo> rdvRepoFactory;

    @Override
    public AgendaMensuel getOrCreateAgenda(Long medecinId, Mois mois, Integer annee) {
        return Transaction.initTransaction(cnx -> {
            AgendaMensuelRepo agendaRepo = agendaRepoFactory.create(cnx);
            
            AgendaMensuel agenda = agendaRepo.findByMedecinIdAndMoisAndAnnee(medecinId, mois, annee);
            if (agenda == null) {
                agenda = new AgendaMensuel();
                agenda.setMedecinId(medecinId);
                agenda.setMois(mois);
                agenda.setAnnee(annee);
                agendaRepo.create(agenda);
                ConsoleLogger.info("Nouvel agenda créé pour médecin " + medecinId + " - " + mois + " " + annee);
            }
            return agenda;
        });
    }

    @Override
    public AgendaMensuel loadAgendaWithRDV(Long agendaId) {
        return Transaction.initTransaction(cnx -> {
            AgendaMensuelRepo agendaRepo = agendaRepoFactory.create(cnx);
            RDVRepo rdvRepo = rdvRepoFactory.create(cnx);
            
            AgendaMensuel agenda = agendaRepo.findById(agendaId);
            if (agenda != null) {
                List<RDV> rdvs = rdvRepo.findByAgendaMensuelId(agendaId);
                agenda.setRendezVous(rdvs);
            }
            return agenda;
        });
    }

    @Override
    public RDV planifierRDV(RDV rdv) {
        return Transaction.initTransaction(cnx -> {
            AgendaMensuelRepo agendaRepo = agendaRepoFactory.create(cnx);
            RDVRepo rdvRepo = rdvRepoFactory.create(cnx);
            
            // Vérifier la disponibilité du créneau
            if (!rdvRepo.isCreneauDisponible(rdv.getMedecin().getId(), rdv.getDate(), rdv.getHeure())) {
                throw new IllegalArgumentException("Ce créneau n'est pas disponible");
            }
            
            // S'assurer que l'agenda existe
            AgendaMensuel agenda = agendaRepo.findById(rdv.getAgendaMensuelId());
            if (agenda == null) {
                // Créer l'agenda si nécessaire dans la même transaction
                LocalDate date = rdv.getDate();
                Mois mois = Mois.values()[date.getMonthValue() - 1];
                Integer annee = date.getYear();
                agenda = agendaRepo.findByMedecinIdAndMoisAndAnnee(rdv.getMedecin().getId(), mois, annee);
                if (agenda == null) {
                    agenda = new AgendaMensuel();
                    agenda.setMedecinId(rdv.getMedecin().getId());
                    agenda.setMois(mois);
                    agenda.setAnnee(annee);
                    agendaRepo.create(agenda);
                    ConsoleLogger.info("Nouvel agenda créé pour médecin " + rdv.getMedecin().getId() + " - " + mois + " " + annee);
                }
                rdv.setAgendaMensuelId(agenda.getId());
            }
            
            rdv.setStatut(StatutRDV.PLANIFIE);
            rdvRepo.create(rdv);
            ConsoleLogger.info("RDV planifié avec succès: " + rdv.getId());
            return rdv;
        });
    }

    @Override
    public RDV updateStatutRDV(Long rdvId, StatutRDV nouveauStatut) {
        return Transaction.initTransaction(cnx -> {
            RDVRepo rdvRepo = rdvRepoFactory.create(cnx);
            
            RDV rdv = rdvRepo.findById(rdvId);
            if (rdv == null) {
                throw new IllegalArgumentException("RDV non trouvé avec l'ID: " + rdvId);
            }
            rdv.setStatut(nouveauStatut);
            rdvRepo.update(rdv);
            ConsoleLogger.info("Statut du RDV " + rdvId + " mis à jour: " + nouveauStatut);
            return rdv;
        });
    }

    @Override
    public void annulerRDV(Long rdvId, String raison) {
        Transaction.initTransaction(cnx -> {
            RDVRepo rdvRepo = rdvRepoFactory.create(cnx);
            
            RDV rdv = rdvRepo.findById(rdvId);
            if (rdv == null) {
                throw new IllegalArgumentException("RDV non trouvé avec l'ID: " + rdvId);
            }
            rdv.setStatut(StatutRDV.ANNULE);
            if (raison != null && !raison.isBlank()) {
                rdv.setNoteMedecin((rdv.getNoteMedecin() != null ? rdv.getNoteMedecin() + "\n" : "") + "Annulé: " + raison);
            }
            rdvRepo.update(rdv);
            ConsoleLogger.info("RDV annulé: " + rdvId);
            return null;
        });
    }

    @Override
    public List<RDV> getRDVByMedecinAndDate(Long medecinId, LocalDate date) {
        return Transaction.initTransaction(cnx -> {
            RDVRepo rdvRepo = rdvRepoFactory.create(cnx);
            return rdvRepo.findByMedecinIdAndDate(medecinId, date);
        });
    }

    @Override
    public List<RDV> getRDVByPatient(Long patientId) {
        return Transaction.initTransaction(cnx -> {
            RDVRepo rdvRepo = rdvRepoFactory.create(cnx);
            return rdvRepo.findByPatientId(patientId);
        });
    }

    @Override
    public boolean isCreneauDisponible(Long medecinId, LocalDate date, LocalTime heure) {
        return Transaction.initTransaction(cnx -> {
            RDVRepo rdvRepo = rdvRepoFactory.create(cnx);
            return rdvRepo.isCreneauDisponible(medecinId, date, heure);
        });
    }

    @Override
    public List<RDV> getRDVAVenir(Long medecinId) {
        return Transaction.initTransaction(cnx -> {
            RDVRepo rdvRepo = rdvRepoFactory.create(cnx);
            LocalDate aujourdhui = LocalDate.now();
            
            // Mettre à jour automatiquement les statuts des RDV
            updateRDVStatutsAutomatically(rdvRepo, medecinId);
            
            // Récupérer les RDV d'aujourd'hui et à venir
            // Afficher tous les RDV sauf ceux annulés
            return rdvRepo.findByMedecinIdAndDateBetween(medecinId, aujourdhui, aujourdhui.plusMonths(3))
                .stream()
                .filter(rdv -> rdv.getStatut() != StatutRDV.ANNULE)
                .toList();
        });
    }
    
    /**
     * Met à jour automatiquement les statuts des RDV selon la date et l'heure
     */
    private void updateRDVStatutsAutomatically(RDVRepo rdvRepo, Long medecinId) {
        LocalDate aujourdhui = LocalDate.now();
        LocalTime maintenant = LocalTime.now();
        
        // Récupérer tous les RDV du médecin (d'aujourd'hui et à venir)
        // On ne met à jour que les RDV d'aujourd'hui et futurs pour éviter de modifier les anciens
        List<RDV> rdvs = rdvRepo.findByMedecinIdAndDateBetween(medecinId, aujourdhui, aujourdhui.plusMonths(3));
        
        for (RDV rdv : rdvs) {
            // Ne pas modifier les RDV déjà annulés
            if (rdv.getStatut() == StatutRDV.ANNULE) {
                continue;
            }
            
            LocalDate dateRDV = rdv.getDate();
            LocalTime heureRDV = rdv.getHeure();
            
            StatutRDV nouveauStatut = null;
            
            // Si c'est aujourd'hui
            if (dateRDV.isEqual(aujourdhui)) {
                // Si l'heure est passée de plus de 2 heures, considérer comme terminé
                if (heureRDV != null && maintenant.isAfter(heureRDV.plusHours(2))) {
                    nouveauStatut = StatutRDV.TERMINE;
                }
                // Si l'heure est passée mais moins de 2 heures, considérer comme en cours
                else if (heureRDV != null && maintenant.isAfter(heureRDV)) {
                    nouveauStatut = StatutRDV.EN_ATTENTE;
                }
                // Si l'heure n'est pas encore passée et le statut est PLANIFIE, le confirmer
                else if (rdv.getStatut() == StatutRDV.PLANIFIE && heureRDV != null && maintenant.isBefore(heureRDV.minusMinutes(30))) {
                    // Garder PLANIFIE si c'est plus de 30 minutes avant
                    // Sinon, on pourrait le passer en CONFIRME
                }
            }
            // Pour les dates futures, on ne change pas le statut automatiquement
            
            // Mettre à jour le statut si nécessaire
            if (nouveauStatut != null && rdv.getStatut() != nouveauStatut) {
                rdv.setStatut(nouveauStatut);
                rdv.setModifiePar("SYSTEM");
                rdvRepo.update(rdv);
                ConsoleLogger.info("Statut RDV " + rdv.getId() + " mis à jour automatiquement: " + rdv.getStatut() + " -> " + nouveauStatut);
            }
        }
    }
}
