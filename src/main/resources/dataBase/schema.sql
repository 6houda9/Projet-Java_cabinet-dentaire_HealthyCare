CREATE TABLE IF NOT EXISTS Utilisateurs (
                                            id BIGINT AUTO_INCREMENT PRIMARY KEY,

                                            prenom     VARCHAR(120)  NOT NULL,
                                            nom        VARCHAR(120)  NOT NULL,
                                            email      VARCHAR(150)  NOT NULL,
                                            adresse    VARCHAR(255),
                                            cin        VARCHAR(30),
                                            tel        VARCHAR(30),
                                            avatar     VARCHAR(255),
                                            sexe ENUM('Homme','Femme') NOT NULL,

                                            login       VARCHAR(80)  NOT NULL,
                                            motDePasse  VARCHAR(255) NOT NULL,

                                            lastLoginDate DATE,
                                            dateNaissance DATE,

    -- Champs communs (BaseEntity)
                                            dateCreation             DATE        NOT NULL DEFAULT (CURRENT_DATE),
                                            dateDerniereModification DATETIME    DEFAULT CURRENT_TIMESTAMP,
                                            creePar                  VARCHAR(80),
                                            modifiePar               VARCHAR(80),

                                            UNIQUE KEY uk_user_email (email),
                                            UNIQUE KEY uk_user_login (login),
                                            UNIQUE KEY uk_user_cin   (cin)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


-- ==========================================================
-- Table Roles
-- ENUM : RoleType { ADMIN, MEDECIN, SECRETAIRE }
-- ==========================================================
CREATE TABLE IF NOT EXISTS Roles (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,

                                     libelle VARCHAR(120) NOT NULL,

                                     type ENUM('ADMIN','MEDECIN','SECRETAIRE') NOT NULL,

    -- Champs BaseEntity
                                     dateCreation             DATE     NOT NULL DEFAULT (CURRENT_DATE),
                                     dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
                                     creePar                  VARCHAR(80),
                                     modifiePar               VARCHAR(80),

                                     UNIQUE KEY uk_role_libelle (libelle),
                                     KEY idx_role_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS Role_Privileges (
                                               role_id BIGINT NOT NULL,
                                               privilege VARCHAR(150) NOT NULL,

                                               PRIMARY KEY (role_id, privilege),

                                               CONSTRAINT fk_privilege_role
                                                   FOREIGN KEY (role_id) REFERENCES Roles(id)
                                                       ON DELETE CASCADE
                                                       ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;




-- ==========================================================
-- Table User_Roles (association Many-to-Many)
-- ==========================================================
CREATE TABLE IF NOT EXISTS Utilisateur_Roles (
                                                 utilisateur_id BIGINT NOT NULL,
                                                 role_id BIGINT NOT NULL,

                                                 PRIMARY KEY (utilisateur_id, role_id),

                                                 CONSTRAINT fk_user_role_user
                                                     FOREIGN KEY (utilisateur_id) REFERENCES Utilisateurs(id)
                                                         ON DELETE CASCADE
                                                         ON UPDATE CASCADE,

                                                 CONSTRAINT fk_user_role_role
                                                     FOREIGN KEY (role_id) REFERENCES Roles(id)
                                                         ON DELETE CASCADE
                                                         ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


-- ==========================================================
-- MODULE CABINET - Table CabinetsMedicaux (créée avant Staffs car référencée)
-- ==========================================================
CREATE TABLE IF NOT EXISTS CabinetsMedicaux (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    nom VARCHAR(255) NOT NULL,
    email VARCHAR(150),
    logo VARCHAR(255),
    adresse VARCHAR(255),
    cin VARCHAR(30),
    tel1 VARCHAR(30),
    tel2 VARCHAR(30),
    siteWeb VARCHAR(255),
    instagram VARCHAR(255),
    facebook VARCHAR(255),
    description TEXT,
    
    -- Champs BaseEntity
    dateCreation DATE NOT NULL DEFAULT (CURRENT_DATE),
    dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
    creePar VARCHAR(80),
    modifiePar VARCHAR(80),
    
    UNIQUE KEY uk_cabinet_email (email),
    UNIQUE KEY uk_cabinet_cin (cin)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


-- ==========================================================
-- Table Staffs (Staff extends Utilisateur)
-- ==========================================================
CREATE TABLE IF NOT EXISTS Staffs (
                                      id BIGINT PRIMARY KEY,

                                      salaire        DECIMAL(12,2),
                                      prime          DECIMAL(12,2),
                                      dateRecrutement DATE,
                                      soldeConge     INT,
                                      cabinet_id    BIGINT,

                                      CONSTRAINT fk_staff_user
                                          FOREIGN KEY (id) REFERENCES Utilisateurs(id)
                                              ON DELETE CASCADE
                                              ON UPDATE CASCADE,
                                      CONSTRAINT fk_staff_cabinet
                                          FOREIGN KEY (cabinet_id) REFERENCES CabinetsMedicaux(id)
                                              ON DELETE SET NULL
                                              ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;




-- ==========================================================
-- Table Admins (Admin extends Staff)
-- ==========================================================
CREATE TABLE IF NOT EXISTS Admins (
                                      id BIGINT PRIMARY KEY,

                                      CONSTRAINT fk_admin_staff
                                          FOREIGN KEY (id) REFERENCES Staffs(id)
                                              ON DELETE CASCADE
                                              ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;




-- ==========================================================
-- Table Medecins (Medecin extends Staff)
-- ==========================================================
CREATE TABLE IF NOT EXISTS Medecins (
                                        id BIGINT PRIMARY KEY,

                                        specialite VARCHAR(150),
                                        agenda_id BIGINT NULL,

                                        CONSTRAINT fk_medecin_staff
                                            FOREIGN KEY (id) REFERENCES Staffs(id)
                                                ON DELETE CASCADE
                                                ON UPDATE CASCADE

    -- FK agenda_id à activer quand ton module Agenda sera créé
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;




-- ==========================================================
-- Table Secretaires (Secretaire extends Staff)
-- ==========================================================
CREATE TABLE IF NOT EXISTS Secretaires
(
    id         BIGINT PRIMARY KEY,

    numCNSS    VARCHAR(50),
    commission DECIMAL(12, 2),

    CONSTRAINT fk_secretaire_staff
        FOREIGN KEY (id) REFERENCES Staffs (id)
            ON DELETE CASCADE
            ON UPDATE CASCADE,

    UNIQUE KEY uk_secretaire_numcnss (numCNSS)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci;


-- ==========================================================
-- MODULE PATIENT
-- ==========================================================

-- Table Patients
CREATE TABLE IF NOT EXISTS Patients (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    nom VARCHAR(120) NOT NULL,
    prenom VARCHAR(120) NOT NULL,
    adresse VARCHAR(255),
    telephone VARCHAR(30),
    email VARCHAR(150),
    dateNaissance DATE,
    sexe ENUM('Homme','Femme') NOT NULL,
    assurance ENUM('CNOPS', 'CNSS', 'Autre', 'Aucune') DEFAULT 'Aucune',
    
    -- Champs BaseEntity
    dateCreation DATE NOT NULL DEFAULT (CURRENT_DATE),
    dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
    creePar VARCHAR(80),
    modifiePar VARCHAR(80),
    
    UNIQUE KEY uk_patient_email (email),
    KEY idx_patient_nom (nom, prenom),
    KEY idx_patient_telephone (telephone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Table Antecedents
CREATE TABLE IF NOT EXISTS Antecedents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    nom VARCHAR(255) NOT NULL,
    categorie ENUM('ALLERGIE', 'MALADIE_CHRONIQUE', 'CONTRE_INDICATION', 'TRAITEMENT_EN_COURS', 
                   'ANTECEDENT_CHIRURGICAL', 'ANTECEDENT_INFECTIEUX', 'ANTECEDENT_DENTAIRE', 
                   'HABITUDE_DE_VIE', 'AUTRE') NOT NULL,
    niveauRisque ENUM('FAIBLE', 'MODERE', 'ELEVE', 'CRITIQUE') NOT NULL DEFAULT 'FAIBLE',
    
    -- Champs BaseEntity
    dateCreation DATE NOT NULL DEFAULT (CURRENT_DATE),
    dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
    creePar VARCHAR(80),
    modifiePar VARCHAR(80),
    
    KEY idx_antecedent_categorie (categorie),
    KEY idx_antecedent_risque (niveauRisque)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Table Patient_Antecedents (Many-to-Many)
CREATE TABLE IF NOT EXISTS Patient_Antecedents (
    patient_id BIGINT NOT NULL,
    antecedent_id BIGINT NOT NULL,
    
    PRIMARY KEY (patient_id, antecedent_id),
    
    CONSTRAINT fk_patient_antecedent_patient
        FOREIGN KEY (patient_id) REFERENCES Patients(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE,
    
    CONSTRAINT fk_patient_antecedent_antecedent
        FOREIGN KEY (antecedent_id) REFERENCES Antecedents(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


-- ==========================================================
-- MODULE DOSSIER MEDICAL - Tables de Catalogue
-- ==========================================================

-- Table Actes (Catalogue des actes médicaux)
CREATE TABLE IF NOT EXISTS Actes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    libelle VARCHAR(255) NOT NULL,
    categorie VARCHAR(150),
    prixBase DECIMAL(12,2),
    
    -- Champs BaseEntity
    dateCreation DATE NOT NULL DEFAULT (CURRENT_DATE),
    dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
    creePar VARCHAR(80),
    modifiePar VARCHAR(80),
    
    UNIQUE KEY uk_acte_libelle (libelle),
    KEY idx_acte_categorie (categorie)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Table Medicaments (Catalogue des médicaments)
CREATE TABLE IF NOT EXISTS Medicaments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    nom VARCHAR(255) NOT NULL,
    laboratoire VARCHAR(150),
    type VARCHAR(100),
    forme ENUM('COMPRIME', 'GELULE', 'SIROP', 'INJECTABLE', 'POMMADE', 'GEL', 'SPRAY', 'SOLUTION', 'SUPPOSITOIRE', 'AUTRE') NOT NULL,
    remboursable BOOLEAN DEFAULT FALSE,
    prixUnitaire DECIMAL(12,2),
    description TEXT,
    
    -- Champs BaseEntity
    dateCreation DATE NOT NULL DEFAULT (CURRENT_DATE),
    dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
    creePar VARCHAR(80),
    modifiePar VARCHAR(80),
    
    UNIQUE KEY uk_medicament_nom (nom),
    KEY idx_medicament_forme (forme)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ==========================================================
-- MODULE DOSSIER MEDICAL - Tables Principales
-- ==========================================================

-- Table DossiersMedicaux (Dossier médical d'un patient)
CREATE TABLE IF NOT EXISTS DossiersMedicaux (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    patient_id BIGINT NOT NULL,
    dateCreation DATE NOT NULL DEFAULT (CURRENT_DATE),
    
    -- Champs BaseEntity
    dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
    creePar VARCHAR(80),
    modifiePar VARCHAR(80),
    
    UNIQUE KEY uk_dossier_patient (patient_id),
    
    CONSTRAINT fk_dossier_patient
        FOREIGN KEY (patient_id) REFERENCES Patients(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Table Consultations
CREATE TABLE IF NOT EXISTS Consultations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    dossier_medical_id BIGINT NOT NULL,
    medecin_id BIGINT NOT NULL,
    dateConsultation DATE NOT NULL,
    statut ENUM('EN_COURS', 'TERMINEE', 'ANNULEE', 'PLANIFIEE') NOT NULL DEFAULT 'PLANIFIEE',
    observationMedecin TEXT,
    
    -- Champs BaseEntity
    dateCreation DATE NOT NULL DEFAULT (CURRENT_DATE),
    dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
    creePar VARCHAR(80),
    modifiePar VARCHAR(80),
    
    KEY idx_consultation_dossier (dossier_medical_id),
    KEY idx_consultation_medecin (medecin_id),
    KEY idx_consultation_date (dateConsultation),
    KEY idx_consultation_statut (statut),
    
    CONSTRAINT fk_consultation_dossier
        FOREIGN KEY (dossier_medical_id) REFERENCES DossiersMedicaux(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE,
    
    CONSTRAINT fk_consultation_medecin
        FOREIGN KEY (medecin_id) REFERENCES Medecins(id)
            ON DELETE RESTRICT
            ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Table InterventionsMedecin
CREATE TABLE IF NOT EXISTS InterventionsMedecin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    consultation_id BIGINT NOT NULL,
    acte_id BIGINT NOT NULL,
    prixPatient DECIMAL(12,2),
    numDent INT,
    
    -- Champs BaseEntity
    dateCreation DATE NOT NULL DEFAULT (CURRENT_DATE),
    dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
    creePar VARCHAR(80),
    modifiePar VARCHAR(80),
    
    KEY idx_intervention_consultation (consultation_id),
    KEY idx_intervention_acte (acte_id),
    
    CONSTRAINT fk_intervention_consultation
        FOREIGN KEY (consultation_id) REFERENCES Consultations(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE,
    
    CONSTRAINT fk_intervention_acte
        FOREIGN KEY (acte_id) REFERENCES Actes(id)
            ON DELETE RESTRICT
            ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Table Ordonnances
CREATE TABLE IF NOT EXISTS Ordonnances (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    dossier_medical_id BIGINT NOT NULL,
    medecin_id BIGINT NOT NULL,
    date DATE NOT NULL,
    
    -- Champs BaseEntity
    dateCreation DATE NOT NULL DEFAULT (CURRENT_DATE),
    dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
    creePar VARCHAR(80),
    modifiePar VARCHAR(80),
    
    KEY idx_ordonnance_dossier (dossier_medical_id),
    KEY idx_ordonnance_medecin (medecin_id),
    KEY idx_ordonnance_date (date),
    
    CONSTRAINT fk_ordonnance_dossier
        FOREIGN KEY (dossier_medical_id) REFERENCES DossiersMedicaux(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE,
    
    CONSTRAINT fk_ordonnance_medecin
        FOREIGN KEY (medecin_id) REFERENCES Medecins(id)
            ON DELETE RESTRICT
            ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Table Prescriptions
CREATE TABLE IF NOT EXISTS Prescriptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    ordonnance_id BIGINT NOT NULL,
    medicament_id BIGINT NOT NULL,
    quantite INT NOT NULL,
    frequence VARCHAR(100),
    dureeEnJours INT,
    
    -- Champs BaseEntity
    dateCreation DATE NOT NULL DEFAULT (CURRENT_DATE),
    dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
    creePar VARCHAR(80),
    modifiePar VARCHAR(80),
    
    KEY idx_prescription_ordonnance (ordonnance_id),
    KEY idx_prescription_medicament (medicament_id),
    
    CONSTRAINT fk_prescription_ordonnance
        FOREIGN KEY (ordonnance_id) REFERENCES Ordonnances(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE,
    
    CONSTRAINT fk_prescription_medicament
        FOREIGN KEY (medicament_id) REFERENCES Medicaments(id)
            ON DELETE RESTRICT
            ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Table Certificats
CREATE TABLE IF NOT EXISTS Certificats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    dossier_medical_id BIGINT NOT NULL,
    medecin_id BIGINT NOT NULL,
    dateDebut DATE NOT NULL,
    dateFin DATE,
    duree INT,
    noteMedecin TEXT,
    
    -- Champs BaseEntity
    dateCreation DATE NOT NULL DEFAULT (CURRENT_DATE),
    dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
    creePar VARCHAR(80),
    modifiePar VARCHAR(80),
    
    KEY idx_certificat_dossier (dossier_medical_id),
    KEY idx_certificat_medecin (medecin_id),
    KEY idx_certificat_dates (dateDebut, dateFin),
    
    CONSTRAINT fk_certificat_dossier
        FOREIGN KEY (dossier_medical_id) REFERENCES DossiersMedicaux(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE,
    
    CONSTRAINT fk_certificat_medecin
        FOREIGN KEY (medecin_id) REFERENCES Medecins(id)
            ON DELETE RESTRICT
            ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ==========================================================
-- MODULE DOSSIER MEDICAL - Tables Financières
-- ==========================================================

-- Table SituationsFinancieres
CREATE TABLE IF NOT EXISTS SituationsFinancieres (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    dossier_medical_id BIGINT NOT NULL,
    totaleDesActes DECIMAL(12,2) DEFAULT 0.00,
    totalePaye DECIMAL(12,2) DEFAULT 0.00,
    credit DECIMAL(12,2) DEFAULT 0.00,
    statut ENUM('SOLDE', 'EN_ATTENTE', 'PARTIELLEMENT_PAYE', 'IMPAYE') NOT NULL DEFAULT 'EN_ATTENTE',
    enPromo BOOLEAN DEFAULT FALSE,
    
    -- Champs BaseEntity
    dateCreation DATE NOT NULL DEFAULT (CURRENT_DATE),
    dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
    creePar VARCHAR(80),
    modifiePar VARCHAR(80),
    
    UNIQUE KEY uk_situation_dossier (dossier_medical_id),
    KEY idx_situation_statut (statut),
    
    CONSTRAINT fk_situation_dossier
        FOREIGN KEY (dossier_medical_id) REFERENCES DossiersMedicaux(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Table Factures
CREATE TABLE IF NOT EXISTS Factures (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    situation_financiere_id BIGINT NOT NULL,
    totaleFacture DECIMAL(12,2) NOT NULL,
    totalePaye DECIMAL(12,2) DEFAULT 0.00,
    reste DECIMAL(12,2),
    statut ENUM('EN_ATTENTE', 'PAYEE', 'PARTIELLEMENT_PAYEE', 'ANNULEE', 'IMPAYEE') NOT NULL DEFAULT 'EN_ATTENTE',
    dateFacture DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Champs BaseEntity
    dateCreation DATE NOT NULL DEFAULT (CURRENT_DATE),
    dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
    creePar VARCHAR(80),
    modifiePar VARCHAR(80),
    
    KEY idx_facture_situation (situation_financiere_id),
    KEY idx_facture_statut (statut),
    KEY idx_facture_date (dateFacture),
    
    CONSTRAINT fk_facture_situation
        FOREIGN KEY (situation_financiere_id) REFERENCES SituationsFinancieres(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ==========================================================
-- MODULE CABINET - Tables (suite)
-- ==========================================================

-- Table Charges
CREATE TABLE IF NOT EXISTS Charges (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    cabinet_id BIGINT NOT NULL,
    titre VARCHAR(255) NOT NULL,
    description TEXT,
    montant DECIMAL(12,2) NOT NULL,
    date DATETIME NOT NULL,
    
    -- Champs BaseEntity
    dateCreation DATE NOT NULL DEFAULT (CURRENT_DATE),
    dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
    creePar VARCHAR(80),
    modifiePar VARCHAR(80),
    
    KEY idx_charges_cabinet (cabinet_id),
    KEY idx_charges_date (date),
    
    CONSTRAINT fk_charges_cabinet
        FOREIGN KEY (cabinet_id) REFERENCES CabinetsMedicaux(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Table Revenues
CREATE TABLE IF NOT EXISTS Revenues (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    cabinet_id BIGINT NOT NULL,
    titre VARCHAR(255) NOT NULL,
    description TEXT,
    montant DECIMAL(12,2) NOT NULL,
    date DATETIME NOT NULL,
    
    -- Champs BaseEntity
    dateCreation DATE NOT NULL DEFAULT (CURRENT_DATE),
    dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
    creePar VARCHAR(80),
    modifiePar VARCHAR(80),
    
    KEY idx_revenues_cabinet (cabinet_id),
    KEY idx_revenues_date (date),
    
    CONSTRAINT fk_revenues_cabinet
        FOREIGN KEY (cabinet_id) REFERENCES CabinetsMedicaux(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Table Statistiques
CREATE TABLE IF NOT EXISTS Statistiques (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    cabinet_id BIGINT NOT NULL,
    nom VARCHAR(255) NOT NULL,
    categorie ENUM('REVENUS', 'PATIENTS', 'CONSULTATIONS', 'RENDEZ_VOUS', 'ACTES', 'CHARGES') NOT NULL,
    chiffre DECIMAL(12,2) NOT NULL,
    dateCalcul DATE NOT NULL,
    
    -- Champs BaseEntity
    dateCreation DATE NOT NULL DEFAULT (CURRENT_DATE),
    dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
    creePar VARCHAR(80),
    modifiePar VARCHAR(80),
    
    KEY idx_statistiques_cabinet (cabinet_id),
    KEY idx_statistiques_categorie (categorie),
    KEY idx_statistiques_date (dateCalcul),
    
    CONSTRAINT fk_statistiques_cabinet
        FOREIGN KEY (cabinet_id) REFERENCES CabinetsMedicaux(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ==========================================================
-- MODULE AGENDA - Tables
-- ==========================================================

-- Table AgendaMensuel
CREATE TABLE IF NOT EXISTS AgendaMensuel (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    medecin_id BIGINT NOT NULL,
    mois ENUM('JANVIER', 'FEVRIER', 'MARS', 'AVRIL', 'MAI', 'JUIN',
               'JUILLET', 'AOUT', 'SEPTEMBRE', 'OCTOBRE', 'NOVEMBRE', 'DECEMBRE') NOT NULL,
    annee INT NOT NULL,
    
    KEY idx_agenda_medecin (medecin_id),
    KEY idx_agenda_mois_annee (mois, annee),
    UNIQUE KEY uk_agenda_medecin_mois_annee (medecin_id, mois, annee),
    
    CONSTRAINT fk_agenda_medecin
        FOREIGN KEY (medecin_id) REFERENCES Medecins(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Table JoursNonDisponibles (Many-to-Many pour AgendaMensuel)
CREATE TABLE IF NOT EXISTS JoursNonDisponibles (
    agenda_mensuel_id BIGINT NOT NULL,
    jour DATE NOT NULL,
    
    PRIMARY KEY (agenda_mensuel_id, jour),
    
    CONSTRAINT fk_jours_non_disponibles_agenda
        FOREIGN KEY (agenda_mensuel_id) REFERENCES AgendaMensuel(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Table RDV
CREATE TABLE IF NOT EXISTS RDV (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    agenda_mensuel_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    medecin_id BIGINT NOT NULL,
    dossier_medical_id BIGINT,
    
    date DATE NOT NULL,
    heure TIME NOT NULL,
    motif VARCHAR(255),
    statut ENUM('PLANIFIE', 'CONFIRME', 'EN_ATTENTE', 'ANNULE', 'TERMINE', 'ABSENT') NOT NULL DEFAULT 'PLANIFIE',
    noteMedecin TEXT,
    
    -- Champs BaseEntity
    dateCreation DATE NOT NULL DEFAULT (CURRENT_DATE),
    dateDerniereModification DATETIME DEFAULT CURRENT_TIMESTAMP,
    creePar VARCHAR(80),
    modifiePar VARCHAR(80),
    
    KEY idx_rdv_agenda (agenda_mensuel_id),
    KEY idx_rdv_patient (patient_id),
    KEY idx_rdv_medecin (medecin_id),
    KEY idx_rdv_date (date),
    KEY idx_rdv_statut (statut),
    
    CONSTRAINT fk_rdv_agenda
        FOREIGN KEY (agenda_mensuel_id) REFERENCES AgendaMensuel(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE,
    CONSTRAINT fk_rdv_patient
        FOREIGN KEY (patient_id) REFERENCES Patients(id)
            ON DELETE RESTRICT
            ON UPDATE CASCADE,
    CONSTRAINT fk_rdv_medecin
        FOREIGN KEY (medecin_id) REFERENCES Medecins(id)
            ON DELETE RESTRICT
            ON UPDATE CASCADE,
    CONSTRAINT fk_rdv_dossier
        FOREIGN KEY (dossier_medical_id) REFERENCES DossiersMedicaux(id)
            ON DELETE SET NULL
            ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ============================================
-- TABLE: Notifications
-- ============================================
CREATE TABLE IF NOT EXISTS Notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    utilisateur_id BIGINT NOT NULL,
    type VARCHAR(50) NOT NULL,
    titre VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    lu BOOLEAN DEFAULT FALSE,
    dateCreation DATE DEFAULT (CURRENT_DATE),
    dateDerniereModification TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    creePar VARCHAR(100) DEFAULT 'SYSTEM',
    modifiePar VARCHAR(100) DEFAULT 'SYSTEM',
    CONSTRAINT fk_notification_utilisateur
        FOREIGN KEY (utilisateur_id) REFERENCES Utilisateurs(id)
            ON DELETE CASCADE
            ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;



