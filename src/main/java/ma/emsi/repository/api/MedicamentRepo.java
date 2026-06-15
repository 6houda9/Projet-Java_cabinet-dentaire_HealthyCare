package ma.emsi.repository.api;

import java.util.List;
import ma.emsi.entities.modules.dossierMedical.Medicament;
import ma.emsi.entities.modules.enums.FormeMedicament;
import ma.emsi.repository.api.common.CrudRepo;

public interface MedicamentRepo extends CrudRepo<Medicament, Long> {
    
    /**
     * Recherche des médicaments par nom (LIKE)
     */
    List<Medicament> searchByNom(String keyword);
    
    /**
     * Recherche des médicaments par forme
     */
    List<Medicament> findByForme(FormeMedicament forme);
    
    /**
     * Recherche des médicaments remboursables
     */
    List<Medicament> findRemboursables();
    
    /**
     * Vérifie si un médicament existe par nom
     */
    boolean existsByNom(String nom);
}

