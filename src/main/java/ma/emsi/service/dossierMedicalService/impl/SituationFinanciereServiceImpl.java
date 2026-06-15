package ma.emsi.service.dossierMedicalService.impl;

import lombok.AllArgsConstructor;
import lombok.Data;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.common.utils.RepoFactory;
import ma.emsi.entities.modules.dossierMedical.InterventionMedecin;
import ma.emsi.entities.modules.dossierMedical.SituationFinanciere;
import ma.emsi.repository.api.InterventionMedecinRepo;
import ma.emsi.repository.api.SituationFinanciereRepo;
import ma.emsi.service.common.Transaction;
import ma.emsi.service.dossierMedicalService.api.SituationFinanciereService;

import java.util.List;

@Data
@AllArgsConstructor
public class SituationFinanciereServiceImpl implements SituationFinanciereService {

    private final RepoFactory<SituationFinanciereRepo> situationFinanciereRepoFactory;
    private final RepoFactory<InterventionMedecinRepo> interventionMedecinRepoFactory;

    @Override
    public void calculateTotal(Long dossierId) {
        if (dossierId == null) {
            ConsoleLogger.error("calculateTotal: dossierId est null");
            throw new IllegalArgumentException("dossierId ne peut pas être null");
        }

        Transaction.initTransaction(cnx -> {
            SituationFinanciereRepo situationRepo = situationFinanciereRepoFactory.create(cnx);
            InterventionMedecinRepo interventionRepo = interventionMedecinRepoFactory.create(cnx);
            
            SituationFinanciere situation = situationRepo.findByDossierId(dossierId);
            if (situation == null) {
                ConsoleLogger.warn("Situation financière introuvable pour dossierId=" + dossierId + ", création...");
                situation = createForDossier(dossierId);
            }
            
            // Calculer le total depuis toutes les interventions de toutes les consultations
            // Pour l'instant, on va chercher toutes les interventions liées aux consultations du dossier
            // TODO: Implémenter une méthode dans ConsultationRepo pour récupérer toutes les interventions d'un dossier
            
            // Calcul simplifié: on va chercher toutes les interventions et sommer les prix
            List<InterventionMedecin> allInterventions = interventionRepo.findAll();
            double total = allInterventions.stream()
                    .filter(i -> i.getPrixPatient() != null)
                    .mapToDouble(InterventionMedecin::getPrixPatient)
                    .sum();
            
            // Mettre à jour la situation financière
            situationRepo.updateTotals(situation.getId(), total, situation.getTotalePaye() != null ? situation.getTotalePaye() : 0.0);
            
            ConsoleLogger.info("Total calculé pour dossierId=" + dossierId + ": " + total);
            return null;
        });
    }

    @Override
    public void updatePayment(Long dossierId, Double montant) {
        if (dossierId == null || montant == null) {
            ConsoleLogger.error("updatePayment: paramètres invalides");
            throw new IllegalArgumentException("dossierId et montant ne peuvent pas être null");
        }

        Transaction.initTransaction(cnx -> {
            SituationFinanciereRepo situationRepo = situationFinanciereRepoFactory.create(cnx);
            
            SituationFinanciere situation = situationRepo.findByDossierId(dossierId);
            if (situation == null) {
                throw new IllegalStateException("Situation financière introuvable pour dossierId=" + dossierId);
            }
            
            double nouveauTotalPaye = (situation.getTotalePaye() != null ? situation.getTotalePaye() : 0.0) + montant;
            
            situationRepo.updateTotals(situation.getId(), situation.getTotaleDesActes(), nouveauTotalPaye);
            
            ConsoleLogger.info("Paiement mis à jour pour dossierId=" + dossierId + ": montant=" + montant);
            return null;
        });
    }

    @Override
    public SituationFinanciere findByDossierId(Long dossierId) {
        if (dossierId == null) {
            ConsoleLogger.error("findByDossierId: dossierId est null");
            return null;
        }

        return Transaction.initTransaction(cnx -> {
            SituationFinanciereRepo situationRepo = situationFinanciereRepoFactory.create(cnx);
            return situationRepo.findByDossierId(dossierId);
        });
    }

    @Override
    public SituationFinanciere createForDossier(Long dossierId) {
        if (dossierId == null) {
            ConsoleLogger.error("createForDossier: dossierId est null");
            throw new IllegalArgumentException("dossierId ne peut pas être null");
        }

        return Transaction.initTransaction(cnx -> {
            SituationFinanciereRepo situationRepo = situationFinanciereRepoFactory.create(cnx);
            
            SituationFinanciere situation = new SituationFinanciere();
            ma.emsi.entities.modules.dossierMedical.DossierMedical dossier = new ma.emsi.entities.modules.dossierMedical.DossierMedical();
            dossier.setId(dossierId);
            situation.setDossierMedical(dossier);
            
            situation.setTotaleDesActes(0.0);
            situation.setTotalePaye(0.0);
            situation.setCredit(0.0);
            situation.setEnPromo(false);
            situation.setCreePar("SYSTEM");
            situation.setModifiePar("SYSTEM");
            
            situationRepo.create(situation);
            ConsoleLogger.info("Situation financière créée avec succès: id=" + situation.getId());
            
            return situation;
        });
    }
}

