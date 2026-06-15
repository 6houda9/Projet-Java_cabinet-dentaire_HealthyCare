package ma.emsi.service.cabinetService.api;

import java.time.LocalDateTime;
import java.util.List;
import ma.emsi.entities.modules.cabinet.CabinetMedical;
import ma.emsi.entities.modules.cabinet.Charges;
import ma.emsi.entities.modules.cabinet.Revenues;
import ma.emsi.entities.modules.cabinet.Statistiques;

public interface CabinetService {
    
    /**
     * Trouve tous les cabinets
     */
    List<CabinetMedical> findAllCabinets();
    
    /**
     * Charge un cabinet avec toutes ses données (charges, revenus, statistiques)
     */
    CabinetMedical loadCabinetComplete(Long cabinetId);
    
    /**
     * Crée ou met à jour un cabinet
     */
    CabinetMedical saveCabinet(CabinetMedical cabinet);
    
    /**
     * Supprime un cabinet
     */
    void deleteCabinet(Long cabinetId);
    
    /**
     * Ajoute une charge au cabinet
     */
    Charges addCharge(Long cabinetId, Charges charge);
    
    /**
     * Ajoute un revenu au cabinet
     */
    Revenues addRevenue(Long cabinetId, Revenues revenue);
    
    /**
     * Ajoute une statistique au cabinet
     */
    Statistiques addStatistique(Long cabinetId, Statistiques statistique);
    
    /**
     * Trouve les charges dans une période
     */
    List<Charges> getChargesByPeriod(Long cabinetId, LocalDateTime start, LocalDateTime end);
    
    /**
     * Trouve les revenus dans une période
     */
    List<Revenues> getRevenuesByPeriod(Long cabinetId, LocalDateTime start, LocalDateTime end);
    
    /**
     * Calcule le solde (revenus - charges) d'un cabinet
     */
    Double calculateSolde(Long cabinetId);
}

