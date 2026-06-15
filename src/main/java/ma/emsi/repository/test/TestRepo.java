package ma.emsi.repository.test;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.config.SessionFactory;
import ma.emsi.repository.api.*;
import ma.emsi.repository.impl.*;
import ma.emsi.entities.modules.patient.Patient;
import ma.emsi.entities.modules.patient.Antecedent;
import ma.emsi.entities.modules.cabinet.CabinetMedical;
import ma.emsi.entities.modules.cabinet.Charges;
import ma.emsi.entities.modules.agenda.AgendaMensuel;
import ma.emsi.entities.modules.dossierMedical.*;
import ma.emsi.entities.modules.enums.*;

/**
 * Classe de test pour tous les repositories du projet.
 * Teste les fonctionnalités CRUD de base pour chaque module.
 */
public class TestRepo {
    
    // Méthodes d'assertion simples
    private static void assertNotNull(String message, Object object) {
        if (object == null) {
            throw new AssertionError(message + " - Objet est null");
        }
    }
    
    private static void assertNull(String message, Object object) {
        if (object != null) {
            throw new AssertionError(message + " - Objet n'est pas null: " + object);
        }
    }
    
    private static void assertEquals(String message, Object expected, Object actual) {
        if (expected == null && actual == null) return;
        if (expected == null || !expected.equals(actual)) {
            throw new AssertionError(message + " - Attendu: " + expected + ", Reçu: " + actual);
        }
    }
    
    private static void assertTrue(String message, boolean condition) {
        if (!condition) {
            throw new AssertionError(message + " - Condition est false");
        }
    }

    private Connection connection;
    
    // Repositories
    private PatientRepo patientRepo;
    private AntecedentRepo antecedentRepo;
    private CabinetMedicalRepo cabinetRepo;
    private ChargesRepo chargesRepo;
    private RevenuesRepo revenuesRepo;
    private StatistiquesRepo statistiquesRepo;
    private AgendaMensuelRepo agendaRepo;
    private RDVRepo rdvRepo;
    private ActeRepo acteRepo;
    private MedicamentRepo medicamentRepo;
    private DossierMedicalRepo dossierRepo;
    private ConsultationRepo consultationRepo;
    private InterventionMedecinRepo interventionRepo;
    private OrdonnanceRepo ordonnanceRepo;
    private PrescriptionRepo prescriptionRepo;
    private FactureRepo factureRepo;
    private SituationFinanciereRepo situationRepo;
    private CertificatRepo certificatRepo;

