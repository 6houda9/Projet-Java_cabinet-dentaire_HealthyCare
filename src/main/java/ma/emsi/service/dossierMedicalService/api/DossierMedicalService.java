package ma.emsi.service.dossierMedicalService.api;

import ma.emsi.entities.modules.dossierMedical.DossierMedical;

public interface DossierMedicalService {
    
    /**
     * Charge le dossier médical d'un patient (crée s'il n'existe pas)
     */
    DossierMedical loadByPatientId(Long patientId);
    
    /**
     * Charge un dossier médical complet avec toutes ses relations
     */
    DossierMedical loadComplete(Long dossierId);
    
    /**
     * Crée un nouveau dossier médical pour un patient
     */
    DossierMedical createForPatient(Long patientId);
}

