package ma.emsi.mvc.controllers.otherModules.impl;

import javax.swing.JPanel;
import lombok.RequiredArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.config.ApplicationContext;
import ma.emsi.mvc.controllers.otherModules.api.DossiersController;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.dossierMedicalDtos.AddInterventionRequest;
import ma.emsi.mvc.dto.dossierMedicalDtos.CreateConsultationRequest;
import ma.emsi.mvc.ui.pages.otherPages.DossiersPanel;
import ma.emsi.service.dossierMedicalService.api.ConsultationService;
import ma.emsi.service.dossierMedicalService.api.DossierMedicalService;
import ma.emsi.entities.modules.dossierMedical.DossierMedical;

@RequiredArgsConstructor
public class DossiersControllerImpl implements DossiersController {

    private JPanel cached;
    private Long currentPatientId;

    @Override
    public JPanel getView(UserPrincipal principal) {
        if (cached == null) cached = new DossiersPanel(principal);
        return cached;
    }

    @Override
    public JPanel getView(UserPrincipal principal, Long patientId) {
        this.currentPatientId = patientId;
        // Pour l'instant, on retourne le même panel
        // TODO: Créer un panel spécifique avec les données du patient
        if (cached == null) cached = new DossiersPanel(principal);
        return cached;
    }

    @Override
    public void onCreateConsultation(CreateConsultationRequest request) {
        ConsoleLogger.info("Création de consultation demandée: dossierId=" + request.dossierId());
        try {
            ConsultationService consultationService = ApplicationContext.getBean(ConsultationService.class);
            
            ma.emsi.entities.modules.dossierMedical.Consultation consultation = new ma.emsi.entities.modules.dossierMedical.Consultation();
            consultation.setDateConsultation(request.dateConsultation());
            consultation.setStatut(request.statut());
            consultation.setObservationMedecin(request.observationMedecin());
            
            consultationService.createConsultation(
                request.dossierId(),
                request.medecinId(),
                consultation
            );
            
            ConsoleLogger.info("Consultation créée avec succès: id=" + consultation.getId());
        } catch (Exception e) {
            ConsoleLogger.error("Erreur lors de la création de consultation", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onAddIntervention(AddInterventionRequest request) {
        ConsoleLogger.info("Ajout d'intervention demandé: consultationId=" + request.consultationId());
        try {
            ConsultationService consultationService = ApplicationContext.getBean(ConsultationService.class);
            
            ma.emsi.entities.modules.dossierMedical.InterventionMedecin intervention = new ma.emsi.entities.modules.dossierMedical.InterventionMedecin();
            intervention.setPrixPatient(request.prixPatient());
            intervention.setNumDent(request.numDent());
            
            consultationService.addIntervention(
                request.consultationId(),
                request.acteId(),
                intervention
            );
            
            ConsoleLogger.info("Intervention ajoutée avec succès: id=" + intervention.getId());
        } catch (Exception e) {
            ConsoleLogger.error("Erreur lors de l'ajout d'intervention", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onViewDossier(Long dossierId) {
        ConsoleLogger.info("Affichage du dossier demandé: dossierId=" + dossierId);
        // TODO: Implémenter la navigation vers le dossier
    }

    @Override
    public DossierMedical loadDossierByPatientId(Long patientId) {
        ConsoleLogger.info("Chargement du dossier médical pour patientId=" + patientId);
        try {
            DossierMedicalService dossierService = ApplicationContext.getBean(DossierMedicalService.class);
            return dossierService.loadByPatientId(patientId);
        } catch (Exception e) {
            ConsoleLogger.error("Erreur lors du chargement du dossier médical", e);
            throw new RuntimeException(e);
        }
    }
}
