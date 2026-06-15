package ma.emsi.repository.api;

import java.util.List;
import ma.emsi.entities.modules.dossierMedical.DossierMedical;
import ma.emsi.repository.api.common.CrudRepo;

public interface DossierMedicalRepo extends CrudRepo<DossierMedical, Long> {
    
    /**
     * Trouve le dossier médical d'un patient (relation One-to-One)
     */
    DossierMedical findByPatientId(Long patientId);
    
    /**
     * Charge un dossier médical complet avec toutes ses relations
     * (consultations, ordonnances, certificats, situation financière)
     */
    DossierMedical loadComplete(Long dossierId);
    
    /**
     * Vérifie si un patient a déjà un dossier médical
     */
    boolean existsByPatientId(Long patientId);
}

