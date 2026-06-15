package ma.emsi.repository.api;

import java.util.List;
import ma.emsi.entities.modules.dossierMedical.InterventionMedecin;
import ma.emsi.repository.api.common.CrudRepo;

public interface InterventionMedecinRepo extends CrudRepo<InterventionMedecin, Long> {
    
    /**
     * Trouve toutes les interventions d'une consultation
     */
    List<InterventionMedecin> findByConsultationId(Long consultationId);
    
    /**
     * Trouve toutes les interventions d'un acte
     */
    List<InterventionMedecin> findByActeId(Long acteId);
}

