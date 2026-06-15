package ma.emsi.repository.api;

import java.util.List;
import ma.emsi.entities.modules.dossierMedical.Prescription;
import ma.emsi.repository.api.common.CrudRepo;

public interface PrescriptionRepo extends CrudRepo<Prescription, Long> {
    
    /**
     * Trouve toutes les prescriptions d'une ordonnance
     */
    List<Prescription> findByOrdonnanceId(Long ordonnanceId);
    
    /**
     * Trouve toutes les prescriptions d'un médicament
     */
    List<Prescription> findByMedicamentId(Long medicamentId);
}

