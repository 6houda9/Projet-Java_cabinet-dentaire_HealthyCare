package ma.emsi.mvc.controllers.otherModules.impl;

import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JPanel;
import lombok.RequiredArgsConstructor;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.mvc.controllers.otherModules.api.PatientsController;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.patientDtos.AntecedentDTO;
import ma.emsi.mvc.dto.patientDtos.CreatePatientRequest;
import ma.emsi.mvc.dto.patientDtos.PatientDTO;
import ma.emsi.mvc.dto.patientDtos.UpdatePatientRequest;
import ma.emsi.mvc.ui.pages.otherPages.PatientsPanel;
import ma.emsi.service.patientService.api.PatientService;
import ma.emsi.entities.modules.patient.Patient;
import ma.emsi.entities.modules.patient.Antecedent;

@RequiredArgsConstructor
public class PatientsControllerImpl implements PatientsController {

    private final PatientService patientService;
    private JPanel cached;

    @Override
    public JPanel getView(UserPrincipal principal) {
        if (cached == null) {
            cached = new PatientsPanel(principal);
        }
        return cached;
    }

    @Override
    public PatientDTO loadPatientById(Long patientId) {
        ConsoleLogger.info("Chargement du patient avec id=" + patientId);
        Patient patient = patientService.loadPatientWithAntecedents(patientId);
        if (patient == null) {
            return null;
        }
        return toDTO(patient);
    }

    @Override
    public List<PatientDTO> searchPatients(String keyword) {
        ConsoleLogger.info("Recherche de patients avec keyword=" + keyword);
        List<Patient> patients = patientService.searchPatients(keyword);
        return patients.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public PatientDTO createPatient(CreatePatientRequest request) {
        ConsoleLogger.info("Création d'un nouveau patient: " + request.nom() + " " + request.prenom());
        Patient patient = new Patient();
        patient.setNom(request.nom());
        patient.setPrenom(request.prenom());
        patient.setAdresse(request.adresse());
        patient.setTelephone(request.telephone());
        patient.setEmail(request.email());
        patient.setDateNaissance(request.dateNaissance());
        patient.setSexe(request.sexe());
        patient.setAssurance(request.assurance());
        patient.setCreePar(request.creePar());
        
        Patient created = patientService.createPatient(patient, request.antecedentIds());
        return toDTO(created);
    }

    @Override
    public PatientDTO updatePatient(UpdatePatientRequest request) {
        ConsoleLogger.info("Mise à jour du patient avec id=" + request.id());
        Patient patient = new Patient();
        patient.setId(request.id());
        patient.setNom(request.nom());
        patient.setPrenom(request.prenom());
        patient.setAdresse(request.adresse());
        patient.setTelephone(request.telephone());
        patient.setEmail(request.email());
        patient.setDateNaissance(request.dateNaissance());
        patient.setSexe(request.sexe());
        patient.setAssurance(request.assurance());
        patient.setModifiePar(request.modifiePar());
        
        Patient updated = patientService.updatePatient(patient, request.antecedentIds());
        return toDTO(updated);
    }

    @Override
    public void deletePatient(Long patientId) {
        ConsoleLogger.info("Suppression du patient avec id=" + patientId);
        patientService.deletePatient(patientId);
    }

    @Override
    public List<PatientDTO> findAllPatients(int page, int size) {
        ConsoleLogger.info("Récupération de tous les patients - page=" + page + ", size=" + size);
        List<Patient> patients = patientService.findAllPatients(page, size);
        return patients.stream().map(this::toDTO).collect(Collectors.toList());
    }

    private PatientDTO toDTO(Patient patient) {
        List<AntecedentDTO> antecedentsDTO = null;
        if (patient.getAntecedents() != null) {
            antecedentsDTO = patient.getAntecedents().stream()
                .map(this::toAntecedentDTO)
                .collect(Collectors.toList());
        }
        
        return PatientDTO.builder()
            .id(patient.getId())
            .nom(patient.getNom())
            .prenom(patient.getPrenom())
            .adresse(patient.getAdresse())
            .telephone(patient.getTelephone())
            .email(patient.getEmail())
            .dateNaissance(patient.getDateNaissance())
            .sexe(patient.getSexe())
            .assurance(patient.getAssurance())
            .dateCreation(patient.getDateCreation())
            .antecedents(antecedentsDTO)
            .build();
    }

    private AntecedentDTO toAntecedentDTO(Antecedent antecedent) {
        return AntecedentDTO.builder()
            .id(antecedent.getId())
            .nom(antecedent.getNom())
            .categorie(antecedent.getCategorie())
            .niveauRisque(antecedent.getNiveauRisque())
            .build();
    }
}
