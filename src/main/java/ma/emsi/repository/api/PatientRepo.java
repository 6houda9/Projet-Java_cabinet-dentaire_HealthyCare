package ma.emsi.repository.api;

import java.util.List;
import ma.emsi.entities.modules.patient.Patient;
import ma.emsi.repository.api.common.CrudRepo;

public interface PatientRepo extends CrudRepo<Patient, Long> {
    
    /**
     * Recherche de patients par nom (LIKE)
     */
    List<Patient> searchByNom(String keyword);
    
    /**
     * Recherche de patients par prénom (LIKE)
     */
    List<Patient> searchByPrenom(String keyword);
    
    /**
     * Recherche de patients par nom et prénom
     */
    List<Patient> searchByNomAndPrenom(String nom, String prenom);
    
    /**
     * Trouve un patient par email
     */
    Patient findByEmail(String email);
    
    /**
     * Trouve un patient par téléphone
     */
    Patient findByTelephone(String telephone);
    
    /**
     * Vérifie si un patient existe par email
     */
    boolean existsByEmail(String email);
    
    /**
     * Vérifie si un patient existe par téléphone
     */
    boolean existsByTelephone(String telephone);
    
    /**
     * Trouve les patients par assurance
     */
    List<Patient> findByAssurance(ma.emsi.entities.modules.enums.Assurance assurance);
    
    /**
     * Pagination
     */
    List<Patient> findPage(int limit, int offset);
}

