package ma.emsi.service.dossierMedicalService.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.common.utils.RepoFactory;
import ma.emsi.entities.modules.dossierMedical.Consultation;
import ma.emsi.entities.modules.dossierMedical.DossierMedical;
import ma.emsi.entities.modules.dossierMedical.InterventionMedecin;
import ma.emsi.entities.modules.enums.StatutConsultation;
import ma.emsi.repository.api.ConsultationRepo;
import ma.emsi.repository.api.DossierMedicalRepo;
import ma.emsi.repository.api.InterventionMedecinRepo;
import ma.emsi.service.common.Transaction;
import ma.emsi.service.dossierMedicalService.api.ConsultationService;

@Data
@AllArgsConstructor
public class ConsultationServiceImpl implements ConsultationService {

    private final RepoFactory<ConsultationRepo> consultationRepoFactory;
    private final RepoFactory<DossierMedicalRepo> dossierMedicalRepoFactory;
    private final RepoFactory<InterventionMedecinRepo> interventionMedecinRepoFactory;
    private final ma.emsi.service.dossierMedicalService.api.ConsultationFormValidator validator;

    @Override
    public Consultation createConsultation(Long dossierId, Long medecinId, Consultation consultation) {
        if (dossierId == null || medecinId == null || consultation == null) {
            ConsoleLogger.error("createConsultation: paramètres invalides");
            throw new IllegalArgumentException("dossierId, medecinId et consultation ne peuvent pas être null");
        }
        
        // Validation (si validator est disponible)
        if (validator != null) {
            ma.emsi.mvc.dto.dossierMedicalDtos.CreateConsultationRequest request = 
                new ma.emsi.mvc.dto.dossierMedicalDtos.CreateConsultationRequest(
                    dossierId, medecinId, consultation.getDateConsultation(), 
                    consultation.getStatut(), consultation.getObservationMedecin()
                );
            var errors = validator.validate(request);
            if (!errors.isEmpty()) {
                ConsoleLogger.warn("Erreurs de validation: " + errors);
                throw new IllegalArgumentException("Erreurs de validation: " + errors.values());
            }
        }

        return Transaction.initTransaction(cnx -> {
            ConsultationRepo consultationRepo = consultationRepoFactory.create(cnx);
            DossierMedicalRepo dossierRepo = dossierMedicalRepoFactory.create(cnx);
            
            // Vérifier que le dossier existe
            DossierMedical dossier = dossierRepo.findById(dossierId);
            if (dossier == null) {
                throw new IllegalStateException("Dossier médical introuvable: id=" + dossierId);
            }
            
            // Configurer la consultation
            consultation.setDossierMedical(dossier);
            ma.emsi.entities.modules.users.Medecin medecin = new ma.emsi.entities.modules.users.Medecin();
            medecin.setId(medecinId);
            consultation.setMedecin(medecin);
            
            if (consultation.getDateConsultation() == null) {
                consultation.setDateConsultation(java.time.LocalDate.now());
            }
            
            if (consultation.getStatut() == null) {
                consultation.setStatut(StatutConsultation.PLANIFIEE);
            }
            
            consultation.setCreePar("SYSTEM");
            consultation.setModifiePar("SYSTEM");
            
            consultationRepo.create(consultation);
            ConsoleLogger.info("Consultation créée avec succès: id=" + consultation.getId());
            
            return consultation;
        });
    }

    @Override
    public InterventionMedecin addIntervention(Long consultationId, Long acteId, InterventionMedecin intervention) {
        if (consultationId == null || acteId == null || intervention == null) {
            ConsoleLogger.error("addIntervention: paramètres invalides");
            throw new IllegalArgumentException("consultationId, acteId et intervention ne peuvent pas être null");
        }

        return Transaction.initTransaction(cnx -> {
            InterventionMedecinRepo interventionRepo = interventionMedecinRepoFactory.create(cnx);
            ConsultationRepo consultationRepo = consultationRepoFactory.create(cnx);
            ma.emsi.repository.api.ActeRepo acteRepo = ma.emsi.config.ApplicationContext.getRepoFactory(ma.emsi.repository.api.ActeRepo.class).create(cnx);
            
            // Vérifier que la consultation existe
            Consultation consultation = consultationRepo.findById(consultationId);
            if (consultation == null) {
                throw new IllegalStateException("Consultation introuvable: id=" + consultationId);
            }
            
            // Vérifier que l'acte existe (fix foreign key constraint)
            ma.emsi.entities.modules.dossierMedical.Acte acte = acteRepo.findById(acteId);
            if (acte == null) {
                throw new IllegalArgumentException("Acte introuvable avec l'ID: " + acteId + ". Veuillez sélectionner un acte valide.");
            }
            
            // Configurer l'intervention
            intervention.setConsultationId(consultationId);
            intervention.setActeId(acteId);
            
            intervention.setCreePar("SYSTEM");
            intervention.setModifiePar("SYSTEM");
            
            interventionRepo.create(intervention);
            ConsoleLogger.info("Intervention créée avec succès: id=" + intervention.getId());
            
            return intervention;
        });
    }

    @Override
    public void updateStatut(Long consultationId, StatutConsultation statut) {
        if (consultationId == null || statut == null) {
            ConsoleLogger.error("updateStatut: paramètres invalides");
            throw new IllegalArgumentException("consultationId et statut ne peuvent pas être null");
        }

        Transaction.initTransaction(cnx -> {
            ConsultationRepo consultationRepo = consultationRepoFactory.create(cnx);
            
            consultationRepo.updateStatut(consultationId, statut);
            ConsoleLogger.info("Statut de consultation mis à jour: consultationId=" + consultationId + ", statut=" + statut);
            return null;
        });
    }

    @Override
    public List<Consultation> findByDossierId(Long dossierId) {
        if (dossierId == null) {
            ConsoleLogger.error("findByDossierId: dossierId est null");
            return java.util.Collections.emptyList();
        }

        return Transaction.initTransaction(cnx -> {
            ConsultationRepo consultationRepo = consultationRepoFactory.create(cnx);
            return consultationRepo.findByDossierId(dossierId);
        });
    }

    @Override
    public Consultation findById(Long consultationId) {
        if (consultationId == null) {
            ConsoleLogger.error("findById: consultationId est null");
            return null;
        }

        return Transaction.initTransaction(cnx -> {
            ConsultationRepo consultationRepo = consultationRepoFactory.create(cnx);
            return consultationRepo.findById(consultationId);
        });
    }

    @Override
    public List<Consultation> findByMedecinId(Long medecinId) {
        if (medecinId == null) {
            ConsoleLogger.error("findByMedecinId: medecinId est null");
            return java.util.Collections.emptyList();
        }

        return Transaction.initTransaction(cnx -> {
            ConsultationRepo consultationRepo = consultationRepoFactory.create(cnx);
            return consultationRepo.findByMedecinId(medecinId);
        });
    }
}

