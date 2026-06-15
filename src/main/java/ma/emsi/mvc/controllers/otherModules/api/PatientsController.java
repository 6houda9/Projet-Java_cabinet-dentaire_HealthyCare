package ma.emsi.mvc.controllers.otherModules.api;

import java.util.List;
import javax.swing.JPanel;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.patientDtos.CreatePatientRequest;
import ma.emsi.mvc.dto.patientDtos.PatientDTO;
import ma.emsi.mvc.dto.patientDtos.UpdatePatientRequest;
import ma.emsi.entities.modules.patient.Patient;

public interface PatientsController {
    JPanel getView(UserPrincipal principal);
    
    /**
     * Charge un patient avec ses antécédents
     */
    PatientDTO loadPatientById(Long patientId);
    
    /**
     * Recherche de patients
     */
    List<PatientDTO> searchPatients(String keyword);
    
    /**
     * Crée un nouveau patient
     */
    PatientDTO createPatient(CreatePatientRequest request);
    
    /**
     * Met à jour un patient
     */
    PatientDTO updatePatient(UpdatePatientRequest request);
    
    /**
     * Supprime un patient
     */
    void deletePatient(Long patientId);
    
    /**
     * Trouve tous les patients avec pagination
     */
    List<PatientDTO> findAllPatients(int page, int size);
}


