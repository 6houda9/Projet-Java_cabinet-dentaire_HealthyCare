package ma.emsi.repository.api;

import java.time.LocalDateTime;
import java.util.List;
import ma.emsi.entities.modules.cabinet.Revenues;
import ma.emsi.repository.api.common.CrudRepo;

public interface RevenuesRepo extends CrudRepo<Revenues, Long> {
    
    /**
     * Trouve tous les revenus d'un cabinet
     */
    List<Revenues> findByCabinetId(Long cabinetId);
    
    /**
     * Trouve les revenus dans une période
     */
    List<Revenues> findByCabinetIdAndDateBetween(Long cabinetId, LocalDateTime start, LocalDateTime end);
    
    /**
     * Calcule le total des revenus d'un cabinet
     */
    Double sumByCabinetId(Long cabinetId);
}