    protected void setUp() throws Exception {
        ConsoleLogger.info("=== Initialisation des tests ===");
        
        // Obtenir la connexion à la base de données
        connection = SessionFactory.getInstance().getConnection();
        
        // Initialiser tous les repositories
        patientRepo = new PatientRepoImpl();
        ((PatientRepoImpl) patientRepo).setConnection(connection);
        
        antecedentRepo = new AntecedentRepoImpl();
        ((AntecedentRepoImpl) antecedentRepo).setConnection(connection);
        
        cabinetRepo = new CabinetMedicalRepoImpl();
        ((CabinetMedicalRepoImpl) cabinetRepo).setConnection(connection);
        
        chargesRepo = new ChargesRepoImpl();
        ((ChargesRepoImpl) chargesRepo).setConnection(connection);
        
        revenuesRepo = new RevenuesRepoImpl();
        ((RevenuesRepoImpl) revenuesRepo).setConnection(connection);
        
        statistiquesRepo = new StatistiquesRepoImpl();
        ((StatistiquesRepoImpl) statistiquesRepo).setConnection(connection);
        
        agendaRepo = new AgendaMensuelRepoImpl();
        ((AgendaMensuelRepoImpl) agendaRepo).setConnection(connection);
        
        rdvRepo = new RDVRepoImpl();
        ((RDVRepoImpl) rdvRepo).setConnection(connection);
        
        acteRepo = new ActeRepoImpl();
        ((ActeRepoImpl) acteRepo).setConnection(connection);
        
        medicamentRepo = new MedicamentRepoImpl();
        ((MedicamentRepoImpl) medicamentRepo).setConnection(connection);
        
        dossierRepo = new DossierMedicalRepoImpl();
        ((DossierMedicalRepoImpl) dossierRepo).setConnection(connection);
        
        consultationRepo = new ConsultationRepoImpl();
        ((ConsultationRepoImpl) consultationRepo).setConnection(connection);
        
        interventionRepo = new InterventionMedecinRepoImpl();
        ((InterventionMedecinRepoImpl) interventionRepo).setConnection(connection);
        
        ordonnanceRepo = new OrdonnanceRepoImpl();
        ((OrdonnanceRepoImpl) ordonnanceRepo).setConnection(connection);
        
        prescriptionRepo = new PrescriptionRepoImpl();
        ((PrescriptionRepoImpl) prescriptionRepo).setConnection(connection);
        
        factureRepo = new FactureRepoImpl();
        ((FactureRepoImpl) factureRepo).setConnection(connection);
        
        situationRepo = new SituationFinanciereRepoImpl();
        ((SituationFinanciereRepoImpl) situationRepo).setConnection(connection);
        
        certificatRepo = new CertificatRepoImpl();
        ((CertificatRepoImpl) certificatRepo).setConnection(connection);
    }

    protected void tearDown() throws Exception {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
        ConsoleLogger.info("=== Fin des tests ===");
    }

    // ========== TESTS MODULE PATIENT ==========
    
    public void testPatientRepo() {
        ConsoleLogger.info("--- Test PatientRepo ---");
        
        // Test CREATE
        Patient patient = new Patient();
        patient.setNom("Test");
        patient.setPrenom("Patient");
        patient.setEmail("test.patient@test.com");
        patient.setTelephone("0612345678");
        patient.setSexe(Sexe.Homme);
        patient.setAssurance(Assurance.CNSS);
        patient.setDateNaissance(LocalDate.of(1990, 1, 1));
        patient.setCreePar("TEST");
        
        patientRepo.create(patient);
        assertNotNull("Patient créé doit avoir un ID", patient.getId());
        ConsoleLogger.info("✓ Patient créé avec ID: " + patient.getId());
        
        // Test FIND BY ID
        Patient found = patientRepo.findById(patient.getId());
        assertNotNull("Patient doit être trouvé", found);
        assertEquals("Nom doit correspondre", "Test", found.getNom());
        ConsoleLogger.info("✓ Patient trouvé par ID");
        
        // Test SEARCH
        List<Patient> results = patientRepo.searchByNom("Test");
        assertTrue("Doit trouver au moins un patient", results.size() > 0);
        ConsoleLogger.info("✓ Recherche de patient fonctionne");
        
        // Test UPDATE
        patient.setNom("Test Modifié");
        patient.setModifiePar("TEST");
        patientRepo.update(patient);
        Patient updated = patientRepo.findById(patient.getId());
        assertEquals("Nom doit être modifié", "Test Modifié", updated.getNom());
        ConsoleLogger.info("✓ Patient mis à jour");
        
        // Test DELETE
        patientRepo.deleteById(patient.getId());
        Patient deleted = patientRepo.findById(patient.getId());
        assertNull("Patient doit être supprimé", deleted);
        ConsoleLogger.info("✓ Patient supprimé");
    }

