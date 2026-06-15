INSERT INTO Utilisateurs
(id, nom, prenom, email, adresse, cin, tel, avatar, sexe, login, motDePasse, dateNaissance, dateCreation)
VALUES
    (1, 'El Midaoui', 'Omar','admin.omar@dentaltech.ma',
     'Rabat Agdal', 'X1234567', '0612345678', '/static/avatars/default.png','Homme',
     'admin.omar', '$2a$10$JzjdZK8fGupihk4/yfJLWeK1auTzwiFQg2E0g94MOxyPhg0e/rilC', '1994-04-10', '2026-01-01');

INSERT INTO Utilisateurs
(id, nom, prenom, email, adresse, cin, tel, avatar,  sexe, login, motDePasse, dateNaissance, dateCreation)
VALUES
    (2, 'Alami','Wafae','med.wafae@dentaltech.ma',
     'Rabat Hassan', 'X7654321', '0678901234', '/static/avatars/default.png','Femme',
     'dr.wafae', '$2a$10$XYTetaH42NaC52Uknz.0leKegAdoJXb8lXDV5aEEhUz2XaxeHmBvC', '1994-04-10', '2026-01-01');

INSERT INTO Utilisateurs
(id, nom, prenom, email, adresse, cin, tel, avatar,  sexe, login, motDePasse, dateNaissance, dateCreation)
VALUES
    (3, 'Ben Ali', 'Fatima Zahra', 'fz.secretariat@dentaltech.ma',
     'Salé Tabriquet', 'C998877', '0654321098', '/static/avatars/default.png','Femme',
     'fz.sec', '$2a$10$nPuXpxsbMyVBJVnheD/diOM0pw/8mm3S6moHBRMOM7p9V.4dCNG0O', '1998-02-20', '2026-01-01');


INSERT INTO Roles (id, libelle, type, dateCreation, creePar)
VALUES
    (1, 'ROLE_ADMIN',      'ADMIN',      '2026-01-01', 'SYSTEM'),
    (2, 'ROLE_MEDECIN',    'MEDECIN',    '2026-01-01', 'SYSTEM'),
    (3, 'ROLE_SECRETAIRE', 'SECRETAIRE', '2026-01-01', 'SYSTEM');


INSERT INTO Utilisateur_Roles VALUES
                                  (1, 1),
                                  (2, 2),
                                  (3, 3);


INSERT INTO Role_Privileges(role_id, privilege) VALUES
                                                    -- ADMIN (role_id = 1)
                                                    (1, 'GESTION_UTILISATEURS'),
                                                    (1, 'GESTION_CABINET'),
                                                    (1, 'GESTION_ROLES'),
                                                    (1, 'GESTION_SECURITE'),
                                                    (1, 'GESTION_SAUVEGARDES'),
                                                    (1, 'CONSULTER_LOGS'),
                                                    
                                                    -- MEDECIN (role_id = 2)
                                                    (2, 'GESTION_PATIENTS'),
                                                    (2, 'GERER_DOSSIERS'),
                                                    (2, 'GERER_RDV'),
                                                    (2, 'GERER_AGENDA_MEDECIN'),
                                                    (2, 'GESTION_CAISSE'),

                                                    -- SECRETAIRE (role_id = 3)
                                                    (3, 'GESTION_PATIENTS'),
                                                    (3, 'GERER_DOSSIERS'),
                                                    (3, 'GERER_RDV'),
                                                    (3, 'GERER_AGENDA_MEDECIN'),
                                                    (3, 'GESTION_CAISSE'),
                                                    (3, 'GESTION_FACTURES');




INSERT INTO Staffs (id, salaire, prime, dateRecrutement, soldeConge, cabinet_id) VALUES
                       (1, 20000.00, 3000.00, '2020-01-10', 15, NULL),
                       (2, 25000.00, 2500.00, '2021-02-15', 12, NULL),
                       (3, 8000.00, 300.00,  '2022-10-01', 20, NULL);

INSERT INTO Admins VALUES (1);

INSERT INTO Medecins (id, specialite) VALUES
    (2, 'Chirurgie dentaire – Implantologie');

INSERT INTO Secretaires (id, numCNSS, commission) VALUES
    (3, 'CNSS009988', 5.0);

-- Création d'un cabinet médical
INSERT INTO CabinetsMedicaux (id, nom, email, adresse, cin, tel1, tel2, description, dateCreation, creePar, modifiePar)
VALUES
    (1, 'Cabinet Dentaire Alami', 'cabinet.alami@dentaltech.ma', 'Rabat Hassan, Avenue Mohammed V', 'C123456', '0612345678', '0522123456', 
     'Cabinet dentaire spécialisé en chirurgie dentaire et implantologie', '2021-01-15', 'admin.omar', 'admin.omar');

-- Associer le médecin et la secrétaire au cabinet
UPDATE Staffs SET cabinet_id = 1 WHERE id = 2; -- Médecin
UPDATE Staffs SET cabinet_id = 1 WHERE id = 3; -- Secrétaire

