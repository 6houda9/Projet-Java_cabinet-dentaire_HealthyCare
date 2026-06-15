package ma.emsi.repository.common;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import ma.emsi.entities.modules.enums.*;
import ma.emsi.entities.modules.users.*;

public final class RowMappers {

    private RowMappers(){}

    // ... mapPatient & mapAntecedent déjà présents

    public static Utilisateur mapUtilisateur(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getLong("id"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        u.setAdresse(rs.getString("adresse"));
        u.setCin(rs.getString("cin"));
        u.setTel(rs.getString("tel"));
        u.setAvatar(rs.getString("avatar"));
        u.setSexe(Sexe.valueOf(rs.getString("sexe")));
        u.setLogin(rs.getString("login"));
        u.setMotDePasse(rs.getString("motDePasse"));

        Date ld = rs.getDate("lastLoginDate");
        if (ld != null) u.setLastLoginDate(ld.toLocalDate());
        Date dn = rs.getDate("dateNaissance");
        if (dn != null) u.setDateNaissance(dn.toLocalDate());

        Date dc = rs.getDate("dateCreation");
        if (dc != null) u.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) u.setDateDerniereModification(dm.toLocalDateTime());
        u.setCreePar(rs.getString("creePar"));
        u.setModifiePar(rs.getString("modifiePar"));

        return u;
    }

    public static Role mapRole(ResultSet rs) throws SQLException {
        Role r = new Role();
        r.setId(rs.getLong("id"));
        r.setLibelle(rs.getString("libelle"));
        r.setType(RoleType.valueOf(rs.getString("type")));

        Date dc = rs.getDate("dateCreation");
        if (dc != null) r.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) r.setDateDerniereModification(dm.toLocalDateTime());
        r.setCreePar(rs.getString("creePar"));
        r.setModifiePar(rs.getString("modifiePar"));

