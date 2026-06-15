package ma.emsi.repository.api;

import java.time.LocalDateTime;
import java.util.List;
import ma.emsi.entities.modules.cabinet.Charges;
import ma.emsi.repository.api.common.CrudRepo;

public interface ChargesRepo extends CrudRepo<Charges, Long> {
    
    /**
     * Trouve toutes les charges d'un cabinet
     */
    List<Charges> findByCabinetId(Long cabinetId);
    
    /**
     * Trouve les charges dans une période
     */
    List<Charges> findByCabinetIdAndDateBetween(Long cabinetId, LocalDateTime start, LocalDateTime end);
    
    /**
     * Calcule le total des charges d'un cabinet
     */
    Double sumByCabinetId(Long cabinetId);
}