-- Notifications d'exemple
INSERT INTO Notifications (utilisateur_id, type, titre, message, lu, dateCreation, creePar, modifiePar) VALUES
    -- Notification de bienvenue pour le médecin (créée par l'admin lors de l'activation du compte)
    (2, 'INFO', 'Bienvenue', 'Bienvenue dans le système de gestion dentaire. Votre compte a été activé avec succès.', FALSE, '2026-01-01', 'admin.omar', 'admin.omar'),
    -- Notification de rappel automatique pour le médecin (peut être créée par le système ou l'admin)
    (2, 'RAPPEL', 'Rendez-vous à venir', 'Vous avez 3 rendez-vous prévus demain. N''oubliez pas de préparer les dossiers médicaux.', FALSE, '2026-01-02', 'admin.omar', 'admin.omar'),
    -- Notification système (créée automatiquement par le système lors d'une mise à jour)
    (2, 'SYSTÈME', 'Mise à jour', 'Mise à jour du système effectuée avec succès. Nouvelles fonctionnalités disponibles.', TRUE, '2026-01-01', 'SYSTEM', 'SYSTEM'),
    -- Notification de bienvenue pour l'admin (créée par le système lors de la première initialisation)
    (1, 'INFO', 'Bienvenue Admin', 'Bienvenue dans le système de gestion dentaire. Vous avez tous les privilèges d''administration.', FALSE, '2026-01-01', 'SYSTEM', 'SYSTEM');

-- ==========================================================
-- DONNÉES DE SEED - ACTES MÉDICAUX (Catalogue)
-- ==========================================================
INSERT INTO Actes (id, libelle, categorie, prixBase, dateCreation, creePar, modifiePar) VALUES
    -- Soins préventifs
    (1, 'Consultation de contrôle', 'Soins préventifs', 150.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (2, 'Détartrage complet', 'Soins préventifs', 300.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (3, 'Scellement de sillons', 'Soins préventifs', 200.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (4, 'Fluorisation', 'Soins préventifs', 100.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Soins conservateurs
    (5, 'Dévitalisation dentaire', 'Soins conservateurs', 800.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (6, 'Obturation composite (1 face)', 'Soins conservateurs', 250.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (7, 'Obturation composite (2 faces)', 'Soins conservateurs', 350.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (8, 'Obturation composite (3 faces)', 'Soins conservateurs', 450.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (9, 'Inlay/Onlay céramique', 'Soins conservateurs', 1200.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (10, 'Reconstitution esthétique', 'Soins conservateurs', 600.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Prothèses dentaires
    (11, 'Couronne céramo-métallique', 'Prothèses', 2500.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (12, 'Couronne tout céramique', 'Prothèses', 3500.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (13, 'Bridge 3 éléments', 'Prothèses', 6000.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (14, 'Prothèse amovible complète', 'Prothèses', 4000.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (15, 'Prothèse amovible partielle', 'Prothèses', 3000.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (16, 'Facette céramique', 'Prothèses', 3500.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Chirurgie dentaire
    (17, 'Extraction dentaire simple', 'Chirurgie', 300.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (18, 'Extraction dentaire complexe', 'Chirurgie', 600.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (19, 'Extraction dent de sagesse', 'Chirurgie', 800.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (20, 'Avulsion dentaire chirurgicale', 'Chirurgie', 1000.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (21, 'Greffe osseuse', 'Chirurgie', 3000.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (22, 'Sinus lift', 'Chirurgie', 4000.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Implantologie
    (23, 'Pose d''implant dentaire', 'Implantologie', 5000.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (24, 'Couronne sur implant', 'Implantologie', 3500.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (25, 'Bridge sur implants (3 éléments)', 'Implantologie', 12000.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (26, 'Prothèse fixe sur implants (arcade complète)', 'Implantologie', 25000.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Endodontie
    (27, 'Traitement endodontique (canal)', 'Endodontie', 800.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (28, 'Retraitement endodontique', 'Endodontie', 1200.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (29, 'Apexification', 'Endodontie', 600.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Parodontologie
    (30, 'Détartrage sous-gingival', 'Parodontologie', 400.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (31, 'Surfaçage radiculaire (1 quadrant)', 'Parodontologie', 500.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (32, 'Greffe gingivale', 'Parodontologie', 2000.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Orthodontie
    (33, 'Consultation orthodontique', 'Orthodontie', 200.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (34, 'Appareil orthodontique fixe', 'Orthodontie', 15000.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (35, 'Appareil orthodontique amovible', 'Orthodontie', 3000.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (36, 'Contrôle orthodontique', 'Orthodontie', 150.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Esthétique
    (37, 'Blanchiment dentaire (cabinet)', 'Esthétique', 2000.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (38, 'Blanchiment dentaire (domicile)', 'Esthétique', 800.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (39, 'Facette esthétique', 'Esthétique', 3500.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Radiologie
    (40, 'Radiographie rétro-alvéolaire', 'Radiologie', 50.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (41, 'Panoramique dentaire', 'Radiologie', 150.00, '2026-01-01', 'admin.omar', 'admin.omar'),
    (42, 'Cône beam (CBCT)', 'Radiologie', 500.00, '2026-01-01', 'admin.omar', 'admin.omar');

-- ==========================================================
-- DONNÉES DE SEED - ANTÉCÉDENTS MÉDICAUX
-- ==========================================================
INSERT INTO Antecedents (id, nom, categorie, niveauRisque, dateCreation, creePar, modifiePar) VALUES
    -- Allergies
    (1, 'Allergie à la pénicilline', 'ALLERGIE', 'CRITIQUE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (2, 'Allergie aux anesthésiques locaux', 'ALLERGIE', 'CRITIQUE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (3, 'Allergie au latex', 'ALLERGIE', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (4, 'Allergie aux métaux (nickel, chrome)', 'ALLERGIE', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (5, 'Allergie aux produits de blanchiment', 'ALLERGIE', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (6, 'Allergie aux résines composites', 'ALLERGIE', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Maladies chroniques
    (7, 'Diabète de type 1', 'MALADIE_CHRONIQUE', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (8, 'Diabète de type 2', 'MALADIE_CHRONIQUE', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (9, 'Hypertension artérielle', 'MALADIE_CHRONIQUE', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (10, 'Maladie cardiaque (arythmie)', 'MALADIE_CHRONIQUE', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (11, 'Insuffisance rénale', 'MALADIE_CHRONIQUE', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (12, 'Hépatite B', 'MALADIE_CHRONIQUE', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (13, 'Hépatite C', 'MALADIE_CHRONIQUE', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (14, 'VIH/SIDA', 'MALADIE_CHRONIQUE', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (15, 'Asthme', 'MALADIE_CHRONIQUE', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (16, 'Épilepsie', 'MALADIE_CHRONIQUE', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (17, 'Ostéoporose', 'MALADIE_CHRONIQUE', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (18, 'Arthrite rhumatoïde', 'MALADIE_CHRONIQUE', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Contre-indications
    (19, 'Grossesse (1er trimestre)', 'CONTRE_INDICATION', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (20, 'Grossesse (2ème trimestre)', 'CONTRE_INDICATION', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (21, 'Grossesse (3ème trimestre)', 'CONTRE_INDICATION', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (22, 'Troubles de la coagulation', 'CONTRE_INDICATION', 'CRITIQUE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (23, 'Traitement anticoagulant', 'CONTRE_INDICATION', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (24, 'Prothèse valvulaire cardiaque', 'CONTRE_INDICATION', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Traitements en cours
    (25, 'Traitement par bisphosphonates', 'TRAITEMENT_EN_COURS', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (26, 'Chimiothérapie en cours', 'TRAITEMENT_EN_COURS', 'CRITIQUE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (27, 'Radiothérapie cervico-faciale', 'TRAITEMENT_EN_COURS', 'CRITIQUE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (28, 'Corticoïdes au long cours', 'TRAITEMENT_EN_COURS', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (29, 'Immunosuppresseurs', 'TRAITEMENT_EN_COURS', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Antécédents chirurgicaux
    (30, 'Chirurgie cardiaque (pontage)', 'ANTECEDENT_CHIRURGICAL', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (31, 'Chirurgie maxillo-faciale', 'ANTECEDENT_CHIRURGICAL', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (32, 'Greffe d''organe', 'ANTECEDENT_CHIRURGICAL', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (33, 'Pose de prothèse articulaire', 'ANTECEDENT_CHIRURGICAL', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Antécédents infectieux
    (34, 'Endocardite infectieuse', 'ANTECEDENT_INFECTIEUX', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (35, 'Tuberculose', 'ANTECEDENT_INFECTIEUX', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (36, 'Infection nosocomiale', 'ANTECEDENT_INFECTIEUX', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Antécédents dentaires
    (37, 'Parodontite sévère', 'ANTECEDENT_DENTAIRE', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (38, 'Échec d''implant dentaire', 'ANTECEDENT_DENTAIRE', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (39, 'Ostéomyélite maxillaire', 'ANTECEDENT_DENTAIRE', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (40, 'Bruxisme sévère', 'ANTECEDENT_DENTAIRE', 'FAIBLE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (41, 'Grincement des dents', 'ANTECEDENT_DENTAIRE', 'FAIBLE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (42, 'Xérostomie (sécheresse buccale)', 'ANTECEDENT_DENTAIRE', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Habitudes de vie
    (43, 'Tabagisme actif', 'HABITUDE_DE_VIE', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (44, 'Alcoolisme chronique', 'HABITUDE_DE_VIE', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (45, 'Consommation de drogues', 'HABITUDE_DE_VIE', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (46, 'Sport de combat (risque traumatique)', 'HABITUDE_DE_VIE', 'FAIBLE', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Autres
    (47, 'Anxiété dentaire sévère', 'AUTRE', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (48, 'Troubles de la déglutition', 'AUTRE', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (49, 'Reflux gastro-œsophagien', 'AUTRE', 'MODERE', '2026-01-01', 'admin.omar', 'admin.omar'),
    (50, 'Troubles de la coagulation acquis', 'AUTRE', 'ELEVE', '2026-01-01', 'admin.omar', 'admin.omar');

-- ==========================================================
-- DONNÉES DE SEED - MÉDICAMENTS (Catalogue)
-- ==========================================================
INSERT INTO Medicaments (id, nom, laboratoire, type, forme, remboursable, prixUnitaire, description, dateCreation, creePar, modifiePar) VALUES
    -- Antalgiques et anti-inflammatoires
    (1, 'Paracétamol 1000mg', 'Cooper Pharma', 'Antalgique', 'COMPRIME', TRUE, 15.50, 'Antalgique de palier I, antipyrétique. Posologie : 1 à 2 comprimés toutes les 4-6h. Maximum 3g/jour.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (2, 'Ibuprofène 400mg', 'Sanofi', 'Anti-inflammatoire non stéroïdien', 'COMPRIME', TRUE, 22.00, 'AINS pour douleurs et inflammation. Posologie : 1 comprimé 3 fois/jour après repas.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (3, 'Diclofénac 50mg', 'Novartis', 'Anti-inflammatoire non stéroïdien', 'COMPRIME', TRUE, 28.50, 'AINS puissant pour douleurs aiguës. Posologie : 1 comprimé 2-3 fois/jour.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (4, 'Nurofen 200mg', 'Reckitt Benckiser', 'Anti-inflammatoire', 'COMPRIME', FALSE, 35.00, 'Ibuprofène spécialement formulé. Posologie selon douleur.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (5, 'Doliprane sirop 100mg/5ml', 'Sanofi', 'Antalgique pédiatrique', 'SIROP', TRUE, 18.00, 'Paracétamol pour enfants. Posologie selon poids de l''enfant.', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Antibiotiques
    (6, 'Amoxicilline 500mg', 'Biopharm', 'Antibiotique bêta-lactamine', 'COMPRIME', TRUE, 45.00, 'Antibiotique à large spectre. Posologie : 1 comprimé 3 fois/jour pendant 7-10 jours.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (7, 'Amoxicilline + Acide clavulanique 500mg/125mg', 'GlaxoSmithKline', 'Antibiotique associé', 'COMPRIME', TRUE, 65.00, 'Antibiotique renforcé pour infections résistantes. Posologie : 1 comprimé 3 fois/jour.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (8, 'Clindamycine 300mg', 'Pfizer', 'Antibiotique', 'COMPRIME', TRUE, 85.00, 'Antibiotique pour infections dentaires graves. Posologie : 1 comprimé 4 fois/jour.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (9, 'Spiramycine 3M UI', 'Sanofi', 'Antibiotique macrolide', 'COMPRIME', TRUE, 52.00, 'Antibiotique pour infections bucco-dentaires. Posologie : 2 comprimés 3 fois/jour.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (10, 'Amoxicilline sirop 125mg/5ml', 'Biopharm', 'Antibiotique pédiatrique', 'SIROP', TRUE, 38.00, 'Antibiotique pour enfants. Posologie selon poids.', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Anesthésiques locaux (pour usage dentaire)
    (11, 'Xylocaïne gel 5%', 'AstraZeneca', 'Anesthésique local', 'GEL', TRUE, 55.00, 'Gel anesthésique pour application locale avant injection. Usage topique.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (12, 'Xylocaïne spray 10%', 'AstraZeneca', 'Anesthésique local', 'SPRAY', TRUE, 42.00, 'Spray anesthésique pour application locale avant soins.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (13, 'Lidocaïne 2%', 'AstraZeneca', 'Anesthésique local injectable', 'INJECTABLE', TRUE, 28.00, 'Solution injectable pour anesthésie locale dentaire. Usage professionnel.', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Antiseptiques bucco-dentaires
    (14, 'Chlorhexidine bain de bouche 0.12%', 'Pierre Fabre', 'Antiseptique buccal', 'SOLUTION', TRUE, 32.00, 'Antiseptique pour hygiène buccale post-opératoire. 15ml 2 fois/jour.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (15, 'Hextril solution', 'Pierre Fabre', 'Antiseptique buccal', 'SOLUTION', TRUE, 25.00, 'Solution antiseptique pour bains de bouche. Utilisation 2-3 fois/jour.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (16, 'Eludril gel', 'Pierre Fabre', 'Antiseptique buccal', 'GEL', TRUE, 28.50, 'Gel antiseptique pour application locale sur lésions buccales.', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Antifongiques
    (17, 'Fluconazole 150mg', 'Pfizer', 'Antifongique', 'COMPRIME', TRUE, 48.00, 'Traitement des candidoses buccales. Posologie : 1 comprimé en dose unique.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (18, 'Nystatine suspension 100.000 UI/ml', 'Bristol-Myers Squibb', 'Antifongique', 'SIROP', TRUE, 35.00, 'Suspension pour traitement des mycoses buccales. 4-6ml 4 fois/jour.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (19, 'Miconazole gel buccal 2%', 'Janssen', 'Antifongique', 'GEL', TRUE, 42.00, 'Gel pour application locale sur candidose buccale. 2-3 applications/jour.', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Anti-ulcéreux et protecteurs gastriques
    (20, 'Oméprazole 20mg', 'AstraZeneca', 'Inhibiteur de la pompe à protons', 'GELULE', TRUE, 38.00, 'Protection gastrique. Posologie : 1 gélule le matin à jeun.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (21, 'Pantoprazole 40mg', 'Takeda', 'Inhibiteur de la pompe à protons', 'COMPRIME', TRUE, 45.00, 'Traitement des ulcères et protection gastrique. 1 comprimé/jour.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (22, 'Gaviscon suspension', 'Reckitt Benckiser', 'Antiacide', 'SIROP', FALSE, 28.00, 'Suspension pour reflux et brûlures d''estomac. Après repas.', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Vitamines et suppléments
    (23, 'Vitamine D3 1000 UI', 'Solgar', 'Complément alimentaire', 'COMPRIME', FALSE, 52.00, 'Supplément en vitamine D. 1 comprimé/jour.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (24, 'Calcium + Vitamine D', 'Caltrate', 'Complément minéral', 'COMPRIME', FALSE, 65.00, 'Supplément pour santé osseuse et dentaire. 1-2 comprimés/jour.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (25, 'Fer + Acide folique', 'Vifor Pharma', 'Complément nutritionnel', 'COMPRIME', TRUE, 38.50, 'Traitement de l''anémie. Posologie selon prescription.', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Corticoïdes (pour inflammation sévère)
    (26, 'Prednisone 20mg', 'Mylan', 'Corticoïde', 'COMPRIME', TRUE, 42.00, 'Anti-inflammatoire stéroïdien. Posologie dégressive selon prescription.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (27, 'Dexaméthasone 4mg', 'Merck', 'Corticoïde', 'COMPRIME', TRUE, 35.00, 'Corticoïde pour inflammation aiguë. Posologie courte durée.', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Antihistaminiques (pour allergies)
    (28, 'Loratadine 10mg', 'Schering-Plough', 'Antihistaminique', 'COMPRIME', TRUE, 25.00, 'Antihistaminique non sédatif. 1 comprimé/jour.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (29, 'Cetirizine 10mg', 'UCB', 'Antihistaminique', 'COMPRIME', TRUE, 22.00, 'Traitement des allergies. Posologie : 1 comprimé/jour.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (30, 'Desloratadine 5mg', 'Schering-Plough', 'Antihistaminique', 'COMPRIME', TRUE, 32.00, 'Antihistaminique nouvelle génération. 1 comprimé/jour.', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Soins bucco-dentaires spécifiques
    (31, 'Aloclair gel', 'Pierre Fabre', 'Protecteur muqueux', 'GEL', FALSE, 35.00, 'Gel protecteur pour aphtes et lésions buccales. Application locale.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (32, 'Pyostacine 500mg', 'Aventis', 'Antibiotique spécifique dentaire', 'COMPRIME', TRUE, 68.00, 'Antibiotique spécialement indiqué pour infections bucco-dentaires. Posologie : 1 comprimé 3 fois/jour.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (33, 'Flagyl 500mg', 'Sanofi', 'Antibiotique et antiparasitaire', 'COMPRIME', TRUE, 45.00, 'Métronidazole pour infections anaérobies. Posologie : 1 comprimé 3 fois/jour.', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Pansements et cicatrisants
    (34, 'Hyabak solution', 'Théa', 'Lubrifiant oculaire et buccal', 'SOLUTION', FALSE, 28.00, 'Solution pour sécheresse buccale et protection muqueuse.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (35, 'Urgo filmogel', 'Urgo', 'Cicatrisant', 'GEL', FALSE, 32.00, 'Gel pour cicatrisation des plaies et aphtes. Application locale.', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Médicaments pour douleurs neuropathiques
    (36, 'Gabapentine 300mg', 'Pfizer', 'Anticonvulsivant et antalgique', 'COMPRIME', TRUE, 55.00, 'Traitement des douleurs neuropathiques post-opératoires. Posologie progressive.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (37, 'Pregabaline 75mg', 'Pfizer', 'Antalgique neuropathique', 'GELULE', TRUE, 72.00, 'Traitement des douleurs neuropathiques. Posologie selon prescription.', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Médicaments pour troubles anxieux (avant intervention)
    (38, 'Alprazolam 0.25mg', 'Pfizer', 'Anxiolytique', 'COMPRIME', TRUE, 32.00, 'Anxiolytique pour anxiété dentaire. Posologie minimale, courte durée.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (39, 'Diazepam 5mg', 'Roche', 'Anxiolytique et myorelaxant', 'COMPRIME', TRUE, 28.00, 'Anxiolytique et relaxant musculaire. Usage ponctuel avant intervention.', '2026-01-01', 'admin.omar', 'admin.omar'),
    
    -- Compléments pour cicatrisation
    (40, 'Arnica 9CH', 'Boiron', 'Homéopathie', 'COMPRIME', FALSE, 18.00, 'Traitement homéopathique des hématomes et œdèmes post-opératoires.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (41, 'Propolis spray buccal', 'Arkopharma', 'Antiseptique naturel', 'SPRAY', FALSE, 25.00, 'Spray à base de propolis pour aphtes et irritations buccales.', '2026-01-01', 'admin.omar', 'admin.omar'),
    (42, 'Thymol + Eucalyptol solution', 'Pierre Fabre', 'Antiseptique naturel', 'SOLUTION', FALSE, 22.00, 'Solution naturelle pour bains de bouche antiseptiques.', '2026-01-01', 'admin.omar', 'admin.omar');

-- ==========================================================
-- DONNÉES DE SEED - PATIENTS
-- ==========================================================
INSERT INTO Patients (id, nom, prenom, adresse, telephone, email, dateNaissance, sexe, assurance, dateCreation, creePar, modifiePar) VALUES
    (1, 'Benali', 'Ahmed', 'Rabat Agdal, Avenue Mohammed V, N°45', '0612345678', 'ahmed.benali@email.ma', '1985-03-15', 'Homme', 'CNOPS', '2025-11-10', 'dr.wafae', 'dr.wafae'),
    (2, 'Alaoui', 'Fatima', 'Casablanca Maarif, Boulevard Zerktouni, N°120', '0667890123', 'fatima.alaoui@email.ma', '1990-07-22', 'Femme', 'CNSS', '2025-11-12', 'fz.sec', 'fz.sec'),
    (3, 'Idrissi', 'Mohammed', 'Marrakech Guéliz, Avenue Hassan II, N°78', '0671234567', 'mohammed.idrissi@email.ma', '1978-12-05', 'Homme', 'Autre', '2025-11-15', 'dr.wafae', 'dr.wafae'),
    (4, 'El Amrani', 'Aicha', 'Rabat Hay Riad, Rue Al Massira, N°23', '0623456789', 'aicha.elamrani@email.ma', '1995-04-18', 'Femme', 'CNOPS', '2025-11-18', 'fz.sec', 'fz.sec'),
    (5, 'Bennani', 'Youssef', 'Fès Ville Nouvelle, Boulevard Abdelkrim Khattabi, N°156', '0689012345', 'youssef.bennani@email.ma', '1988-09-30', 'Homme', 'CNSS', '2025-11-20', 'dr.wafae', 'dr.wafae'),
    (6, 'Tazi', 'Sanae', 'Tanger Centre, Avenue Mohammed VI, N°89', '0634567890', 'sanae.tazi@email.ma', '1992-01-25', 'Femme', 'Aucune', '2025-11-22', 'fz.sec', 'fz.sec'),
    (7, 'Mekouar', 'Hassan', 'Rabat Hassan, Rue Oqba Ibn Nafi, N°34', '0645678901', 'hassan.mekouar@email.ma', '1975-06-12', 'Homme', 'CNOPS', '2025-11-25', 'dr.wafae', 'dr.wafae'),
    (8, 'Seghrouchni', 'Nadia', 'Casablanca Anfa, Boulevard Anfa, N°201', '0656789012', 'nadia.seghrouchni@email.ma', '1987-08-08', 'Femme', 'CNSS', '2025-11-28', 'fz.sec', 'fz.sec'),
    (9, 'Lahlou', 'Karim', 'Agadir Talborjt, Avenue Hassan II, N°67', '0667890123', 'karim.lahlou@email.ma', '1993-11-14', 'Homme', 'Autre', '2025-12-01', 'dr.wafae', 'dr.wafae'),
    (10, 'El Fassi', 'Soukaina', 'Rabat Hay Riad, Avenue Allal Ben Abdellah, N°145', '0678901234', 'soukaina.elfassi@email.ma', '1996-02-20', 'Femme', 'CNOPS', '2025-12-03', 'fz.sec', 'fz.sec'),
    (11, 'Bouazzaoui', 'Omar', 'Marrakech Palmeraie, Route de Casablanca, N°301', '0689012345', 'omar.bouazzaoui@email.ma', '1982-05-03', 'Homme', 'CNSS', '2025-12-05', 'dr.wafae', 'dr.wafae'),
    (12, 'El Khayat', 'Laila', 'Casablanca Ain Diab, Corniche, N°78', '0690123456', 'laila.elkhayat@email.ma', '1994-10-17', 'Femme', 'Aucune', '2025-12-08', 'fz.sec', 'fz.sec'),
    (13, 'Chaoui', 'Rachid', 'Fès Medina, Talaa Kebira, N°56', '0611234567', 'rachid.chaoui@email.ma', '1989-07-28', 'Homme', 'CNOPS', '2025-12-10', 'dr.wafae', 'dr.wafae'),
    (14, 'Bensaid', 'Imane', 'Rabat Agdal, Avenue Al Abtal, N°234', '0622345678', 'imane.bensaid@email.ma', '1991-03-09', 'Femme', 'CNSS', '2025-12-12', 'fz.sec', 'fz.sec'),
    (15, 'Ouazzani', 'Amine', 'Tanger Malabata, Boulevard Pasteur, N°112', '0633456789', 'amine.ouazzani@email.ma', '1986-12-22', 'Homme', 'Autre', '2025-12-15', 'dr.wafae', 'dr.wafae'),
    (16, 'El Fihri', 'Zineb', 'Casablanca Gauthier, Boulevard Mohammed V, N°345', '0644567890', 'zineb.elfihri@email.ma', '1997-06-05', 'Femme', 'CNOPS', '2025-12-18', 'fz.sec', 'fz.sec'),
    (17, 'Lamrani', 'Tarik', 'Rabat Hay Riad, Avenue Ibn Sina, N°189', '0655678901', 'tarik.lamrani@email.ma', '1984-01-31', 'Homme', 'CNSS', '2025-12-20', 'dr.wafae', 'dr.wafae'),
    (18, 'Cherkaoui', 'Hind', 'Marrakech Hivernage, Avenue de France, N°67', '0666789012', 'hind.cherkaoui@email.ma', '1993-09-14', 'Femme', 'Aucune', '2025-12-22', 'fz.sec', 'fz.sec'),
    (19, 'Benjelloun', 'Mehdi', 'Agadir Inezgane, Route de Marrakech, N°234', '0677890123', 'mehdi.benjelloun@email.ma', '1987-04-26', 'Homme', 'CNOPS', '2025-12-25', 'dr.wafae', 'dr.wafae'),
    (20, 'El Amrani', 'Salma', 'Fès Ville Nouvelle, Avenue Mohammed V, N°456', '0688901234', 'salma.elamrani@email.ma', '1995-08-11', 'Femme', 'CNSS', '2025-12-28', 'fz.sec', 'fz.sec'),
    (21, 'Tahiri', 'Yassine', 'Casablanca Maarif, Rue Al Mouahidine, N°123', '0699012345', 'yassine.tahiri@email.ma', '1983-02-19', 'Homme', 'Autre', '2025-12-30', 'dr.wafae', 'dr.wafae'),
    (22, 'Rahali', 'Khadija', 'Rabat Hassan, Avenue Fal Ould Oumeir, N°78', '0610123456', 'khadija.rahali@email.ma', '1990-11-03', 'Femme', 'CNOPS', '2026-01-02', 'fz.sec', 'fz.sec'),
    (23, 'El Malki', 'Bilal', 'Tanger Boukhalef, Avenue Mohamed V, N°201', '0621234567', 'bilal.elmalki@email.ma', '1992-05-15', 'Homme', 'CNSS', '2026-01-05', 'dr.wafae', 'dr.wafae'),
    (24, 'Benslimane', 'Meryem', 'Marrakech Guéliz, Boulevard Mohammed VI, N°345', '0632345678', 'meryem.benslimane@email.ma', '1988-07-27', 'Femme', 'Aucune', '2026-01-08', 'fz.sec', 'fz.sec'),
    (25, 'El Ouazzani', 'Amir', 'Rabat Hay Riad, Rue Ibn Tachfine, N°156', '0643456789', 'amir.elouazzani@email.ma', '1994-12-08', 'Homme', 'CNOPS', '2026-01-10', 'dr.wafae', 'dr.wafae'),
    (26, 'Chaara', 'Nawal', 'Casablanca Hay Hassani, Boulevard Bir Anzarane, N°234', '0654567890', 'nawal.chaara@email.ma', '1991-04-20', 'Femme', 'CNSS', '2026-01-12', 'fz.sec', 'fz.sec'),
    (27, 'Bouanani', 'Reda', 'Agadir Talborjt, Avenue du 20 Août, N°89', '0665678901', 'reda.bouanani@email.ma', '1989-09-01', 'Homme', 'Autre', '2026-01-15', 'dr.wafae', 'dr.wafae'),
    (28, 'El Yazidi', 'Sanaa', 'Fès Ville Nouvelle, Boulevard Allal El Fassi, N°178', '0676789012', 'sanaa.elyazidi@email.ma', '1996-01-13', 'Femme', 'CNOPS', '2026-01-18', 'fz.sec', 'fz.sec'),
    (29, 'Moussaoui', 'Anass', 'Rabat Agdal, Avenue Abdelkrim Ben Abdeljilil, N°267', '0687890123', 'anass.moussaoui@email.ma', '1985-06-24', 'Homme', 'CNSS', '2026-01-20', 'dr.wafae', 'dr.wafae'),
    (30, 'Bennouna', 'Ibtissam', 'Tanger Centre, Avenue d''Espagne, N°45', '0698901234', 'ibtissam.bennouna@email.ma', '1993-10-07', 'Femme', 'Aucune', '2026-01-22', 'fz.sec', 'fz.sec');

-- ==========================================================
-- DONNÉES DE SEED - AGENDAS MENSUELS ET RENDEZ-VOUS
-- ==========================================================
-- Création d'agendas mensuels pour le médecin (id=2, dr.wafae)
INSERT INTO AgendaMensuel (id, medecin_id, mois, annee) VALUES
    (1, 2, 'JANVIER', 2026),
    (2, 2, 'FEVRIER', 2026),
    (3, 2, 'MARS', 2026);

-- Rendez-vous pour janvier 2026 (agenda_id = 1)
INSERT INTO RDV (id, agenda_mensuel_id, patient_id, medecin_id, dossier_medical_id, date, heure, motif, statut, noteMedecin, dateCreation, creePar, modifiePar) VALUES
    -- Rendez-vous terminés (passés)
    (1, 1, 1, 2, NULL, '2026-01-05', '09:00:00', 'Consultation de contrôle annuel', 'TERMINE', 'Patient en bonne santé dentaire. Nettoyage effectué.', '2026-01-03', 'fz.sec', 'dr.wafae'),
    (2, 1, 2, 2, NULL, '2026-01-05', '10:30:00', 'Détartrage et blanchiment', 'TERMINE', 'Traitement terminé avec succès.', '2026-01-03', 'fz.sec', 'dr.wafae'),
    (3, 1, 3, 2, NULL, '2026-01-06', '14:00:00', 'Extraction dentaire molaire', 'TERMINE', 'Extraction réalisée sans complication.', '2026-01-04', 'dr.wafae', 'dr.wafae'),
    (4, 1, 4, 2, NULL, '2026-01-08', '11:00:00', 'Consultation pour douleur dentaire', 'TERMINE', 'Carie détectée. Rendez-vous pour traitement programmé.', '2026-01-07', 'fz.sec', 'dr.wafae'),
    (5, 1, 5, 2, NULL, '2026-01-10', '15:30:00', 'Pose de couronne', 'TERMINE', 'Pose effectuée. Contrôle dans 1 semaine.', '2026-01-08', 'fz.sec', 'dr.wafae'),
    
    -- Rendez-vous confirmés (prochains jours)
    (6, 1, 6, 2, NULL, '2026-01-20', '09:00:00', 'Consultation de contrôle', 'CONFIRME', NULL, '2026-01-15', 'fz.sec', 'fz.sec'),
    (7, 1, 7, 2, NULL, '2026-01-20', '10:30:00', 'Détartrage complet', 'CONFIRME', NULL, '2026-01-15', 'fz.sec', 'fz.sec'),
    (8, 1, 8, 2, NULL, '2026-01-21', '14:00:00', 'Traitement de carie', 'CONFIRME', NULL, '2026-01-16', 'fz.sec', 'fz.sec'),
    (9, 1, 9, 2, NULL, '2026-01-22', '11:00:00', 'Extraction dent de sagesse', 'CONFIRME', 'Première consultation', '2026-01-17', 'dr.wafae', 'dr.wafae'),
    (10, 1, 10, 2, NULL, '2026-01-23', '15:30:00', 'Blanchiment dentaire', 'CONFIRME', NULL, '2026-01-18', 'fz.sec', 'fz.sec'),
    
    -- Rendez-vous planifiés (futur proche)
    (11, 1, 11, 2, NULL, '2026-01-25', '09:00:00', 'Consultation orthodontique', 'PLANIFIE', NULL, '2026-01-19', 'fz.sec', NULL),
    (12, 1, 12, 2, NULL, '2026-01-25', '10:30:00', 'Contrôle après traitement', 'PLANIFIE', NULL, '2026-01-19', 'fz.sec', NULL),
    (13, 1, 13, 2, NULL, '2026-01-26', '14:00:00', 'Dévitalisation dentaire', 'PLANIFIE', NULL, '2026-01-20', 'dr.wafae', NULL),
    (14, 1, 14, 2, NULL, '2026-01-27', '11:00:00', 'Pose d''implant dentaire', 'PLANIFIE', 'Consultation préalable effectuée', '2026-01-21', 'dr.wafae', NULL),
    (15, 1, 15, 2, NULL, '2026-01-28', '15:30:00', 'Consultation de routine', 'PLANIFIE', NULL, '2026-01-22', 'fz.sec', NULL),
    
    -- Rendez-vous en attente (aujourd''hui ou demain)
    (16, 1, 16, 2, NULL, '2026-01-19', '09:00:00', 'Urgence - Douleur dentaire', 'EN_ATTENTE', 'Patient a appelé ce matin', '2026-01-19', 'fz.sec', 'fz.sec'),
    (17, 1, 17, 2, NULL, '2026-01-19', '10:30:00', 'Consultation de contrôle', 'EN_ATTENTE', NULL, '2026-01-18', 'fz.sec', 'fz.sec');

-- Rendez-vous pour février 2026 (agenda_id = 2)
INSERT INTO RDV (id, agenda_mensuel_id, patient_id, medecin_id, dossier_medical_id, date, heure, motif, statut, noteMedecin, dateCreation, creePar, modifiePar) VALUES
    (18, 2, 18, 2, NULL, '2026-02-03', '09:00:00', 'Suivi traitement implant', 'PLANIFIE', 'Suivi post-opératoire', '2026-01-25', 'dr.wafae', NULL),
    (19, 2, 19, 2, NULL, '2026-02-03', '10:30:00', 'Consultation orthodontique', 'PLANIFIE', NULL, '2026-01-25', 'fz.sec', NULL),
    (20, 2, 20, 2, NULL, '2026-02-04', '14:00:00', 'Détartrage et contrôle', 'PLANIFIE', NULL, '2026-01-26', 'fz.sec', NULL),
    (21, 2, 21, 2, NULL, '2026-02-05', '11:00:00', 'Traitement de carie multiple', 'PLANIFIE', 'Plusieurs dents à traiter', '2026-01-27', 'dr.wafae', NULL),
    (22, 2, 22, 2, NULL, '2026-02-06', '15:30:00', 'Extraction dentaire', 'PLANIFIE', NULL, '2026-01-28', 'fz.sec', NULL),
    (23, 2, 23, 2, NULL, '2026-02-10', '09:00:00', 'Pose de bridge', 'PLANIFIE', 'Rendez-vous suite consultation', '2026-01-29', 'dr.wafae', NULL),
    (24, 2, 24, 2, NULL, '2026-02-10', '10:30:00', 'Consultation de routine', 'PLANIFIE', NULL, '2026-01-30', 'fz.sec', NULL),
    (25, 2, 25, 2, NULL, '2026-02-11', '14:00:00', 'Blanchiment dentaire', 'PLANIFIE', NULL, '2026-01-31', 'fz.sec', NULL),
    (26, 2, 26, 2, NULL, '2026-02-12', '11:00:00', 'Traitement parodontologique', 'PLANIFIE', 'Première séance', '2026-02-01', 'dr.wafae', NULL),
    (27, 2, 27, 2, NULL, '2026-02-13', '15:30:00', 'Consultation esthétique', 'PLANIFIE', NULL, '2026-02-02', 'fz.sec', NULL),
    (28, 2, 28, 2, NULL, '2026-02-17', '09:00:00', 'Contrôle après extraction', 'PLANIFIE', 'Suivi post-opératoire', '2026-02-03', 'dr.wafae', NULL),
    (29, 2, 29, 2, NULL, '2026-02-17', '10:30:00', 'Dévitalisation dentaire', 'PLANIFIE', NULL, '2026-02-04', 'fz.sec', NULL),
    (30, 2, 30, 2, NULL, '2026-02-18', '14:00:00', 'Consultation de contrôle', 'PLANIFIE', NULL, '2026-02-05', 'fz.sec', NULL);

-- Rendez-vous pour mars 2026 (agenda_id = 3)
INSERT INTO RDV (id, agenda_mensuel_id, patient_id, medecin_id, dossier_medical_id, date, heure, motif, statut, noteMedecin, dateCreation, creePar, modifiePar) VALUES
    (31, 3, 1, 2, NULL, '2026-03-03', '09:00:00', 'Contrôle semestriel', 'PLANIFIE', NULL, '2026-02-10', 'fz.sec', NULL),
    (32, 3, 3, 2, NULL, '2026-03-04', '10:30:00', 'Consultation post-extraction', 'PLANIFIE', NULL, '2026-02-11', 'dr.wafae', NULL),
    (33, 3, 5, 2, NULL, '2026-03-05', '14:00:00', 'Contrôle couronne', 'PLANIFIE', 'Vérification de la couronne posée', '2026-02-12', 'dr.wafae', NULL),
    (34, 3, 7, 2, NULL, '2026-03-06', '11:00:00', 'Consultation de routine', 'PLANIFIE', NULL, '2026-02-13', 'fz.sec', NULL),
    (35, 3, 9, 2, NULL, '2026-03-10', '15:30:00', 'Suivi traitement', 'PLANIFIE', NULL, '2026-02-14', 'fz.sec', NULL);

-- ==========================================================
-- DONNÉES DE SEED - DOSSIERS MÉDICAUX
-- ==========================================================
-- Création de dossiers médicaux pour les 10 premiers patients
INSERT INTO DossiersMedicaux (id, patient_id, dateCreation, creePar, modifiePar) VALUES
    (1, 1, '2025-11-10', 'dr.wafae', 'dr.wafae'),
    (2, 2, '2025-11-12', 'fz.sec', 'fz.sec'),
    (3, 3, '2025-11-15', 'dr.wafae', 'dr.wafae'),
    (4, 4, '2025-11-18', 'fz.sec', 'fz.sec'),
    (5, 5, '2025-11-20', 'dr.wafae', 'dr.wafae'),
    (6, 6, '2025-11-22', 'fz.sec', 'fz.sec'),
    (7, 7, '2025-11-25', 'dr.wafae', 'dr.wafae'),
    (8, 8, '2025-11-28', 'fz.sec', 'fz.sec'),
    (9, 9, '2025-12-01', 'dr.wafae', 'dr.wafae'),
    (10, 10, '2025-12-03', 'fz.sec', 'fz.sec');

-- Situations financières (1 par dossier médical - UNIQUE constraint)
-- Totaux calculés à partir des interventions réelles pour chaque dossier
INSERT INTO SituationsFinancieres (id, dossier_medical_id, totaleDesActes, totalePaye, credit, statut, enPromo, dateCreation, creePar, modifiePar) VALUES
    -- Dossier 1: Interventions 1(150) + 2(300) + 3(300) = 750, Payé: 450 + 300 = 750
    (1, 1, 750.00, 750.00, 0.00, 'SOLDE', FALSE, '2025-11-10', 'dr.wafae', 'dr.wafae'),
    -- Dossier 2: Intervention 4(300) = 300, Payé: 300
    (2, 2, 300.00, 300.00, 0.00, 'SOLDE', FALSE, '2025-11-12', 'fz.sec', 'fz.sec'),
    -- Dossier 3: Intervention 5(300) = 300, Payé: 150 (facture partiellement payée pour démo)
    (3, 3, 300.00, 150.00, 0.00, 'PARTIELLEMENT_PAYE', FALSE, '2025-11-15', 'dr.wafae', 'dr.wafae'),
    -- Dossier 4: Interventions 6(150) + 7(250) = 400, Payé: 250
    (4, 4, 400.00, 250.00, 0.00, 'PARTIELLEMENT_PAYE', FALSE, '2025-11-18', 'fz.sec', 'fz.sec'),
    -- Dossier 5: Interventions 8(150) + 9(2500) = 2650, Payé: 150 + 2500 = 2650
    (5, 5, 2650.00, 2650.00, 0.00, 'SOLDE', FALSE, '2025-11-20', 'dr.wafae', 'dr.wafae'),
    -- Dossier 6: Intervention 10(300) = 300, Payé: 150
    (6, 6, 300.00, 150.00, 0.00, 'PARTIELLEMENT_PAYE', FALSE, '2025-11-22', 'fz.sec', 'fz.sec'),
    -- Dossier 7: Intervention 11(800) = 800, Payé: 800
    (7, 7, 800.00, 800.00, 0.00, 'SOLDE', FALSE, '2025-11-25', 'dr.wafae', 'dr.wafae'),
    -- Dossier 8: Intervention 12(2000) = 2000, Payé: 1000
    (8, 8, 2000.00, 1000.00, 0.00, 'PARTIELLEMENT_PAYE', FALSE, '2025-11-28', 'fz.sec', 'fz.sec'),
    -- Dossier 9: Intervention 13(5000) = 5000, Payé: 2500
    (9, 9, 5000.00, 2500.00, 0.00, 'PARTIELLEMENT_PAYE', FALSE, '2025-12-01', 'dr.wafae', 'dr.wafae'),
    -- Dossier 10: Intervention 14(200) = 200, Payé: 200
    (10, 10, 200.00, 200.00, 0.00, 'SOLDE', FALSE, '2025-12-03', 'fz.sec', 'fz.sec');

-- Consultations (liées aux dossiers médicaux)
INSERT INTO Consultations (id, dossier_medical_id, medecin_id, dateConsultation, statut, observationMedecin, dateCreation, creePar, modifiePar) VALUES
    -- Dossier 1 (Patient 1 - Ahmed Benali)
    (1, 1, 2, '2025-11-10', 'TERMINEE', 'Consultation de contrôle annuel. Détartrage effectué. Bon état général dentaire. Recommandation: contrôle dans 6 mois.', '2025-11-10', 'dr.wafae', 'dr.wafae'),
    (2, 1, 2, '2026-01-05', 'TERMINEE', 'Contrôle semestriel. Nettoyage complet. Aucune carie détectée. Patient respecte bien l''hygiène dentaire.', '2026-01-03', 'dr.wafae', 'dr.wafae'),
    
    -- Dossier 2 (Patient 2 - Fatima Alaoui)
    (3, 2, 2, '2025-11-12', 'TERMINEE', 'Consultation initiale. Détartrage et blanchiment demandés. Traitement effectué avec succès.', '2025-11-12', 'fz.sec', 'dr.wafae'),
    (4, 2, 2, '2026-01-20', 'EN_COURS', 'Consultation de contrôle. Patient présente une légère sensibilité dentaire.', '2026-01-15', 'fz.sec', 'fz.sec'),
    
    -- Dossier 3 (Patient 3 - Mohammed Idrissi)
    (5, 3, 2, '2025-11-15', 'TERMINEE', 'Extraction dentaire molaire (dent 16). Intervention réalisée sans complication. Prescription d''antalgiques.', '2025-11-15', 'dr.wafae', 'dr.wafae'),
    (6, 3, 2, '2026-01-06', 'TERMINEE', 'Contrôle post-extraction. Cicatrisation normale. Pas de complications.', '2026-01-04', 'dr.wafae', 'dr.wafae'),
    
    -- Dossier 4 (Patient 4 - Aicha El Amrani)
    (7, 4, 2, '2025-11-18', 'TERMINEE', 'Consultation pour douleur dentaire. Carie détectée sur dent 24. Traitement programmé.', '2025-11-18', 'fz.sec', 'dr.wafae'),
    (8, 4, 2, '2026-01-08', 'TERMINEE', 'Traitement de carie (dent 24). Obturation composite réalisée. Patient satisfait.', '2026-01-07', 'fz.sec', 'dr.wafae'),
    
    -- Dossier 5 (Patient 5 - Youssef Bennani)
    (9, 5, 2, '2025-11-20', 'TERMINEE', 'Consultation pour pose de couronne. Préparation de la dent effectuée. Empreinte prise.', '2025-11-20', 'dr.wafae', 'dr.wafae'),
    (10, 5, 2, '2026-01-10', 'TERMINEE', 'Pose de couronne céramo-métallique (dent 36). Pose réussie. Contrôle dans 1 semaine.', '2026-01-08', 'dr.wafae', 'dr.wafae'),
    
    -- Dossier 6 (Patient 6 - Sanae Tazi)
    (11, 6, 2, '2025-11-22', 'TERMINEE', 'Consultation initiale. Détartrage complet effectué. Quelques caries à traiter.', '2025-11-22', 'fz.sec', 'dr.wafae'),
    (12, 6, 2, '2026-01-20', 'PLANIFIEE', 'Traitement de carie prévu. Patient confirmé.', '2026-01-15', 'fz.sec', 'fz.sec'),
    
    -- Dossier 7 (Patient 7 - Hassan Mekouar)
    (13, 7, 2, '2025-11-25', 'TERMINEE', 'Consultation pour extraction dent de sagesse. Examen radiologique effectué. Extraction programmée.', '2025-11-25', 'dr.wafae', 'dr.wafae'),
    (14, 7, 2, '2026-01-23', 'PLANIFIEE', 'Extraction dent de sagesse (dent 18). Rendez-vous confirmé.', '2026-01-18', 'fz.sec', NULL),
    
    -- Dossier 8 (Patient 8 - Nadia Seghrouchni)
    (15, 8, 2, '2025-11-28', 'TERMINEE', 'Consultation esthétique. Demande de blanchiment dentaire. Traitement proposé.', '2025-11-28', 'fz.sec', 'dr.wafae'),
    (16, 8, 2, '2026-01-21', 'PLANIFIEE', 'Blanchiment dentaire confirmé pour demain.', '2026-01-16', 'fz.sec', 'fz.sec'),
    
    -- Dossier 9 (Patient 9 - Karim Lahlou)
    (17, 9, 2, '2025-12-01', 'TERMINEE', 'Consultation pour pose d''implant. Examen complet effectué. Patient éligible pour l''implant.', '2025-12-01', 'dr.wafae', 'dr.wafae'),
    (18, 9, 2, '2026-01-27', 'PLANIFIEE', 'Pose d''implant dentaire (région 46). Consultation préalable effectuée. Rendez-vous programmé.', '2026-01-21', 'dr.wafae', NULL),
    
    -- Dossier 10 (Patient 10 - Soukaina El Fassi)
    (19, 10, 2, '2025-12-03', 'TERMINEE', 'Consultation orthodontique. Patient présente un léger décalage dentaire. Traitement orthodontique proposé.', '2025-12-03', 'fz.sec', 'dr.wafae'),
    (20, 10, 2, '2026-01-25', 'PLANIFIEE', 'Consultation orthodontique de suivi. Évaluation du traitement en cours.', '2026-01-19', 'fz.sec', NULL);

-- Interventions médicales (liées aux consultations et actes)
INSERT INTO InterventionsMedecin (id, consultation_id, acte_id, prixPatient, numDent, dateCreation, creePar, modifiePar) VALUES
    -- Interventions pour consultation 1 (Patient 1)
    (1, 1, 1, 150.00, NULL, '2025-11-10', 'dr.wafae', 'dr.wafae'),  -- Consultation de contrôle
    (2, 1, 2, 300.00, NULL, '2025-11-10', 'dr.wafae', 'dr.wafae'),  -- Détartrage complet
    
    -- Interventions pour consultation 2 (Patient 1)
    (3, 2, 2, 300.00, NULL, '2026-01-05', 'dr.wafae', 'dr.wafae'),  -- Détartrage complet
    
    -- Interventions pour consultation 3 (Patient 2)
    (4, 3, 2, 300.00, NULL, '2025-11-12', 'dr.wafae', 'dr.wafae'),  -- Détartrage complet
    
    -- Interventions pour consultation 5 (Patient 3 - Extraction)
    (5, 5, 17, 300.00, 16, '2025-11-15', 'dr.wafae', 'dr.wafae'),  -- Extraction dentaire simple
    
    -- Interventions pour consultation 7 (Patient 4 - Carie)
    (6, 7, 1, 150.00, NULL, '2025-11-18', 'dr.wafae', 'dr.wafae'),  -- Consultation
    (7, 8, 6, 250.00, 24, '2026-01-08', 'dr.wafae', 'dr.wafae'),   -- Obturation composite (1 face)
    
    -- Interventions pour consultation 9 et 10 (Patient 5 - Couronne)
    (8, 9, 1, 150.00, NULL, '2025-11-20', 'dr.wafae', 'dr.wafae'),  -- Consultation
    (9, 10, 11, 2500.00, 36, '2026-01-10', 'dr.wafae', 'dr.wafae'), -- Couronne céramo-métallique
    
    -- Interventions pour consultation 11 (Patient 6)
    (10, 11, 2, 300.00, NULL, '2025-11-22', 'dr.wafae', 'dr.wafae'), -- Détartrage complet
    
    -- Interventions pour consultation 13 (Patient 7 - Dent de sagesse)
    (11, 13, 19, 800.00, 18, '2025-11-25', 'dr.wafae', 'dr.wafae'), -- Extraction dent de sagesse
    
    -- Interventions pour consultation 15 (Patient 8 - Blanchiment)
    (12, 15, 37, 2000.00, NULL, '2025-11-28', 'dr.wafae', 'dr.wafae'), -- Blanchiment dentaire (cabinet)
    
    -- Interventions pour consultation 17 (Patient 9 - Implant)
    (13, 17, 23, 5000.00, 46, '2025-12-01', 'dr.wafae', 'dr.wafae'), -- Pose d'implant dentaire
    
    -- Interventions pour consultation 19 (Patient 10 - Orthodontie)
    (14, 19, 33, 200.00, NULL, '2025-12-03', 'dr.wafae', 'dr.wafae'); -- Consultation orthodontique

-- Ordonnances (liées aux dossiers médicaux)
INSERT INTO Ordonnances (id, dossier_medical_id, medecin_id, date, dateCreation, creePar, modifiePar) VALUES
    (1, 3, 2, '2025-11-15', '2025-11-15', 'dr.wafae', 'dr.wafae'),  -- Patient 3 après extraction
    (2, 4, 2, '2026-01-08', '2026-01-08', 'dr.wafae', 'dr.wafae'),  -- Patient 4 après traitement carie
    (3, 5, 2, '2026-01-10', '2026-01-10', 'dr.wafae', 'dr.wafae'),  -- Patient 5 après pose couronne
    (4, 7, 2, '2025-11-25', '2025-11-25', 'dr.wafae', 'dr.wafae'),  -- Patient 7 après consultation extraction
    (5, 9, 2, '2025-12-01', '2025-12-01', 'dr.wafae', 'dr.wafae');  -- Patient 9 après consultation implant

-- Prescriptions (liées aux ordonnances et médicaments)
INSERT INTO Prescriptions (id, ordonnance_id, medicament_id, quantite, frequence, dureeEnJours, dateCreation, creePar, modifiePar) VALUES
    -- Ordonnance 1 (Patient 3 - Après extraction)
    (1, 1, 1, 20, '1 comprimé toutes les 6h', 5, '2025-11-15', 'dr.wafae', 'dr.wafae'),  -- Paracétamol
    (2, 1, 6, 21, '1 comprimé 3 fois/jour', 7, '2025-11-15', 'dr.wafae', 'dr.wafae'),   -- Amoxicilline
    (3, 1, 14, 1, '15ml 2 fois/jour', 7, '2025-11-15', 'dr.wafae', 'dr.wafae'),        -- Chlorhexidine
    
    -- Ordonnance 2 (Patient 4 - Après traitement carie)
    (4, 2, 1, 12, '1 comprimé si douleur', 3, '2026-01-08', 'dr.wafae', 'dr.wafae'),   -- Paracétamol
    
    -- Ordonnance 3 (Patient 5 - Après pose couronne)
    (5, 3, 1, 10, '1 comprimé si douleur', 3, '2026-01-10', 'dr.wafae', 'dr.wafae'),   -- Paracétamol
    (6, 3, 14, 1, '15ml 2 fois/jour', 5, '2026-01-10', 'dr.wafae', 'dr.wafae'),       -- Chlorhexidine
    
    -- Ordonnance 4 (Patient 7 - Après consultation extraction)
    (7, 4, 1, 20, '1 comprimé toutes les 6h', 5, '2025-11-25', 'dr.wafae', 'dr.wafae'), -- Paracétamol
    (8, 4, 2, 18, '1 comprimé 3 fois/jour après repas', 6, '2025-11-25', 'dr.wafae', 'dr.wafae'), -- Ibuprofène
    
    -- Ordonnance 5 (Patient 9 - Après consultation implant)
    (9, 5, 6, 21, '1 comprimé 3 fois/jour', 7, '2025-12-01', 'dr.wafae', 'dr.wafae'),  -- Amoxicilline
    (10, 5, 2, 18, '1 comprimé 3 fois/jour après repas', 5, '2025-12-01', 'dr.wafae', 'dr.wafae'); -- Ibuprofène

-- Certificats (liés aux dossiers médicaux)
INSERT INTO Certificats (id, dossier_medical_id, medecin_id, dateDebut, dateFin, duree, noteMedecin, dateCreation, creePar, modifiePar) VALUES
    (1, 3, 2, '2025-11-15', '2025-11-20', 5, 'Arrêt de travail suite à extraction dentaire molaire. Repos recommandé. Éviter efforts physiques.', '2025-11-15', 'dr.wafae', 'dr.wafae'),
    (2, 7, 2, '2025-11-25', '2025-11-27', 2, 'Certificat médical pour extraction dent de sagesse prévue. Repos nécessaire après intervention.', '2025-11-25', 'dr.wafae', 'dr.wafae'),
    (3, 5, 2, '2026-01-10', '2026-01-12', 2, 'Arrêt de travail suite à pose de couronne dentaire. Éviter aliments durs.', '2026-01-10', 'dr.wafae', 'dr.wafae'),
    (4, 9, 2, '2025-12-01', '2025-12-03', 2, 'Certificat médical pour consultation pré-opératoire implant dentaire.', '2025-12-01', 'dr.wafae', 'dr.wafae');

-- Mise à jour des RDV avec dossier_medical_id (pour les RDV qui ont abouti à une consultation)
UPDATE RDV SET dossier_medical_id = 1 WHERE id = 1;  -- RDV 1 -> Dossier 1
UPDATE RDV SET dossier_medical_id = 3 WHERE id = 3;  -- RDV 3 -> Dossier 3
UPDATE RDV SET dossier_medical_id = 4 WHERE id = 4;  -- RDV 4 -> Dossier 4
UPDATE RDV SET dossier_medical_id = 5 WHERE id = 5;  -- RDV 5 -> Dossier 5

-- ==========================================================
-- DONNÉES DE SEED - FACTURES (pour la Caisse)
-- ==========================================================
-- Les factures sont générées automatiquement depuis les consultations, mais pour le seed on les crée manuellement
-- Seules les factures avec statut EN_ATTENTE ou PARTIELLEMENT_PAYEE apparaissent dans la caisse (reste > 0)
-- IMPORTANT: Une situation financière peut avoir plusieurs factures
-- La somme des totaleFacture des factures doit correspondre au totaleDesActes de la situation
-- La somme des totalePaye des factures doit correspondre au totalePaye de la situation
INSERT INTO Factures (id, situation_financiere_id, totaleFacture, totalePaye, reste, statut, dateFacture, dateCreation, creePar, modifiePar) VALUES
    -- Situation 1 (totaleDesActes=750, totalePaye=750): 2 factures qui totalisent 750
    -- Facture 1: Consultation + Détartrage = 150 + 300 = 450 (première consultation)
    (1, 1, 450.00, 450.00, 0.00, 'PAYEE', '2025-11-10 15:00:00', '2025-11-10', 'dr.wafae', 'dr.wafae'),
    -- Facture 2: Détartrage = 300 (deuxième consultation)
    (2, 1, 300.00, 300.00, 0.00, 'PAYEE', '2026-01-19 10:00:00', '2026-01-19', 'fz.sec', 'fz.sec'),  -- Payée aujourd'hui pour test
    
    -- Situation 2 (totaleDesActes=300, totalePaye=300): 1 facture
    (3, 2, 300.00, 300.00, 0.00, 'PAYEE', '2025-11-12 11:00:00', '2025-11-12', 'fz.sec', 'fz.sec'),  -- Dossier 2 (Patient 2 - Fatima Alaoui)
    
    -- Situation 3 (totaleDesActes=300, totalePaye=150): 1 facture partiellement payée
    (4, 3, 300.00, 150.00, 150.00, 'PARTIELLEMENT_PAYEE', '2025-11-15 15:20:00', '2025-11-15', 'dr.wafae', 'dr.wafae'),  -- Dossier 3 (Patient 3 - Mohammed Idrissi)
    
    -- Situation 4 (totaleDesActes=400, totalePaye=250): 1 facture partiellement payée
    (5, 4, 400.00, 250.00, 150.00, 'PARTIELLEMENT_PAYEE', '2026-01-08 14:30:00', '2026-01-08', 'dr.wafae', 'dr.wafae'),  -- Dossier 4 (Patient 4 - Aicha El Amrani)
    
    -- Situation 5 (totaleDesActes=2650, totalePaye=2650): 2 factures qui totalisent 2650
    -- Facture 1: Consultation = 150
    (6, 5, 150.00, 150.00, 0.00, 'PAYEE', '2025-11-20 16:00:00', '2025-11-20', 'dr.wafae', 'dr.wafae'),
    -- Facture 2: Couronne = 2500
    (7, 5, 2500.00, 2500.00, 0.00, 'PAYEE', '2026-01-10 15:45:00', '2026-01-10', 'dr.wafae', 'dr.wafae'),
    
    -- Situation 6 (totaleDesActes=300, totalePaye=150): 1 facture partiellement payée
    (8, 6, 300.00, 150.00, 150.00, 'PARTIELLEMENT_PAYEE', '2025-11-22 16:00:00', '2025-11-22', 'dr.wafae', 'dr.wafae'),  -- Dossier 6 (Patient 6 - Sanae Tazi)
    
    -- Situation 7 (totaleDesActes=800, totalePaye=800): 1 facture payée
    (9, 7, 800.00, 800.00, 0.00, 'PAYEE', '2026-01-19 16:30:00', '2026-01-19', 'dr.wafae', 'dr.wafae'),  -- Dossier 7 (Patient 7 - Hassan Mekouar) - Payée aujourd'hui
    
    -- Situation 8 (totaleDesActes=2000, totalePaye=1000): 1 facture partiellement payée (visible dans caisse)
    (10, 8, 2000.00, 1000.00, 1000.00, 'PARTIELLEMENT_PAYEE', '2025-11-28 10:15:00', '2025-11-28', 'dr.wafae', 'dr.wafae'),  -- Dossier 8 (Patient 8 - Nadia Seghrouchni)
    
    -- Situation 9 (totaleDesActes=5000, totalePaye=2500): 1 facture partiellement payée (visible dans caisse)
    (11, 9, 5000.00, 2500.00, 2500.00, 'PARTIELLEMENT_PAYEE', '2025-12-01 11:45:00', '2025-12-01', 'dr.wafae', 'dr.wafae'),  -- Dossier 9 (Patient 9 - Karim Lahlou)
    
    -- Situation 10 (totaleDesActes=200, totalePaye=200): 1 facture payée
    (12, 10, 200.00, 200.00, 0.00, 'PAYEE', '2025-12-03 12:00:00', '2025-12-03', 'fz.sec', 'fz.sec');  -- Dossier 10 (Patient 10 - Soukaina El Fassi)

-- ==========================================================
-- DONNÉES DE SEED - CHARGES ET REVENUS DU CABINET
-- ==========================================================
-- Charges du cabinet (cabinet_id = 1 : Cabinet Dentaire Alami)
INSERT INTO Charges (id, cabinet_id, titre, description, montant, date, dateCreation, creePar, modifiePar) VALUES
    -- Charges de novembre 2025
    (1, 1, 'Loyer mensuel', 'Loyer du local du cabinet - Novembre 2025', 15000.00, '2025-11-01 00:00:00', '2025-11-01', 'admin.omar', 'admin.omar'),
    (2, 1, 'Électricité', 'Facture d''électricité - Novembre 2025', 2500.00, '2025-11-05 00:00:00', '2025-11-05', 'admin.omar', 'admin.omar'),
    (3, 1, 'Eau', 'Facture d''eau - Novembre 2025', 800.00, '2025-11-08 00:00:00', '2025-11-08', 'admin.omar', 'admin.omar'),
    (4, 1, 'Internet et téléphonie', 'Abonnement internet et téléphonie - Novembre 2025', 1200.00, '2025-11-10 00:00:00', '2025-11-10', 'admin.omar', 'admin.omar'),
    (5, 1, 'Achat matériel dentaire', 'Achat de matériel dentaire (gants, seringues, etc.)', 3500.00, '2025-11-15 00:00:00', '2025-11-15', 'dr.wafae', 'dr.wafae'),
    (6, 1, 'Salaires personnel', 'Salaires du médecin et de la secrétaire - Novembre 2025', 33000.00, '2025-11-25 00:00:00', '2025-11-25', 'admin.omar', 'admin.omar'),
    
    -- Charges de décembre 2025
    (7, 1, 'Loyer mensuel', 'Loyer du local du cabinet - Décembre 2025', 15000.00, '2025-12-01 00:00:00', '2025-12-01', 'admin.omar', 'admin.omar'),
    (8, 1, 'Électricité', 'Facture d''électricité - Décembre 2025', 2800.00, '2025-12-05 00:00:00', '2025-12-05', 'admin.omar', 'admin.omar'),
    (9, 1, 'Eau', 'Facture d''eau - Décembre 2025', 850.00, '2025-12-08 00:00:00', '2025-12-08', 'admin.omar', 'admin.omar'),
    (10, 1, 'Internet et téléphonie', 'Abonnement internet et téléphonie - Décembre 2025', 1200.00, '2025-12-10 00:00:00', '2025-12-10', 'admin.omar', 'admin.omar'),
    (11, 1, 'Maintenance équipement', 'Maintenance du fauteuil dentaire et autres équipements', 4500.00, '2025-12-12 00:00:00', '2025-12-12', 'dr.wafae', 'dr.wafae'),
    (12, 1, 'Achat médicaments', 'Achat de médicaments pour le cabinet', 5000.00, '2025-12-15 00:00:00', '2025-12-15', 'dr.wafae', 'dr.wafae'),
    (13, 1, 'Salaires personnel', 'Salaires du médecin et de la secrétaire - Décembre 2025', 33000.00, '2025-12-25 00:00:00', '2025-12-25', 'admin.omar', 'admin.omar'),
    
    -- Charges de janvier 2026
    (14, 1, 'Loyer mensuel', 'Loyer du local du cabinet - Janvier 2026', 15000.00, '2026-01-01 00:00:00', '2026-01-01', 'admin.omar', 'admin.omar'),
    (15, 1, 'Électricité', 'Facture d''électricité - Janvier 2026', 2700.00, '2026-01-05 00:00:00', '2026-01-05', 'admin.omar', 'admin.omar'),
    (16, 1, 'Eau', 'Facture d''eau - Janvier 2026', 900.00, '2026-01-08 00:00:00', '2026-01-08', 'admin.omar', 'admin.omar'),
    (17, 1, 'Internet et téléphonie', 'Abonnement internet et téléphonie - Janvier 2026', 1200.00, '2026-01-10 00:00:00', '2026-01-10', 'admin.omar', 'admin.omar'),
    (18, 1, 'Assurance professionnelle', 'Assurance responsabilité civile professionnelle annuelle', 15000.00, '2026-01-15 00:00:00', '2026-01-15', 'admin.omar', 'admin.omar'),
    (19, 1, 'Formation continue', 'Formation continue du médecin - Implantologie', 8000.00, '2026-01-18 00:00:00', '2026-01-18', 'dr.wafae', 'dr.wafae');

-- Revenus du cabinet (cabinet_id = 1 : Cabinet Dentaire Alami)
-- IMPORTANT: Les revenus doivent correspondre EXACTEMENT aux montants payés (totalePaye) des factures
-- Chaque facture payée (même partiellement) génère un revenu égal au montant effectivement payé
-- Relation: Facture.totalePaye = Revenue.montant (pour chaque facture payée)
INSERT INTO Revenues (id, cabinet_id, titre, description, montant, date, dateCreation, creePar, modifiePar) VALUES
    -- Factures PAYEE (totalePaye = totaleFacture)
    -- Facture 1 (id=1): 450 MAD payée le 2025-11-10
    (1, 1, 'Paiement facture #1', 'Paiement facture consultation + détartrage - Patient 1', 450.00, '2025-11-10 16:00:00', '2025-11-10', 'fz.sec', 'fz.sec'),
    
    -- Facture 3 (id=3): 300 MAD payée le 2025-11-12
    (2, 1, 'Paiement facture #3', 'Paiement facture consultation + détartrage - Patient 2', 300.00, '2025-11-12 11:00:00', '2025-11-12', 'fz.sec', 'fz.sec'),
    
    -- Facture 6 (id=6): 150 MAD payée le 2025-11-20
    (3, 1, 'Paiement facture #6', 'Paiement facture consultation - Patient 5', 150.00, '2025-11-20 16:30:00', '2025-11-20', 'fz.sec', 'fz.sec'),
    
    -- Facture 7 (id=7): 2500 MAD payée le 2026-01-10
    (4, 1, 'Paiement facture #7', 'Paiement facture couronne céramo-métallique - Patient 5', 2500.00, '2026-01-10 16:00:00', '2026-01-10', 'fz.sec', 'fz.sec'),
    
    -- Facture 12 (id=12): 200 MAD payée le 2025-12-03
    (5, 1, 'Paiement facture #12', 'Paiement facture consultation orthodontique - Patient 10', 200.00, '2025-12-03 12:30:00', '2025-12-03', 'fz.sec', 'fz.sec'),
    
    -- Facture 2 (id=2): 300 MAD payée le 2026-01-19
    (6, 1, 'Paiement facture #2', 'Paiement facture détartrage - Patient 1', 300.00, '2026-01-19 10:30:00', '2026-01-19', 'fz.sec', 'fz.sec'),
    
    -- Facture 9 (id=9): 800 MAD payée le 2026-01-19
    (7, 1, 'Paiement facture #9', 'Paiement facture extraction dent de sagesse - Patient 7', 800.00, '2026-01-19 17:00:00', '2026-01-19', 'fz.sec', 'fz.sec'),
    
    -- Factures PARTIELLEMENT_PAYEE (totalePaye < totaleFacture)
    -- Facture 4 (id=4): 150 MAD payée (sur 300) le 2025-11-15
    (8, 1, 'Paiement partiel facture #4', 'Paiement partiel facture extraction - Patient 3 (150/300)', 150.00, '2025-11-15 16:00:00', '2025-11-15', 'fz.sec', 'fz.sec'),
    
    -- Facture 8 (id=8): 150 MAD payée (sur 300) le 2025-11-22
    (9, 1, 'Paiement partiel facture #8', 'Paiement partiel facture détartrage - Patient 6 (150/300)', 150.00, '2025-11-22 16:30:00', '2025-11-22', 'fz.sec', 'fz.sec'),
    
    -- Facture 10 (id=10): 1000 MAD payée (sur 2000) le 2025-11-28
    (10, 1, 'Paiement partiel facture #10', 'Paiement partiel facture blanchiment - Patient 8 (1000/2000)', 1000.00, '2025-11-28 16:00:00', '2025-11-28', 'fz.sec', 'fz.sec'),
    
    -- Facture 11 (id=11): 2500 MAD payée (sur 5000) le 2025-12-01
    (11, 1, 'Paiement partiel facture #11', 'Paiement partiel facture implant dentaire - Patient 9 (2500/5000)', 2500.00, '2025-12-01 12:00:00', '2025-12-01', 'fz.sec', 'fz.sec'),
    
    -- Facture 5 (id=5): 250 MAD payée (sur 400) le 2026-01-08
    (12, 1, 'Paiement partiel facture #5', 'Paiement partiel facture consultation + obturation - Patient 4 (250/400)', 250.00, '2026-01-08 15:00:00', '2026-01-08', 'fz.sec', 'fz.sec');

