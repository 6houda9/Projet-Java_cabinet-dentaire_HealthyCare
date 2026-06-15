package ma.emsi.service.patientService.impl;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.common.utils.RepoFactory;
import ma.emsi.entities.modules.patient.Patient;
import ma.emsi.entities.modules.patient.Antecedent;
import ma.emsi.repository.api.PatientRepo;
import ma.emsi.repository.api.AntecedentRepo;
import ma.emsi.service.common.Transaction;
import ma.emsi.service.patientService.api.PatientService;

@Data
@AllArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final RepoFactory<PatientRepo> patientRepoFactory;
    private final RepoFactory<AntecedentRepo> antecedentRepoFactory;

    @Override
    public Patient loadPatientWithAntecedents(Long patientId) {
        return Transaction.initTransaction(cnx -> {
            PatientRepo patientRepo = patientRepoFactory.create(cnx);
            AntecedentRepo antecedentRepo = antecedentRepoFactory.create(cnx);
            
            Patient patient = patientRepo.findById(patientId);
            if (patient != null) {
                List<Antecedent> antecedents = antecedentRepo.findByPatientId(patientId);
                patient.setAntecedents(antecedents);
            }
            return patient;
        });
    }

    @Override
    public Patient createPatient(Patient patient, List<Long> antecedentIds) {
        return Transaction.initTransaction(cnx -> {
            PatientRepo patientRepo = patientRepoFactory.create(cnx);
            AntecedentRepo antecedentRepo = antecedentRepoFactory.create(cnx);
            
            // Vérifier l'unicité de l'email
            if (patient.getEmail() != null && !patient.getEmail().isBlank()) {
                if (patientRepo.existsByEmail(patient.getEmail())) {
                    throw new IllegalArgumentException("Un patient avec cet email existe déjà");
                }
            }
            
            // Vérifier l'unicité du téléphone
            if (patient.getTelephone() != null && !patient.getTelephone().isBlank()) {
                if (patientRepo.existsByTelephone(patient.getTelephone())) {
                    throw new IllegalArgumentException("Un patient avec ce téléphone existe déjà");
                }
            }
            
            patientRepo.create(patient);
            
            // Ajouter les antécédents
            if (antecedentIds != null && !antecedentIds.isEmpty()) {
                for (Long antecedentId : antecedentIds) {
                    antecedentRepo.addAntecedentToPatient(patient.getId(), antecedentId);
                }
            }
            
            // Charger les antécédents dans la même transaction
            List<Antecedent> antecedents = antecedentRepo.findByPatientId(patient.getId());
            patient.setAntecedents(antecedents);
            
            ConsoleLogger.info("Patient créé avec succès: " + patient.getId());
            return patient;
        });
    }

    @Override
    public Patient updatePatient(Patient patient, List<Long> antecedentIds) {
        return Transaction.initTransaction(cnx -> {
            PatientRepo patientRepo = patientRepoFactory.create(cnx);
            AntecedentRepo antecedentRepo = antecedentRepoFactory.create(cnx);
            
            Patient existing = patientRepo.findById(patient.getId());
            if (existing == null) {
                throw new IllegalArgumentException("Patient non trouvé avec l'ID: " + patient.getId());
            }
            
            // Vérifier l'unicité de l'email (si modifié)
            if (patient.getEmail() != null && !patient.getEmail().isBlank()) {
                Patient byEmail = patientRepo.findByEmail(patient.getEmail());
                if (byEmail != null && !byEmail.getId().equals(patient.getId())) {
                    throw new IllegalArgumentException("Un patient avec cet email existe déjà");
                }
            }
            
            // Vérifier l'unicité du téléphone (si modifié)
            if (patient.getTelephone() != null && !patient.getTelephone().isBlank()) {
                Patient byTelephone = patientRepo.findByTelephone(patient.getTelephone());
                if (byTelephone != null && !byTelephone.getId().equals(patient.getId())) {
                    throw new IllegalArgumentException("Un patient avec ce téléphone existe déjà");
                }
            }
            
            patientRepo.update(patient);
            
            // Mettre à jour les antécédents
            if (antecedentIds != null) {
                // Supprimer tous les antécédents existants
                List<Antecedent> currentAntecedents = antecedentRepo.findByPatientId(patient.getId());
                for (Antecedent ant : currentAntecedents) {
                    antecedentRepo.removeAntecedentFromPatient(patient.getId(), ant.getId());
                }
                
                // Ajouter les nouveaux antécédents
                for (Long antecedentId : antecedentIds) {
                    antecedentRepo.addAntecedentToPatient(patient.getId(), antecedentId);
                }
            }
            
            // Charger les antécédents dans la même transaction
            List<Antecedent> antecedents = antecedentRepo.findByPatientId(patient.getId());
            patient.setAntecedents(antecedents);
            
            ConsoleLogger.info("Patient mis à jour avec succès: " + patient.getId());
            return patient;
        });
    }

    @Override
    public List<Patient> searchPatients(String keyword) {
        return Transaction.initTransaction(cnx -> {
            PatientRepo patientRepo = patientRepoFactory.create(cnx);
            
            if (keyword == null || keyword.isBlank()) {
                return patientRepo.findAll();
            }
            
            List<Patient> results = new ArrayList<>();
            results.addAll(patientRepo.searchByNom(keyword));
            results.addAll(patientRepo.searchByPrenom(keyword));
            
            // Éliminer les doublons
            return results.stream().distinct().toList();
        });
    }

    @Override
    public Patient findByEmail(String email) {
        return Transaction.initTransaction(cnx -> {
            PatientRepo patientRepo = patientRepoFactory.create(cnx);
            return patientRepo.findByEmail(email);
        });
    }

    @Override
    public Patient findByTelephone(String telephone) {
        return Transaction.initTransaction(cnx -> {
            PatientRepo patientRepo = patientRepoFactory.create(cnx);
            return patientRepo.findByTelephone(telephone);
        });
    }

    @Override
    public List<Patient> findAllPatients(int page, int size) {
        return Transaction.initTransaction(cnx -> {
            PatientRepo patientRepo = patientRepoFactory.create(cnx);
            // Calculer l'offset : si page commence à 0, utiliser page * size, sinon (page - 1) * size
            int offset = Math.max(0, page * size);
            return patientRepo.findPage(size, offset);
        });
    }

    @Override
    public List<Patient> findByAssurance(ma.emsi.entities.modules.enums.Assurance assurance) {
        return Transaction.initTransaction(cnx -> {
            PatientRepo patientRepo = patientRepoFactory.create(cnx);
            return patientRepo.findByAssurance(assurance);
        });
    }

    @Override
    public void addAntecedentToPatient(Long patientId, Long antecedentId) {
        Transaction.initTransaction(cnx -> {
            PatientRepo patientRepo = patientRepoFactory.create(cnx);
            AntecedentRepo antecedentRepo = antecedentRepoFactory.create(cnx);
            
            Patient patient = patientRepo.findById(patientId);
            if (patient == null) {
                throw new IllegalArgumentException("Patient non trouvé avec l'ID: " + patientId);
            }
            
            Antecedent antecedent = antecedentRepo.findById(antecedentId);
            if (antecedent == null) {
                throw new IllegalArgumentException("Antécédent non trouvé avec l'ID: " + antecedentId);
            }
            
            antecedentRepo.addAntecedentToPatient(patientId, antecedentId);
            ConsoleLogger.info("Antécédent ajouté au patient: " + patientId);
            return null;
        });
    }

    @Override
    public void removeAntecedentFromPatient(Long patientId, Long antecedentId) {
        Transaction.initTransaction(cnx -> {
            AntecedentRepo antecedentRepo = antecedentRepoFactory.create(cnx);
            antecedentRepo.removeAntecedentFromPatient(patientId, antecedentId);
            ConsoleLogger.info("Antécédent retiré du patient: " + patientId);
            return null;
        });
    }

    @Override
    public List<Antecedent> getPatientAntecedents(Long patientId) {
        return Transaction.initTransaction(cnx -> {
            AntecedentRepo antecedentRepo = antecedentRepoFactory.create(cnx);
            return antecedentRepo.findByPatientId(patientId);
        });
    }

    @Override
    public void deletePatient(Long patientId) {
        Transaction.initTransaction(cnx -> {
            PatientRepo patientRepo = patientRepoFactory.create(cnx);
            AntecedentRepo antecedentRepo = antecedentRepoFactory.create(cnx);
            
            // Vérifier que le patient existe
            Patient patient = patientRepo.findById(patientId);
            if (patient == null) {
                throw new IllegalArgumentException("Patient non trouvé avec l'ID: " + patientId);
            }
            
            // Supprimer d'abord les relations avec les antécédents (Many-to-Many)
            List<Antecedent> antecedents = antecedentRepo.findByPatientId(patientId);
            for (Antecedent ant : antecedents) {
                antecedentRepo.removeAntecedentFromPatient(patientId, ant.getId());
            }
            
            // Supprimer le patient
            patientRepo.deleteById(patientId);
            
            ConsoleLogger.info("Patient supprimé avec succès: " + patientId);
            return null;
        });
    }
}
