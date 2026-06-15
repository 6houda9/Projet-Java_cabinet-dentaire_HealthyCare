package ma.emsi.mvc.controllers.otherModules.api;

import javax.swing.*;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.dossierMedicalDtos.CreateConsultationRequest;
import ma.emsi.mvc.dto.dossierMedicalDtos.AddInterventionRequest;
import ma.emsi.entities.modules.dossierMedical.DossierMedical;

public interface DossiersController {
    JPanel getView(UserPrincipal principal);
    JPanel getView(UserPrincipal principal, Long patientId);
    
    // Méthodes pour les actions
    void onCreateConsultation(CreateConsultationRequest request);
    void onAddIntervention(AddInterventionRequest request);
    void onViewDossier(Long dossierId);
    DossierMedical loadDossierByPatientId(Long patientId);
}
