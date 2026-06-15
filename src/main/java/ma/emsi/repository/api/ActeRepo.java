package ma.emsi.repository.api;

import java.util.List;
import ma.emsi.entities.modules.dossierMedical.Acte;
import ma.emsi.repository.api.common.CrudRepo;

public interface ActeRepo extends CrudRepo<Acte, Long> {
    
    /**
     * Recherche des actes par catégorie
     */
    List<Acte> findByCategorie(String categorie);
    
    /**
     * Recherche des actes par libellé (LIKE)
     */
    List<Acte> searchByLibelle(String keyword);
    
    /**
     * Vérifie si un acte existe par libellé
     */
    boolean existsByLibelle(String libelle);
}