    public void testAntecedentRepo() {
        ConsoleLogger.info("--- Test AntecedentRepo ---");
        
        Antecedent antecedent = new Antecedent();
        antecedent.setNom("Diabète");
        antecedent.setCategorie(CategorieAntecedent.MALADIE_CHRONIQUE);
        antecedent.setNiveauRisque(NiveauRisque.MODERE);
        antecedent.setCreePar("TEST");
        
        antecedentRepo.create(antecedent);
        assertNotNull("Antécédent créé doit avoir un ID", antecedent.getId());
        ConsoleLogger.info("✓ Antécédent créé avec ID: " + antecedent.getId());
        
        Antecedent found = antecedentRepo.findById(antecedent.getId());
        assertNotNull("Antécédent doit être trouvé", found);
        assertEquals("Nom doit correspondre", "Diabète", found.getNom());
        ConsoleLogger.info("✓ Antécédent trouvé par ID");
        
        antecedentRepo.deleteById(antecedent.getId());
        ConsoleLogger.info("✓ Antécédent supprimé");
    }

    // ========== TESTS MODULE CABINET ==========
    
    public void testCabinetRepo() {
        ConsoleLogger.info("--- Test CabinetMedicalRepo ---");
        
        CabinetMedical cabinet = new CabinetMedical();
        cabinet.setNom("Cabinet Test");
        cabinet.setEmail("cabinet@test.com");
        cabinet.setAdresse("123 Rue Test");
        cabinet.setTel1("0522345678");
        cabinet.setCreePar("TEST");
        
        cabinetRepo.create(cabinet);
        assertNotNull("Cabinet créé doit avoir un ID", cabinet.getId());
        ConsoleLogger.info("✓ Cabinet créé avec ID: " + cabinet.getId());
        
        CabinetMedical found = cabinetRepo.findById(cabinet.getId());
        assertNotNull("Cabinet doit être trouvé", found);
        assertEquals("Nom doit correspondre", "Cabinet Test", found.getNom());
        ConsoleLogger.info("✓ Cabinet trouvé par ID");
        
        cabinetRepo.deleteById(cabinet.getId());
        ConsoleLogger.info("✓ Cabinet supprimé");
    }

    public void testChargesRepo() {
        ConsoleLogger.info("--- Test ChargesRepo ---");
        
        // Créer un cabinet d'abord
        CabinetMedical cabinet = new CabinetMedical();
        cabinet.setNom("Cabinet Test Charges");
        cabinet.setCreePar("TEST");
        cabinetRepo.create(cabinet);
        
        Charges charge = new Charges();
        charge.setCabinet(cabinet);
        charge.setTitre("Loyer");
        charge.setMontant(5000.0);
        charge.setDate(LocalDateTime.now());
        charge.setCreePar("TEST");
        
        chargesRepo.create(charge);
        assertNotNull("Charge créée doit avoir un ID", charge.getId());
        ConsoleLogger.info("✓ Charge créée avec ID: " + charge.getId());
        
        List<Charges> charges = chargesRepo.findByCabinetId(cabinet.getId());
        assertTrue("Doit trouver au moins une charge", charges.size() > 0);
        ConsoleLogger.info("✓ Charges trouvées pour le cabinet");
        
        chargesRepo.deleteById(charge.getId());
        cabinetRepo.deleteById(cabinet.getId());
        ConsoleLogger.info("✓ Charge et cabinet supprimés");
    }

    // ========== TESTS MODULE AGENDA ==========
    
    public void testAgendaRepo() {
        ConsoleLogger.info("--- Test AgendaMensuelRepo ---");
        
        // Vérifier si un médecin existe dans la base
        Long medecinId = null;
        try (var stmt = connection.prepareStatement("SELECT id FROM Medecins LIMIT 1");
             var rs = stmt.executeQuery()) {
            if (rs.next()) {
                medecinId = rs.getLong("id");
            }
        } catch (Exception e) {
            ConsoleLogger.error("Erreur lors de la vérification des médecins", e);
        }
        
        if (medecinId == null) {
            ConsoleLogger.info("⚠ Test AgendaMensuelRepo ignoré : Aucun médecin trouvé dans la base de données. Veuillez exécuter seed.sql pour créer des données de test.");
            return;
        }
        
        AgendaMensuel agenda = new AgendaMensuel();
        agenda.setMedecinId(medecinId);
        agenda.setMois(Mois.JANVIER);
        agenda.setAnnee(2024);
        
        agendaRepo.create(agenda);
        assertNotNull("Agenda créé doit avoir un ID", agenda.getId());
        ConsoleLogger.info("✓ Agenda créé avec ID: " + agenda.getId());
        
        AgendaMensuel found = agendaRepo.findByMedecinIdAndMoisAndAnnee(medecinId, Mois.JANVIER, 2024);
        assertNotNull("Agenda doit être trouvé", found);
        ConsoleLogger.info("✓ Agenda trouvé par médecin/mois/année");
        
        agendaRepo.deleteById(agenda.getId());
        ConsoleLogger.info("✓ Agenda supprimé");
    }

