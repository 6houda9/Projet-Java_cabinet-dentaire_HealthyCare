package ma.emsi.repository.api;

import java.time.LocalDate;
import java.util.List;
import ma.emsi.entities.modules.cabinet.Statistiques;
import ma.emsi.entities.modules.enums.CategorieStatistique;
import ma.emsi.repository.api.common.CrudRepo;

public interface StatistiquesRepo extends CrudRepo<Statistiques, Long> {
    
    /**
     * Trouve toutes les statistiques d'un cabinet
     */
    List<Statistiques> findByCabinetId(Long cabinetId);
    
    /**
     * Trouve les statistiques par catégorie
     */
    List<Statistiques> findByCabinetIdAndCategorie(Long cabinetId, CategorieStatistique categorie);
    
    /**
     * Trouve les statistiques dans une période
     */
    List<Statistiques> findByCabinetIdAndDateBetween(Long cabinetId, LocalDate start, LocalDate end);
    
    /**
     * Trouve la dernière statistique d'une catégorie
     */
    Statistiques findLatestByCabinetIdAndCategorie(Long cabinetId, CategorieStatistique categorie);
}

