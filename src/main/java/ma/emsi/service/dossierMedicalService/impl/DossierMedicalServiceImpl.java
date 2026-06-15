package ma.emsi.service.dossierMedicalService.impl;

import lombok.AllArgsConstructor;
import lombok.Data;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.common.utils.RepoFactory;
import ma.emsi.entities.modules.dossierMedical.DossierMedical;
import ma.emsi.entities.modules.dossierMedical.SituationFinanciere;
import ma.emsi.entities.modules.enums.StatutSituationFinanciere;
import ma.emsi.repository.api.DossierMedicalRepo;
import ma.emsi.repository.api.SituationFinanciereRepo;
import ma.emsi.service.common.Transaction;
import ma.emsi.service.dossierMedicalService.api.DossierMedicalService;

@Data
@AllArgsConstructor
public class DossierMedicalServiceImpl implements DossierMedicalService {

    private final RepoFactory<DossierMedicalRepo> dossierMedicalRepoFactory;
    private final RepoFactory<SituationFinanciereRepo> situationFinanciereRepoFactory;

    @Override
    public DossierMedical loadByPatientId(Long patientId) {
        if (patientId == null) {
            ConsoleLogger.error("loadByPatientId: patientId est null");
            return null;
        }

        return Transaction.initTransaction(cnx -> {
            DossierMedicalRepo dossierRepo = dossierMedicalRepoFactory.create(cnx);
            
            DossierMedical dossier = dossierRepo.findByPatientId(patientId);
            
            // Si le dossier n'existe pas, on le crée automatiquement
            if (dossier == null) {
                ConsoleLogger.info("Dossier médical introuvable pour patientId=" + patientId + ", création automatique...");
                dossier = createForPatient(patientId);
            }
            
            return dossier;
        });
    }

    @Override
    public DossierMedical loadComplete(Long dossierId) {
        if (dossierId == null) {
            ConsoleLogger.error("loadComplete: dossierId est null");
            return null;
        }

        return Transaction.initTransaction(cnx -> {
            DossierMedicalRepo dossierRepo = dossierMedicalRepoFactory.create(cnx);
            
            // Pour l'instant, on charge juste le dossier de base
            // TODO: Charger avec consultations, ordonnances, certificats, situation financière
            DossierMedical dossier = dossierRepo.loadComplete(dossierId);
            
            return dossier;
        });
    }

    @Override
    public DossierMedical createForPatient(Long patientId) {
        if (patientId == null) {
            ConsoleLogger.error("createForPatient: patientId est null");
            throw new IllegalArgumentException("patientId ne peut pas être null");
        }

        return Transaction.initTransaction(cnx -> {
            DossierMedicalRepo dossierRepo = dossierMedicalRepoFactory.create(cnx);
            SituationFinanciereRepo situationRepo = situationFinanciereRepoFactory.create(cnx);
            
            // Vérifier si un dossier existe déjà
            if (dossierRepo.existsByPatientId(patientId)) {
                ConsoleLogger.warn("Un dossier médical existe déjà pour patientId=" + patientId);
                return dossierRepo.findByPatientId(patientId);
            }
            
            // Créer le dossier médical
            DossierMedical dossier = new DossierMedical();
            dossier.setDateCreation(java.time.LocalDate.now());
            // patient sera chargé séparément si nécessaire
            // Pour l'instant, on utilise juste l'ID
            ma.emsi.entities.modules.patient.Patient patient = new ma.emsi.entities.modules.patient.Patient();
            patient.setId(patientId);
            dossier.setPatient(patient);
            
            dossier.setCreePar("SYSTEM");
            dossier.setModifiePar("SYSTEM");
            
            dossierRepo.create(dossier);
            ConsoleLogger.info("Dossier médical créé avec succès: id=" + dossier.getId() + " pour patientId=" + patientId);
            
            // Créer automatiquement la situation financière
            SituationFinanciere situation = new SituationFinanciere();
            situation.setDossierMedical(dossier);
            situation.setTotaleDesActes(0.0);
            situation.setTotalePaye(0.0);
            situation.setCredit(0.0);
            situation.setStatut(StatutSituationFinanciere.EN_ATTENTE);
            situation.setEnPromo(false);
            situation.setCreePar("SYSTEM");
            situation.setModifiePar("SYSTEM");
            
            situationRepo.create(situation);
            ConsoleLogger.info("Situation financière créée avec succès: id=" + situation.getId());
            
            return dossier;
        });
    }
}