    // ========== TESTS MODULE DOSSIER MEDICAL ==========
    
    public void testActeRepo() {
        ConsoleLogger.info("--- Test ActeRepo ---");
        
        Acte acte = new Acte();
        acte.setLibelle("Détartrage");
        acte.setPrixBase(200.0);
        acte.setCreePar("TEST");
        
        acteRepo.create(acte);
        assertNotNull("Acte créé doit avoir un ID", acte.getId());
        ConsoleLogger.info("✓ Acte créé avec ID: " + acte.getId());
        
        Acte found = acteRepo.findById(acte.getId());
        assertNotNull("Acte doit être trouvé", found);
        assertEquals("Libellé doit correspondre", "Détartrage", found.getLibelle());
        ConsoleLogger.info("✓ Acte trouvé par ID");
        
        acteRepo.deleteById(acte.getId());
        ConsoleLogger.info("✓ Acte supprimé");
    }

    public void testMedicamentRepo() {
        ConsoleLogger.info("--- Test MedicamentRepo ---");
        
        Medicament medicament = new Medicament();
        medicament.setNom("Paracétamol");
        medicament.setForme(FormeMedicament.COMPRIME);
        medicament.setPrixUnitaire(10.0);
        medicament.setCreePar("TEST");
        
        medicamentRepo.create(medicament);
        assertNotNull("Médicament créé doit avoir un ID", medicament.getId());
        ConsoleLogger.info("✓ Médicament créé avec ID: " + medicament.getId());
        
        Medicament found = medicamentRepo.findById(medicament.getId());
        assertNotNull("Médicament doit être trouvé", found);
        assertEquals("Nom doit correspondre", "Paracétamol", found.getNom());
        ConsoleLogger.info("✓ Médicament trouvé par ID");
        
        medicamentRepo.deleteById(medicament.getId());
        ConsoleLogger.info("✓ Médicament supprimé");
    }

    // ========== MÉTHODE PRINCIPALE POUR EXÉCUTER TOUS LES TESTS ==========
    
    public static void main(String[] args) {
        ConsoleLogger.info("========================================");
        ConsoleLogger.info("  DÉMARRAGE DES TESTS REPOSITORIES");
        ConsoleLogger.info("========================================");
        
        TestRepo testSuite = new TestRepo();
        
        try {
            testSuite.setUp();
            
            // Exécuter tous les tests
            testSuite.testPatientRepo();
            testSuite.testAntecedentRepo();
            testSuite.testCabinetRepo();
            testSuite.testChargesRepo();
            testSuite.testAgendaRepo();
            testSuite.testActeRepo();
            testSuite.testMedicamentRepo();
            
            ConsoleLogger.info("========================================");
            ConsoleLogger.info("  TOUS LES TESTS RÉUSSIS ✓");
            ConsoleLogger.info("========================================");
            
        } catch (Exception e) {
            ConsoleLogger.error("Erreur lors des tests", e);
            e.printStackTrace();
        } finally {
            try {
                testSuite.tearDown();
            } catch (Exception e) {
                ConsoleLogger.error("Erreur lors du nettoyage", e);
            }
        }
    }
}

