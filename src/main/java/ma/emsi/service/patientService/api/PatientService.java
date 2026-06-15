package ma.emsi.service.patientService.api;

import java.util.List;
import ma.emsi.entities.modules.patient.Patient;
import ma.emsi.entities.modules.patient.Antecedent;

public interface PatientService {
    
    /**
     * Charge un patient avec tous ses antécédents
     */
    Patient loadPatientWithAntecedents(Long patientId);
    
    /**
     * Crée un patient et ses antécédents associés
     */
    Patient createPatient(Patient patient, List<Long> antecedentIds);
    
    /**
     * Met à jour un patient et ses antécédents
     */
    Patient updatePatient(Patient patient, List<Long> antecedentIds);
    
    /**
     * Recherche de patients
     */
    List<Patient> searchPatients(String keyword);
    
    /**
     * Trouve un patient par email
     */
    Patient findByEmail(String email);
    
    /**
     * Trouve un patient par téléphone
     */
    Patient findByTelephone(String telephone);
    
    /**
     * Trouve tous les patients avec pagination
     */
    List<Patient> findAllPatients(int page, int size);
    
    /**
     * Trouve les patients par assurance
     */
    List<Patient> findByAssurance(ma.emsi.entities.modules.enums.Assurance assurance);
    
    /**
     * Ajoute un antécédent à un patient
     */
    void addAntecedentToPatient(Long patientId, Long antecedentId);
    
    /**
     * Retire un antécédent d'un patient
     */
    void removeAntecedentFromPatient(Long patientId, Long antecedentId);
    
    /**
     * Trouve tous les antécédents d'un patient
     */
    List<Antecedent> getPatientAntecedents(Long patientId);
    
    /**
     * Supprime un patient par son ID
     */
    void deletePatient(Long patientId);
}