        return r;
    }

    // ------- Staff (pour la navigation Cabinet <-> Staff) -------
    public static Staff mapStaff(ResultSet rs) throws SQLException {
        Staff s = new Staff();

        // Champs Utilisateur hérités
        s.setId(rs.getLong("id"));
        s.setNom(rs.getString("nom"));
        s.setEmail(rs.getString("email"));
        s.setAdresse(rs.getString("adresse"));
        s.setCin(rs.getString("cin"));
        s.setTel(rs.getString("tel"));
        s.setPrenom(rs.getString("prenom"));
        s.setAvatar(rs.getString("avatar"));
        s.setSexe(Sexe.valueOf(rs.getString("sexe")));
        s.setLogin(rs.getString("login"));
        s.setMotDePasse(rs.getString("motDePasse"));

        var lastLogin = rs.getDate("lastLoginDate");
        if (lastLogin != null) s.setLastLoginDate(lastLogin.toLocalDate());
        var dn = rs.getDate("dateNaissance");
        if (dn != null) s.setDateNaissance(dn.toLocalDate());

        var dc = rs.getDate("dateCreation");
        if (dc != null) s.setDateCreation(dc.toLocalDate());
        var dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) s.setDateDerniereModification(dm.toLocalDateTime());
        s.setCreePar(rs.getString("creePar"));
        s.setModifiePar(rs.getString("modifiePar"));

        // Champs Staff
        double salaire = rs.getDouble("salaire");
        if (!rs.wasNull()) s.setSalaire(salaire);

        double prime = rs.getDouble("prime");
        if (!rs.wasNull()) s.setPrime(prime);

        var dr = rs.getDate("dateRecrutement");
        if (dr != null) s.setDateRecrutement(dr.toLocalDate());

        int solde = rs.getInt("soldeConge");
        if (!rs.wasNull()) s.setSoldeConge(solde);

        // Cabinet ID
        Long cabinetId = rs.getLong("cabinet_id");
        if (!rs.wasNull()) s.setCabinetId(cabinetId);

        return s;
    }

    public static Admin mapAdmin(ResultSet rs) throws SQLException {
        Admin a = new Admin();
        // On réutilise la même logique que Staff
        // (Admin n'ajoute pas de champs)
        // => on remplit les champs hérités "à la main"

        a.setId(rs.getLong("id"));
        a.setNom(rs.getString("nom"));
        a.setEmail(rs.getString("email"));
        a.setAdresse(rs.getString("adresse"));
        a.setCin(rs.getString("cin"));
        a.setTel(rs.getString("tel"));
        a.setPrenom(rs.getString("prenom"));
        a.setAvatar(rs.getString("avatar"));
        a.setSexe(Sexe.valueOf(rs.getString("sexe")));
        a.setLogin(rs.getString("login"));
        a.setMotDePasse(rs.getString("motDePasse"));

        var lastLogin = rs.getDate("lastLoginDate");
        if (lastLogin != null) a.setLastLoginDate(lastLogin.toLocalDate());
        var dn = rs.getDate("dateNaissance");
        if (dn != null) a.setDateNaissance(dn.toLocalDate());

        var dc = rs.getDate("dateCreation");
        if (dc != null) a.setDateCreation(dc.toLocalDate());
        var dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) a.setDateDerniereModification(dm.toLocalDateTime());
        a.setCreePar(rs.getString("creePar"));
        a.setModifiePar(rs.getString("modifiePar"));

        double salaire = rs.getDouble("salaire");
        if (!rs.wasNull()) a.setSalaire(salaire);

        double prime = rs.getDouble("prime");
        if (!rs.wasNull()) a.setPrime(prime);

        var dr = rs.getDate("dateRecrutement");
        if (dr != null) a.setDateRecrutement(dr.toLocalDate());

        int solde = rs.getInt("soldeConge");
        if (!rs.wasNull()) a.setSoldeConge(solde);

        // Cabinet ID
        Long cabinetId = rs.getLong("cabinet_id");
        if (!rs.wasNull()) a.setCabinetId(cabinetId);

        return a;
    }


    public static Medecin mapMedecin(ResultSet rs) throws SQLException {
        Medecin m = new Medecin();

        // Champs Utilisateur + Staff
        m.setId(rs.getLong("id"));
        m.setNom(rs.getString("nom"));
        m.setEmail(rs.getString("email"));
        m.setAdresse(rs.getString("adresse"));
        m.setCin(rs.getString("cin"));
        m.setTel(rs.getString("tel"));
        m.setPrenom(rs.getString("prenom"));
        m.setAvatar(rs.getString("avatar"));
        m.setSexe(Sexe.valueOf(rs.getString("sexe")));
        m.setLogin(rs.getString("login"));
        m.setMotDePasse(rs.getString("motDePasse"));

        var lastLogin = rs.getDate("lastLoginDate");
        if (lastLogin != null) m.setLastLoginDate(lastLogin.toLocalDate());
        var dn = rs.getDate("dateNaissance");
        if (dn != null) m.setDateNaissance(dn.toLocalDate());

        var dc = rs.getDate("dateCreation");
        if (dc != null) m.setDateCreation(dc.toLocalDate());
        var dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) m.setDateDerniereModification(dm.toLocalDateTime());
        m.setCreePar(rs.getString("creePar"));
        m.setModifiePar(rs.getString("modifiePar"));

        double salaire = rs.getDouble("salaire");
        if (!rs.wasNull()) m.setSalaire(salaire);

        double prime = rs.getDouble("prime");
        if (!rs.wasNull()) m.setPrime(prime);

        var dr = rs.getDate("dateRecrutement");
        if (dr != null) m.setDateRecrutement(dr.toLocalDate());

        int solde = rs.getInt("soldeConge");
        if (!rs.wasNull()) m.setSoldeConge(solde);

        // Cabinet ID
        Long cabinetId = rs.getLong("cabinet_id");
        if (!rs.wasNull()) m.setCabinetId(cabinetId);

        // Spécifique medecin
        m.setSpecialite(rs.getString("specialite"));

        return m;
    }

    public static Secretaire mapSecretaire(ResultSet rs) throws SQLException {
        Secretaire s = new Secretaire();

        // Champs Utilisateur + Staff
        s.setId(rs.getLong("id"));
        s.setNom(rs.getString("nom"));
        s.setEmail(rs.getString("email"));
        s.setAdresse(rs.getString("adresse"));
        s.setCin(rs.getString("cin"));
        s.setTel(rs.getString("tel"));
        s.setPrenom(rs.getString("prenom"));
        s.setAvatar(rs.getString("avatar"));
        s.setSexe(Sexe.valueOf(rs.getString("sexe")));
        s.setLogin(rs.getString("login"));
        s.setMotDePasse(rs.getString("motDePasse"));

        var lastLogin = rs.getDate("lastLoginDate");
        if (lastLogin != null) s.setLastLoginDate(lastLogin.toLocalDate());
        var dn = rs.getDate("dateNaissance");
        if (dn != null) s.setDateNaissance(dn.toLocalDate());

        var dc = rs.getDate("dateCreation");
        if (dc != null) s.setDateCreation(dc.toLocalDate());
        var dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) s.setDateDerniereModification(dm.toLocalDateTime());
        s.setCreePar(rs.getString("creePar"));
        s.setModifiePar(rs.getString("modifiePar"));

        double salaire = rs.getDouble("salaire");
        if (!rs.wasNull()) s.setSalaire(salaire);

        double prime = rs.getDouble("prime");
        if (!rs.wasNull()) s.setPrime(prime);

        var dr = rs.getDate("dateRecrutement");
        if (dr != null) s.setDateRecrutement(dr.toLocalDate());

        int solde = rs.getInt("soldeConge");
        if (!rs.wasNull()) s.setSoldeConge(solde);

        // Cabinet ID
        Long cabinetId = rs.getLong("cabinet_id");
        if (!rs.wasNull()) s.setCabinetId(cabinetId);

        // Spécifique Secretaire
        s.setNumCNSS(rs.getString("numCNSS"));

        double commission = rs.getDouble("commission");
        if (!rs.wasNull()) s.setCommission(commission);

        return s;
    }

    // ========== DOSSIER MEDICAL MODULE ==========
    
    /**
     * Mappe un ResultSet vers une entité Acte
     */
    public static ma.emsi.entities.modules.dossierMedical.Acte mapActe(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.dossierMedical.Acte acte = new ma.emsi.entities.modules.dossierMedical.Acte();
        
        acte.setId(rs.getLong("id"));
        acte.setLibelle(rs.getString("libelle"));
        acte.setCategorie(rs.getString("categorie"));
        
        double prixBase = rs.getDouble("prixBase");
        if (!rs.wasNull()) acte.setPrixBase(prixBase);
        
        Date dc = rs.getDate("dateCreation");
        if (dc != null) acte.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) acte.setDateDerniereModification(dm.toLocalDateTime());
        acte.setCreePar(rs.getString("creePar"));
        acte.setModifiePar(rs.getString("modifiePar"));
        
        return acte;
    }
    
    /**
     * Mappe un ResultSet vers une entité Medicament
     */
    public static ma.emsi.entities.modules.dossierMedical.Medicament mapMedicament(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.dossierMedical.Medicament medicament = new ma.emsi.entities.modules.dossierMedical.Medicament();
        
        medicament.setId(rs.getLong("id"));
        medicament.setNom(rs.getString("nom"));
        medicament.setLaboratoire(rs.getString("laboratoire"));
        medicament.setType(rs.getString("type"));
        
        String formeStr = rs.getString("forme");
        if (formeStr != null && !formeStr.isBlank()) {
            medicament.setForme(ma.emsi.entities.modules.enums.FormeMedicament.valueOf(formeStr));
        }
        
        medicament.setRemboursable(rs.getBoolean("remboursable"));
        
        double prixUnitaire = rs.getDouble("prixUnitaire");
        if (!rs.wasNull()) medicament.setPrixUnitaire(prixUnitaire);
        
        medicament.setDescription(rs.getString("description"));
        
        Date dc = rs.getDate("dateCreation");
        if (dc != null) medicament.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) medicament.setDateDerniereModification(dm.toLocalDateTime());
        medicament.setCreePar(rs.getString("creePar"));
        medicament.setModifiePar(rs.getString("modifiePar"));
        
        return medicament;
    }
    
    /**
     * Mappe un ResultSet vers une entité DossierMedical
     * Note: Ne charge pas les relations (consultations, ordonnances, etc.)
     * Utiliser loadComplete() dans le repository pour charger avec relations
     */
    public static ma.emsi.entities.modules.dossierMedical.DossierMedical mapDossierMedical(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.dossierMedical.DossierMedical dossier = new ma.emsi.entities.modules.dossierMedical.DossierMedical();
        
        dossier.setId(rs.getLong("id"));
        
        // dateCreation est un champ spécifique de DossierMedical (pas de BaseEntity)
        Date dateCreation = rs.getDate("dateCreation");
        if (dateCreation != null) dossier.setDateCreation(dateCreation.toLocalDate());
        
        // Patient sera chargé séparément si nécessaire (via patientId)
        // dossier.setPatient(...) sera fait dans le repository
        
        // Champs BaseEntity
        Date dc = rs.getDate("dateCreation");
        if (dc != null) dossier.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) dossier.setDateDerniereModification(dm.toLocalDateTime());
        dossier.setCreePar(rs.getString("creePar"));
        dossier.setModifiePar(rs.getString("modifiePar"));
        
        return dossier;
    }
    
    /**
     * Mappe un ResultSet vers une entité Consultation
     * Note: Ne charge pas les relations complètes (dossierMedical, medecin, interventions), mais charge au moins les IDs
     */
    public static ma.emsi.entities.modules.dossierMedical.Consultation mapConsultation(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.dossierMedical.Consultation consultation = new ma.emsi.entities.modules.dossierMedical.Consultation();
        
        consultation.setId(rs.getLong("id"));
        
        Date dateConsultation = rs.getDate("dateConsultation");
        if (dateConsultation != null) consultation.setDateConsultation(dateConsultation.toLocalDate());
        
        String statutStr = rs.getString("statut");
        if (statutStr != null && !statutStr.isBlank()) {
            consultation.setStatut(ma.emsi.entities.modules.enums.StatutConsultation.valueOf(statutStr));
        }
        
        consultation.setObservationMedecin(rs.getString("observationMedecin"));
        
        // Charger le dossierMedical avec juste l'ID (si disponible)
        try {
            Long dossierId = rs.getLong("dossier_medical_id");
            if (!rs.wasNull() && dossierId != null) {
                ma.emsi.entities.modules.dossierMedical.DossierMedical dossier = new ma.emsi.entities.modules.dossierMedical.DossierMedical();
                dossier.setId(dossierId);
                consultation.setDossierMedical(dossier);
            }
        } catch (SQLException e) {
            // Si la colonne n'existe pas, ignorer (pour compatibilité)
        }
        
        // Charger le médecin avec juste l'ID (nécessaire pour les mises à jour)
        try {
            Long medecinId = rs.getLong("medecin_id");
            if (!rs.wasNull() && medecinId != null) {
                ma.emsi.entities.modules.users.Medecin medecin = new ma.emsi.entities.modules.users.Medecin();
                medecin.setId(medecinId);
                consultation.setMedecin(medecin);
            }
        } catch (SQLException e) {
            // Si la colonne n'existe pas, ignorer (pour compatibilité)
        }
        
        Date dc = rs.getDate("dateCreation");
        if (dc != null) consultation.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) consultation.setDateDerniereModification(dm.toLocalDateTime());
        consultation.setCreePar(rs.getString("creePar"));
        consultation.setModifiePar(rs.getString("modifiePar"));
        
        return consultation;
    }
    
    /**
     * Mappe un ResultSet vers une entité Consultation avec les données du médecin (JOIN)
     */
    public static ma.emsi.entities.modules.dossierMedical.Consultation mapConsultationWithMedecin(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.dossierMedical.Consultation consultation = mapConsultation(rs);
        
        // Charger les données du médecin si disponibles
        try {
            Long medecinId = rs.getLong("medecin_id");
            if (!rs.wasNull() && medecinId != null) {
                ma.emsi.entities.modules.users.Medecin medecin = new ma.emsi.entities.modules.users.Medecin();
                medecin.setId(medecinId);
                
                // Récupérer nom et prénom depuis le JOIN
                String medecinNom = rs.getString("medecin_nom");
                String medecinPrenom = rs.getString("medecin_prenom");
                if (medecinNom != null) medecin.setNom(medecinNom);
                if (medecinPrenom != null) medecin.setPrenom(medecinPrenom);
                
                consultation.setMedecin(medecin);
            }
        } catch (SQLException e) {
            // Si les colonnes n'existent pas, ignorer (pour compatibilité avec les requêtes sans JOIN)
        }
        
        return consultation;
    }
    
    /**
     * Mappe un ResultSet vers une entité InterventionMedecin
     */
    public static ma.emsi.entities.modules.dossierMedical.InterventionMedecin mapInterventionMedecin(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.dossierMedical.InterventionMedecin intervention = new ma.emsi.entities.modules.dossierMedical.InterventionMedecin();
        
        intervention.setId(rs.getLong("id"));
        
        double prixPatient = rs.getDouble("prixPatient");
        if (!rs.wasNull()) intervention.setPrixPatient(prixPatient);
        
        int numDent = rs.getInt("numDent");
        if (!rs.wasNull()) intervention.setNumDent(numDent);
        
        long consultationId = rs.getLong("consultation_id");
        if (!rs.wasNull()) intervention.setConsultationId(consultationId);
        
        long acteId = rs.getLong("acte_id");
        if (!rs.wasNull()) intervention.setActeId(acteId);
        
        Date dc = rs.getDate("dateCreation");
        if (dc != null) intervention.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) intervention.setDateDerniereModification(dm.toLocalDateTime());
        intervention.setCreePar(rs.getString("creePar"));
        intervention.setModifiePar(rs.getString("modifiePar"));
        
        return intervention;
    }
    
    /**
     * Mappe un ResultSet vers une entité Ordonnance
     */
    public static ma.emsi.entities.modules.dossierMedical.Ordonnance mapOrdonnance(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.dossierMedical.Ordonnance ordonnance = new ma.emsi.entities.modules.dossierMedical.Ordonnance();
        
        ordonnance.setId(rs.getLong("id"));
        
        Date date = rs.getDate("date");
        if (date != null) ordonnance.setDate(date.toLocalDate());
        
        Date dc = rs.getDate("dateCreation");
        if (dc != null) ordonnance.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) ordonnance.setDateDerniereModification(dm.toLocalDateTime());
        ordonnance.setCreePar(rs.getString("creePar"));
        ordonnance.setModifiePar(rs.getString("modifiePar"));
        
        return ordonnance;
    }
    
    /**
     * Mappe un ResultSet vers une entité Ordonnance avec les données du médecin (JOIN)
     */
    public static ma.emsi.entities.modules.dossierMedical.Ordonnance mapOrdonnanceWithMedecin(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.dossierMedical.Ordonnance ordonnance = mapOrdonnance(rs);
        
        // Charger les données du médecin si disponibles
        try {
            Long medecinId = rs.getLong("medecin_id");
            if (!rs.wasNull() && medecinId != null) {
                ma.emsi.entities.modules.users.Medecin medecin = new ma.emsi.entities.modules.users.Medecin();
                medecin.setId(medecinId);
                
                // Récupérer nom et prénom depuis le JOIN
                String medecinNom = rs.getString("medecin_nom");
                String medecinPrenom = rs.getString("medecin_prenom");
                if (medecinNom != null) medecin.setNom(medecinNom);
                if (medecinPrenom != null) medecin.setPrenom(medecinPrenom);
                
                ordonnance.setMedecin(medecin);
            }
        } catch (SQLException e) {
            // Si les colonnes n'existent pas, ignorer (pour compatibilité avec les requêtes sans JOIN)
        }
        
        return ordonnance;
    }
    
    /**
     * Mappe un ResultSet vers une entité Prescription
     */
    public static ma.emsi.entities.modules.dossierMedical.Prescription mapPrescription(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.dossierMedical.Prescription prescription = new ma.emsi.entities.modules.dossierMedical.Prescription();
        
        prescription.setId(rs.getLong("id"));
        
        int quantite = rs.getInt("quantite");
        if (!rs.wasNull()) prescription.setQuantite(quantite);
        
        prescription.setFrequence(rs.getString("frequence"));
        
        int dureeEnJours = rs.getInt("dureeEnJours");
        if (!rs.wasNull()) prescription.setDureeEnJours(dureeEnJours);
        
        Date dc = rs.getDate("dateCreation");
        if (dc != null) prescription.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) prescription.setDateDerniereModification(dm.toLocalDateTime());
        prescription.setCreePar(rs.getString("creePar"));
        prescription.setModifiePar(rs.getString("modifiePar"));
        
        return prescription;
    }
    
    /**
     * Mappe un ResultSet vers une entité Facture
     */
    public static ma.emsi.entities.modules.dossierMedical.Facture mapFacture(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.dossierMedical.Facture facture = new ma.emsi.entities.modules.dossierMedical.Facture();
        
        facture.setId(rs.getLong("id"));
        
        double totaleFacture = rs.getDouble("totaleFacture");
        if (!rs.wasNull()) facture.setTotaleFacture(totaleFacture);
        
        double totalePaye = rs.getDouble("totalePaye");
        if (!rs.wasNull()) facture.setTotalePaye(totalePaye);
        
        double reste = rs.getDouble("reste");
        if (!rs.wasNull()) facture.setReste(reste);
        
        String statutStr = rs.getString("statut");
        if (statutStr != null && !statutStr.isBlank()) {
            facture.setStatut(ma.emsi.entities.modules.enums.StatutFacture.valueOf(statutStr));
        }
        
        Timestamp dateFacture = rs.getTimestamp("dateFacture");
        if (dateFacture != null) facture.setDateFacture(dateFacture.toLocalDateTime());
        
        // Charger la situationFinanciere avec juste l'ID (si disponible)
        try {
            Long situationId = rs.getLong("situation_financiere_id");
            if (!rs.wasNull() && situationId != null) {
                ma.emsi.entities.modules.dossierMedical.SituationFinanciere situation = 
                    new ma.emsi.entities.modules.dossierMedical.SituationFinanciere();
                situation.setId(situationId);
                facture.setSituationFinanciere(situation);
            }
        } catch (SQLException e) {
            // Si la colonne n'existe pas, ignorer (pour compatibilité)
        }
        
        Date dc = rs.getDate("dateCreation");
        if (dc != null) facture.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) facture.setDateDerniereModification(dm.toLocalDateTime());
        facture.setCreePar(rs.getString("creePar"));
        facture.setModifiePar(rs.getString("modifiePar"));
        
        return facture;
    }
    
    /**
     * Mappe un ResultSet vers une entité Facture avec les données du patient (JOIN)
     */
    public static ma.emsi.entities.modules.dossierMedical.Facture mapFactureWithPatient(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.dossierMedical.Facture facture = mapFacture(rs);
        
        // Charger les données du patient via la situation financière et le dossier médical
        try {
            String patientNom = rs.getString("patient_nom");
            if (patientNom != null && !patientNom.trim().isEmpty()) {
                // S'assurer que la SituationFinanciere existe
                if (facture.getSituationFinanciere() == null) {
                    ma.emsi.entities.modules.dossierMedical.SituationFinanciere situation = 
                        new ma.emsi.entities.modules.dossierMedical.SituationFinanciere();
                    Long situationId = rs.getLong("situation_financiere_id");
                    if (!rs.wasNull() && situationId != null) {
                        situation.setId(situationId);
                    }
                    facture.setSituationFinanciere(situation);
                }
                
                // Créer le dossier médical avec le patient
                ma.emsi.entities.modules.dossierMedical.DossierMedical dossier = 
                    new ma.emsi.entities.modules.dossierMedical.DossierMedical();
                
                ma.emsi.entities.modules.patient.Patient patient = 
                    new ma.emsi.entities.modules.patient.Patient();
                patient.setNom(patientNom.trim());
                dossier.setPatient(patient);
                
                facture.getSituationFinanciere().setDossierMedical(dossier);
            }
        } catch (SQLException e) {
            // Si les colonnes n'existent pas, ignorer (pour compatibilité avec les requêtes sans JOIN)
        }
        
        return facture;
    }
    
    /**
     * Mappe un ResultSet vers une entité SituationFinanciere
     */
    public static ma.emsi.entities.modules.dossierMedical.SituationFinanciere mapSituationFinanciere(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.dossierMedical.SituationFinanciere situation = new ma.emsi.entities.modules.dossierMedical.SituationFinanciere();
        
        situation.setId(rs.getLong("id"));
        
        double totaleDesActes = rs.getDouble("totaleDesActes");
        if (!rs.wasNull()) situation.setTotaleDesActes(totaleDesActes);
        
        double totalePaye = rs.getDouble("totalePaye");
        if (!rs.wasNull()) situation.setTotalePaye(totalePaye);
        
        double credit = rs.getDouble("credit");
        if (!rs.wasNull()) situation.setCredit(credit);
        
        String statutStr = rs.getString("statut");
        if (statutStr != null && !statutStr.isBlank()) {
            situation.setStatut(ma.emsi.entities.modules.enums.StatutSituationFinanciere.valueOf(statutStr));
        }
        
        situation.setEnPromo(rs.getBoolean("enPromo"));
        
        Date dc = rs.getDate("dateCreation");
        if (dc != null) situation.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) situation.setDateDerniereModification(dm.toLocalDateTime());
        situation.setCreePar(rs.getString("creePar"));
        situation.setModifiePar(rs.getString("modifiePar"));
        
        return situation;
    }
    
    /**
     * Mappe un ResultSet vers une entité Certificat
     */
    public static ma.emsi.entities.modules.dossierMedical.Certificat mapCertificat(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.dossierMedical.Certificat certificat = new ma.emsi.entities.modules.dossierMedical.Certificat();
        
        certificat.setId(rs.getLong("id"));
        
        Date dateDebut = rs.getDate("dateDebut");
        if (dateDebut != null) certificat.setDateDebut(dateDebut.toLocalDate());
        
        Date dateFin = rs.getDate("dateFin");
        if (dateFin != null) certificat.setDateFin(dateFin.toLocalDate());
        
        int duree = rs.getInt("duree");
        if (!rs.wasNull()) certificat.setDuree(duree);
        
        certificat.setNoteMedecin(rs.getString("noteMedecin"));
        
        Date dc = rs.getDate("dateCreation");
        if (dc != null) certificat.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) certificat.setDateDerniereModification(dm.toLocalDateTime());
        certificat.setCreePar(rs.getString("creePar"));
        certificat.setModifiePar(rs.getString("modifiePar"));
        
        return certificat;
    }
    
    /**
     * Mappe un ResultSet vers une entité Certificat avec les données du médecin (JOIN)
     */
    public static ma.emsi.entities.modules.dossierMedical.Certificat mapCertificatWithMedecin(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.dossierMedical.Certificat certificat = mapCertificat(rs);
        
        // Charger les données du médecin si disponibles
        try {
            Long medecinId = rs.getLong("medecin_id");
            if (!rs.wasNull() && medecinId != null) {
                ma.emsi.entities.modules.users.Medecin medecin = new ma.emsi.entities.modules.users.Medecin();
                medecin.setId(medecinId);
                
                // Récupérer nom et prénom depuis le JOIN
                String medecinNom = rs.getString("medecin_nom");
                String medecinPrenom = rs.getString("medecin_prenom");
                if (medecinNom != null) medecin.setNom(medecinNom);
                if (medecinPrenom != null) medecin.setPrenom(medecinPrenom);
                
                certificat.setMedecin(medecin);
            }
        } catch (SQLException e) {
            // Si les colonnes n'existent pas, ignorer (pour compatibilité avec les requêtes sans JOIN)
        }
        
        return certificat;
    }
    
    // ========== PATIENT MODULE ==========
    
    /**
     * Mappe un ResultSet vers une entité Patient
     */
    public static ma.emsi.entities.modules.patient.Patient mapPatient(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.patient.Patient patient = new ma.emsi.entities.modules.patient.Patient();
        
        patient.setId(rs.getLong("id"));
        patient.setNom(rs.getString("nom"));
        patient.setPrenom(rs.getString("prenom"));
        patient.setAdresse(rs.getString("adresse"));
        patient.setTelephone(rs.getString("telephone"));
        patient.setEmail(rs.getString("email"));
        
        Date dateNaissance = rs.getDate("dateNaissance");
        if (dateNaissance != null) patient.setDateNaissance(dateNaissance.toLocalDate());
        
        String sexeStr = rs.getString("sexe");
        if (sexeStr != null && !sexeStr.isBlank()) {
            patient.setSexe(ma.emsi.entities.modules.enums.Sexe.valueOf(sexeStr));
        }
        
        String assuranceStr = rs.getString("assurance");
        if (assuranceStr != null && !assuranceStr.isBlank()) {
            try {
                patient.setAssurance(ma.emsi.entities.modules.enums.Assurance.valueOf(assuranceStr));
            } catch (IllegalArgumentException e) {
                // Gérer les valeurs différentes (Autre vs AUTRE, etc.)
                if (assuranceStr.equalsIgnoreCase("Autre")) {
                    patient.setAssurance(ma.emsi.entities.modules.enums.Assurance.Autre);
                } else if (assuranceStr.equalsIgnoreCase("Aucune") || assuranceStr.equalsIgnoreCase("SANS")) {
                    patient.setAssurance(ma.emsi.entities.modules.enums.Assurance.Aucune);
                }
            }
        }
        
        Date dc = rs.getDate("dateCreation");
        if (dc != null) patient.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) patient.setDateDerniereModification(dm.toLocalDateTime());
        patient.setCreePar(rs.getString("creePar"));
        patient.setModifiePar(rs.getString("modifiePar"));
        
        return patient;
    }
    
    /**
     * Mappe un ResultSet vers une entité Antecedent
     */
    public static ma.emsi.entities.modules.patient.Antecedent mapAntecedent(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.patient.Antecedent antecedent = new ma.emsi.entities.modules.patient.Antecedent();
        
        antecedent.setId(rs.getLong("id"));
        antecedent.setNom(rs.getString("nom"));
        
        String categorieStr = rs.getString("categorie");
        if (categorieStr != null && !categorieStr.isBlank()) {
            antecedent.setCategorie(ma.emsi.entities.modules.enums.CategorieAntecedent.valueOf(categorieStr));
        }
        
        String niveauRisqueStr = rs.getString("niveauRisque");
        if (niveauRisqueStr != null && !niveauRisqueStr.isBlank()) {
            antecedent.setNiveauRisque(ma.emsi.entities.modules.enums.NiveauRisque.valueOf(niveauRisqueStr));
        }
        
        Date dc = rs.getDate("dateCreation");
        if (dc != null) antecedent.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) antecedent.setDateDerniereModification(dm.toLocalDateTime());
        antecedent.setCreePar(rs.getString("creePar"));
        antecedent.setModifiePar(rs.getString("modifiePar"));
        
        return antecedent;
    }
    
    // ========== CABINET MODULE ==========
    
    /**
     * Mappe un ResultSet vers une entité CabinetMedical
     */
    public static ma.emsi.entities.modules.cabinet.CabinetMedical mapCabinetMedical(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.cabinet.CabinetMedical cabinet = new ma.emsi.entities.modules.cabinet.CabinetMedical();
        
        cabinet.setId(rs.getLong("id"));
        cabinet.setNom(rs.getString("nom"));
        cabinet.setEmail(rs.getString("email"));
        cabinet.setLogo(rs.getString("logo"));
        cabinet.setAdresse(rs.getString("adresse"));
        cabinet.setCin(rs.getString("cin"));
        cabinet.setTel1(rs.getString("tel1"));
        cabinet.setTel2(rs.getString("tel2"));
        cabinet.setSiteWeb(rs.getString("siteWeb"));
        cabinet.setInstagram(rs.getString("instagram"));
        cabinet.setFacebook(rs.getString("facebook"));
        cabinet.setDescription(rs.getString("description"));
        
        Date dc = rs.getDate("dateCreation");
        if (dc != null) cabinet.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) cabinet.setDateDerniereModification(dm.toLocalDateTime());
        cabinet.setCreePar(rs.getString("creePar"));
        cabinet.setModifiePar(rs.getString("modifiePar"));
        
        return cabinet;
    }
    
    /**
     * Mappe un ResultSet vers une entité Charges
     */
    public static ma.emsi.entities.modules.cabinet.Charges mapCharges(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.cabinet.Charges charges = new ma.emsi.entities.modules.cabinet.Charges();
        
        charges.setId(rs.getLong("id"));
        charges.setTitre(rs.getString("titre"));
        charges.setDescription(rs.getString("description"));
        
        Double montant = rs.getDouble("montant");
        if (!rs.wasNull()) charges.setMontant(montant);
        
        Timestamp date = rs.getTimestamp("date");
        if (date != null) charges.setDate(date.toLocalDateTime());
        
        Date dc = rs.getDate("dateCreation");
        if (dc != null) charges.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) charges.setDateDerniereModification(dm.toLocalDateTime());
        charges.setCreePar(rs.getString("creePar"));
        charges.setModifiePar(rs.getString("modifiePar"));
        
        return charges;
    }
    
    /**
     * Mappe un ResultSet vers une entité Revenues
     */
    public static ma.emsi.entities.modules.cabinet.Revenues mapRevenues(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.cabinet.Revenues revenues = new ma.emsi.entities.modules.cabinet.Revenues();
        
        revenues.setId(rs.getLong("id"));
        revenues.setTitre(rs.getString("titre"));
        revenues.setDescription(rs.getString("description"));
        
        Double montant = rs.getDouble("montant");
        if (!rs.wasNull()) revenues.setMontant(montant);
        
        Timestamp date = rs.getTimestamp("date");
        if (date != null) revenues.setDate(date.toLocalDateTime());
        
        Date dc = rs.getDate("dateCreation");
        if (dc != null) revenues.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) revenues.setDateDerniereModification(dm.toLocalDateTime());
        revenues.setCreePar(rs.getString("creePar"));
        revenues.setModifiePar(rs.getString("modifiePar"));
        
        return revenues;
    }
    
    /**
     * Mappe un ResultSet vers une entité Statistiques
     */
    public static ma.emsi.entities.modules.cabinet.Statistiques mapStatistiques(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.cabinet.Statistiques statistiques = new ma.emsi.entities.modules.cabinet.Statistiques();
        
        statistiques.setId(rs.getLong("id"));
        statistiques.setNom(rs.getString("nom"));
        
        String categorieStr = rs.getString("categorie");
        if (categorieStr != null && !categorieStr.isBlank()) {
            statistiques.setCategorie(ma.emsi.entities.modules.enums.CategorieStatistique.valueOf(categorieStr));
        }
        
        Double chiffre = rs.getDouble("chiffre");
        if (!rs.wasNull()) statistiques.setChiffre(chiffre);
        
        Date dateCalcul = rs.getDate("dateCalcul");
        if (dateCalcul != null) statistiques.setDateCalcul(dateCalcul.toLocalDate());
        
        Date dc = rs.getDate("dateCreation");
        if (dc != null) statistiques.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) statistiques.setDateDerniereModification(dm.toLocalDateTime());
        statistiques.setCreePar(rs.getString("creePar"));
        statistiques.setModifiePar(rs.getString("modifiePar"));
        
        return statistiques;
    }
    
    // ========== AGENDA MODULE ==========
    
    /**
     * Mappe un ResultSet vers une entité AgendaMensuel
     */
    public static ma.emsi.entities.modules.agenda.AgendaMensuel mapAgendaMensuel(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.agenda.AgendaMensuel agenda = new ma.emsi.entities.modules.agenda.AgendaMensuel();
        
        agenda.setId(rs.getLong("id"));
        
        String moisStr = rs.getString("mois");
        if (moisStr != null && !moisStr.isBlank()) {
            agenda.setMois(ma.emsi.entities.modules.enums.Mois.valueOf(moisStr));
        }
        
        Integer annee = rs.getInt("annee");
        if (!rs.wasNull()) agenda.setAnnee(annee);
        
        Long medecinId = rs.getLong("medecin_id");
        if (!rs.wasNull()) agenda.setMedecinId(medecinId);
        
        return agenda;
    }
    
    /**
     * Mappe un ResultSet vers une entité RDV
     */
    public static ma.emsi.entities.modules.agenda.RDV mapRDV(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.agenda.RDV rdv = new ma.emsi.entities.modules.agenda.RDV();
        
        rdv.setId(rs.getLong("id"));
        
        Date date = rs.getDate("date");
        if (date != null) rdv.setDate(date.toLocalDate());
        
        Time heure = rs.getTime("heure");
        if (heure != null) rdv.setHeure(heure.toLocalTime());
        
        rdv.setMotif(rs.getString("motif"));
        
        String statutStr = rs.getString("statut");
        if (statutStr != null && !statutStr.isBlank()) {
            rdv.setStatut(ma.emsi.entities.modules.enums.StatutRDV.valueOf(statutStr));
        }
        
        rdv.setNoteMedecin(rs.getString("noteMedecin"));
        
        Long agendaMensuelId = rs.getLong("agenda_mensuel_id");
        if (!rs.wasNull()) rdv.setAgendaMensuelId(agendaMensuelId);
        
        Date dc = rs.getDate("dateCreation");
        if (dc != null) rdv.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) rdv.setDateDerniereModification(dm.toLocalDateTime());
        rdv.setCreePar(rs.getString("creePar"));
        rdv.setModifiePar(rs.getString("modifiePar"));
        
        return rdv;
    }
    
    /**
     * Mappe un ResultSet vers une entité RDV avec les données du patient (JOIN)
     */
    public static ma.emsi.entities.modules.agenda.RDV mapRDVWithPatient(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.agenda.RDV rdv = mapRDV(rs);
        
        // Charger les données du patient si disponibles
        try {
            Long patientId = rs.getLong("patient_id");
            if (!rs.wasNull() && patientId != null) {
                ma.emsi.entities.modules.patient.Patient patient = new ma.emsi.entities.modules.patient.Patient();
                patient.setId(patientId);
                
                // Récupérer nom et prénom depuis le JOIN
                String patientNom = rs.getString("patient_nom");
                String patientPrenom = rs.getString("patient_prenom");
                if (patientNom != null) patient.setNom(patientNom);
                if (patientPrenom != null) patient.setPrenom(patientPrenom);
                
                rdv.setPatient(patient);
            }
        } catch (SQLException e) {
            // Si les colonnes n'existent pas, ignorer (pour compatibilité avec les requêtes sans JOIN)
        }
        
        return rdv;
    }
    
    /**
     * Mappe un ResultSet vers une entité RDV avec les données du patient et du médecin (JOIN)
     */
    public static ma.emsi.entities.modules.agenda.RDV mapRDVWithPatientAndMedecin(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.agenda.RDV rdv = mapRDV(rs);
        
        // Charger les données du patient si disponibles
        try {
            Long patientId = rs.getLong("patient_id");
            if (!rs.wasNull() && patientId != null) {
                ma.emsi.entities.modules.patient.Patient patient = new ma.emsi.entities.modules.patient.Patient();
                patient.setId(patientId);
                
                // Récupérer nom et prénom depuis le JOIN
                String patientNom = rs.getString("patient_nom");
                String patientPrenom = rs.getString("patient_prenom");
                if (patientNom != null) patient.setNom(patientNom);
                if (patientPrenom != null) patient.setPrenom(patientPrenom);
                
                rdv.setPatient(patient);
            }
        } catch (SQLException e) {
            // Si les colonnes n'existent pas, ignorer (pour compatibilité avec les requêtes sans JOIN)
        }
        
        // Charger les données du médecin si disponibles
        try {
            Long medecinId = rs.getLong("medecin_id");
            if (!rs.wasNull() && medecinId != null) {
                ma.emsi.entities.modules.users.Medecin medecin = new ma.emsi.entities.modules.users.Medecin();
                medecin.setId(medecinId);
                
                String medecinNom = rs.getString("medecin_nom");
                String medecinPrenom = rs.getString("medecin_prenom");
                if (medecinNom != null) medecin.setNom(medecinNom);
                if (medecinPrenom != null) medecin.setPrenom(medecinPrenom);
                
                rdv.setMedecin(medecin);
            }
        } catch (SQLException e) {
            // Si les colonnes n'existent pas, ignorer (pour compatibilité avec les requêtes sans JOIN)
        }
        
        return rdv;
    }

    /**
     * Mappe un ResultSet vers une entité Notification
     */
    public static ma.emsi.entities.modules.users.Notification mapNotification(ResultSet rs) throws SQLException {
        ma.emsi.entities.modules.users.Notification notification = new ma.emsi.entities.modules.users.Notification();
        
        notification.setId(rs.getLong("id"));
        
        // Utilisateur (on crée juste une référence avec l'ID)
        Long utilisateurId = rs.getLong("utilisateur_id");
        if (!rs.wasNull()) {
            Utilisateur utilisateur = new Utilisateur();
            utilisateur.setId(utilisateurId);
            notification.setUtilisateur(utilisateur);
        }
        
        notification.setType(rs.getString("type"));
        notification.setTitre(rs.getString("titre"));
        notification.setMessage(rs.getString("message"));
        notification.setLu(rs.getBoolean("lu"));
        
        Date dc = rs.getDate("dateCreation");
        if (dc != null) notification.setDateCreation(dc.toLocalDate());
        Timestamp dm = rs.getTimestamp("dateDerniereModification");
        if (dm != null) notification.setDateDerniereModification(dm.toLocalDateTime());
        notification.setCreePar(rs.getString("creePar"));
        notification.setModifiePar(rs.getString("modifiePar"));
        
        return notification;
    }

    // ... autres map si besoin

}
