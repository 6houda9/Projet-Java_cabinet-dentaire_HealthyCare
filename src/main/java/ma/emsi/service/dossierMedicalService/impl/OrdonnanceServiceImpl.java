package ma.emsi.service.dossierMedicalService.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.common.utils.RepoFactory;
import ma.emsi.entities.modules.dossierMedical.Ordonnance;
import ma.emsi.entities.modules.dossierMedical.Prescription;
import ma.emsi.repository.api.OrdonnanceRepo;
import ma.emsi.repository.api.PrescriptionRepo;
import ma.emsi.service.common.Transaction;
import ma.emsi.service.dossierMedicalService.api.OrdonnanceService;

@Data
@AllArgsConstructor
public class OrdonnanceServiceImpl implements OrdonnanceService {

    private final RepoFactory<OrdonnanceRepo> ordonnanceRepoFactory;
    private final RepoFactory<PrescriptionRepo> prescriptionRepoFactory;

    @Override
    public Ordonnance createOrdonnance(Long dossierId, Long medecinId, Ordonnance ordonnance) {
        if (dossierId == null || medecinId == null || ordonnance == null) {
            ConsoleLogger.error("createOrdonnance: paramètres invalides");
            throw new IllegalArgumentException("dossierId, medecinId et ordonnance ne peuvent pas être null");
        }

        return Transaction.initTransaction(cnx -> {
            OrdonnanceRepo ordonnanceRepo = ordonnanceRepoFactory.create(cnx);
            
            // Configurer l'ordonnance
            ma.emsi.entities.modules.dossierMedical.DossierMedical dossier = new ma.emsi.entities.modules.dossierMedical.DossierMedical();
            dossier.setId(dossierId);
            ordonnance.setDossierMedical(dossier);
            
            ma.emsi.entities.modules.users.Medecin medecin = new ma.emsi.entities.modules.users.Medecin();
            medecin.setId(medecinId);
            ordonnance.setMedecin(medecin);
            
            if (ordonnance.getDate() == null) {
                ordonnance.setDate(java.time.LocalDate.now());
            }
            
            ordonnance.setCreePar("SYSTEM");
            ordonnance.setModifiePar("SYSTEM");
            
            ordonnanceRepo.create(ordonnance);
            ConsoleLogger.info("Ordonnance créée avec succès: id=" + ordonnance.getId());
            
            return ordonnance;
        });
    }

    @Override
    public Prescription addPrescription(Long ordonnanceId, Long medicamentId, Prescription prescription) {
        if (ordonnanceId == null || medicamentId == null || prescription == null) {
            ConsoleLogger.error("addPrescription: paramètres invalides");
            throw new IllegalArgumentException("ordonnanceId, medicamentId et prescription ne peuvent pas être null");
        }

        return Transaction.initTransaction(cnx -> {
            PrescriptionRepo prescriptionRepo = prescriptionRepoFactory.create(cnx);
            OrdonnanceRepo ordonnanceRepo = ordonnanceRepoFactory.create(cnx);
            
            // Vérifier que l'ordonnance existe
            Ordonnance ordonnance = ordonnanceRepo.findById(ordonnanceId);
            if (ordonnance == null) {
                throw new IllegalStateException("Ordonnance introuvable: id=" + ordonnanceId);
            }
            
            // Configurer la prescription
            prescription.setOrdonnance(ordonnance);
            ma.emsi.entities.modules.dossierMedical.Medicament medicament = new ma.emsi.entities.modules.dossierMedical.Medicament();
            medicament.setId(medicamentId);
            prescription.setMedicament(medicament);
            
            prescription.setCreePar("SYSTEM");
            prescription.setModifiePar("SYSTEM");
            
            prescriptionRepo.create(prescription);
            ConsoleLogger.info("Prescription ajoutée avec succès: id=" + prescription.getId());
            
            return prescription;
        });
    }

    @Override
    public List<Ordonnance> findByDossierId(Long dossierId) {
        if (dossierId == null) {
            ConsoleLogger.error("findByDossierId: dossierId est null");
            return java.util.Collections.emptyList();
        }

        return Transaction.initTransaction(cnx -> {
            OrdonnanceRepo ordonnanceRepo = ordonnanceRepoFactory.create(cnx);
            return ordonnanceRepo.findByDossierId(dossierId);
        });
    }

    @Override
    public Ordonnance findById(Long ordonnanceId) {
        if (ordonnanceId == null) {
            ConsoleLogger.error("findById: ordonnanceId est null");
            return null;
        }

        return Transaction.initTransaction(cnx -> {
            OrdonnanceRepo ordonnanceRepo = ordonnanceRepoFactory.create(cnx);
            return ordonnanceRepo.findById(ordonnanceId);
        });
    }
}

