package ma.emsi.repository.api;

import java.util.List;
import ma.emsi.entities.modules.patient.Antecedent;
import ma.emsi.entities.modules.enums.CategorieAntecedent;
import ma.emsi.entities.modules.enums.NiveauRisque;
import ma.emsi.repository.api.common.CrudRepo;

public interface AntecedentRepo extends CrudRepo<Antecedent, Long> {
    
    /**
     * Trouve les antécédents d'un patient (via table de jointure)
     */
    List<Antecedent> findByPatientId(Long patientId);
    
    /**
     * Trouve les antécédents par catégorie
     */
    List<Antecedent> findByCategorie(CategorieAntecedent categorie);
    
    /**
     * Trouve les antécédents par niveau de risque
     */
    List<Antecedent> findByNiveauRisque(NiveauRisque niveauRisque);
    
    /**
     * Recherche d'antécédents par nom (LIKE)
     */
    List<Antecedent> searchByNom(String keyword);
    
    /**
     * Ajoute un antécédent à un patient (Many-to-Many)
     */
    void addAntecedentToPatient(Long patientId, Long antecedentId);
    
    /**
     * Retire un antécédent d'un patient
     */
    void removeAntecedentFromPatient(Long patientId, Long antecedentId);
    
    /**
     * Vérifie si un antécédent existe par nom
     */
    boolean existsByNom(String nom);
}

