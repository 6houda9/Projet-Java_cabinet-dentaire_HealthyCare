-- ==========================================================
-- Migration Script: Adding DELETE CASCADE to Foreign Keys
-- ==========================================================
-- This script modifies existing foreign key constraints to use ON DELETE CASCADE
-- Run this script after the initial schema.sql has been executed
-- ==========================================================

-- Disable foreign key checks temporarily
SET FOREIGN_KEY_CHECKS = 0;

-- ==========================================================
-- MODULE DOSSIER MEDICAL - Consultations
-- ==========================================================
ALTER TABLE Consultations
    DROP FOREIGN KEY fk_consultation_medecin;

ALTER TABLE Consultations
    ADD CONSTRAINT fk_consultation_medecin
        FOREIGN KEY (medecin_id) REFERENCES Medecins(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE;

-- ==========================================================
-- MODULE DOSSIER MEDICAL - InterventionsMedecin
-- ==========================================================
ALTER TABLE InterventionsMedecin
    DROP FOREIGN KEY fk_intervention_acte;

ALTER TABLE InterventionsMedecin
    ADD CONSTRAINT fk_intervention_acte
        FOREIGN KEY (acte_id) REFERENCES Actes(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE;

-- ==========================================================
-- MODULE DOSSIER MEDICAL - Ordonnances
-- ==========================================================
ALTER TABLE Ordonnances
    DROP FOREIGN KEY fk_ordonnance_medecin;

ALTER TABLE Ordonnances
    ADD CONSTRAINT fk_ordonnance_medecin
        FOREIGN KEY (medecin_id) REFERENCES Medecins(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE;

-- ==========================================================
-- MODULE DOSSIER MEDICAL - Prescriptions
-- ==========================================================
ALTER TABLE Prescriptions
    DROP FOREIGN KEY fk_prescription_medicament;

ALTER TABLE Prescriptions
    ADD CONSTRAINT fk_prescription_medicament
        FOREIGN KEY (medicament_id) REFERENCES Medicaments(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE;

-- ==========================================================
-- MODULE DOSSIER MEDICAL - Certificats
-- ==========================================================
ALTER TABLE Certificats
    DROP FOREIGN KEY fk_certificat_medecin;

ALTER TABLE Certificats
    ADD CONSTRAINT fk_certificat_medecin
        FOREIGN KEY (medecin_id) REFERENCES Medecins(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE;

-- ==========================================================
-- MODULE AGENDA - RDV
-- ==========================================================
ALTER TABLE RDV
    DROP FOREIGN KEY fk_rdv_patient;

ALTER TABLE RDV
    ADD CONSTRAINT fk_rdv_patient
        FOREIGN KEY (patient_id) REFERENCES Patients(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE;

ALTER TABLE RDV
    DROP FOREIGN KEY fk_rdv_medecin;

ALTER TABLE RDV
    ADD CONSTRAINT fk_rdv_medecin
        FOREIGN KEY (medecin_id) REFERENCES Medecins(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE;

-- Note: fk_rdv_dossier remains ON DELETE SET NULL (intentional)
-- Note: fk_staff_cabinet remains ON DELETE SET NULL (intentional)

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;

-- ==========================================================
-- Migration completed successfully
-- ==========================================================

