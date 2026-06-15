package ma.emsi.repository.api;

import ma.emsi.entities.modules.cabinet.CabinetMedical;
import ma.emsi.repository.api.common.CrudRepo;

public interface CabinetMedicalRepo extends CrudRepo<CabinetMedical, Long> {
    
    /**
     * Trouve le cabinet par email
     */
    CabinetMedical findByEmail(String email);
    
    /**
     * Trouve le cabinet par CIN
     */
    CabinetMedical findByCin(String cin);
    
    /**
     * Vérifie si un cabinet existe par email
     */
    boolean existsByEmail(String email);
    
    /**
     * Vérifie si un cabinet existe par CIN
     */
    boolean existsByCin(String cin);
}

