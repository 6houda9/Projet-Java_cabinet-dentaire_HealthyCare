package ma.emsi.config;

import java.util.*;
import java.util.Properties;
import ma.emsi.common.utils.consoleLog.*;
import ma.emsi.common.utils.FactoryUtils;
import ma.emsi.common.utils.RepoFactory;
import ma.emsi.mvc.controllers.dashboardModule.api.DashboardController;
import ma.emsi.mvc.controllers.authentificationModule.api.LoginController;
import ma.emsi.mvc.controllers.otherModules.api.*;
import ma.emsi.mvc.controllers.otherModules.api.RendezVousController;
import ma.emsi.mvc.controllers.otherModules.api.FacturesController;
import ma.emsi.mvc.controllers.profileModule.api.ProfileController;
import ma.emsi.repository.api.*;
import ma.emsi.service.authentificationService.api.AuthService;
import ma.emsi.service.authentificationService.api.AuthorizationService;
import ma.emsi.service.authentificationService.api.LoginFormValidator;
import ma.emsi.service.authentificationService.api.PasswordEncoder;
import ma.emsi.service.profileService.api.*;

public final class ApplicationContext
{
    private static Map<Class<?>, Object> context = new LinkedHashMap<Class<?>, Object>();
    private static volatile ApplicationContext INSTANCE;
    private ClassLoader cl = Thread .currentThread() .getContextClassLoader();

    private Properties props;

    private ApplicationContext()
    {
        var propertiesFile = cl.getResourceAsStream("config/application.properties");

        if(propertiesFile != null) {
            try
            {
                Properties properties = new Properties();
                properties.load(propertiesFile);

                // on garde les properties accessibles partout
                this.props = properties;
                context.put(Properties.class, this.props); // optionnel mais utile

                // module user Repo
                var userRepoFactory         =   buildRepoFactory(properties, "userRepo",    UserRepo.class);
                // RepoFactories nécessaires pour charger "profil et jutilisateurs" selon rôle réel (Admin/Medecin/Secretaire)
                var staffRepoFactory      = buildRepoFactory(properties, "staffRepo",      StaffRepo.class);
                var adminRepoFactory      = buildRepoFactory(properties, "adminRepo",      AdminRepo.class);
                var medecinRepoFactory    = buildRepoFactory(properties, "medecinRepo",    MedecinRepo.class);
                var secretaireRepoFactory = buildRepoFactory(properties, "secretaireRepo", SecretaireRepo.class);

                context.put(UserRepo.class ,        userRepoFactory);
                context.put(StaffRepo.class,        staffRepoFactory);
                context.put(AdminRepo.class,        adminRepoFactory);
                context.put(MedecinRepo.class,      medecinRepoFactory);
                context.put(SecretaireRepo.class,   secretaireRepoFactory);


                var roleRepoFactory         =   buildRepoFactory(properties, "roleRepo",    RoleRepo.class);
                context.put(RoleRepo.class , roleRepoFactory);

                // ———————————————————— DOSSIER MEDICAL MODULE Repositories
                var acteRepoFactory              = buildRepoFactory(properties, "acteRepo", ma.emsi.repository.api.ActeRepo.class);
                var medicamentRepoFactory        = buildRepoFactory(properties, "medicamentRepo", ma.emsi.repository.api.MedicamentRepo.class);
                var dossierMedicalRepoFactory    = buildRepoFactory(properties, "dossierMedicalRepo", ma.emsi.repository.api.DossierMedicalRepo.class);
                var consultationRepoFactory      = buildRepoFactory(properties, "consultationRepo", ma.emsi.repository.api.ConsultationRepo.class);
                var interventionMedecinRepoFactory = buildRepoFactory(properties, "interventionMedecinRepo", ma.emsi.repository.api.InterventionMedecinRepo.class);
                var ordonnanceRepoFactory        = buildRepoFactory(properties, "ordonnanceRepo", ma.emsi.repository.api.OrdonnanceRepo.class);
                var prescriptionRepoFactory      = buildRepoFactory(properties, "prescriptionRepo", ma.emsi.repository.api.PrescriptionRepo.class);
                var factureRepoFactory           = buildRepoFactory(properties, "factureRepo", ma.emsi.repository.api.FactureRepo.class);
                var situationFinanciereRepoFactory = buildRepoFactory(properties, "situationFinanciereRepo", ma.emsi.repository.api.SituationFinanciereRepo.class);
                var certificatRepoFactory        = buildRepoFactory(properties, "certificatRepo", ma.emsi.repository.api.CertificatRepo.class);

                context.put(ma.emsi.repository.api.ActeRepo.class, acteRepoFactory);
                context.put(ma.emsi.repository.api.MedicamentRepo.class, medicamentRepoFactory);
                context.put(ma.emsi.repository.api.DossierMedicalRepo.class, dossierMedicalRepoFactory);
                context.put(ma.emsi.repository.api.ConsultationRepo.class, consultationRepoFactory);
                context.put(ma.emsi.repository.api.InterventionMedecinRepo.class, interventionMedecinRepoFactory);
                context.put(ma.emsi.repository.api.OrdonnanceRepo.class, ordonnanceRepoFactory);
                context.put(ma.emsi.repository.api.PrescriptionRepo.class, prescriptionRepoFactory);
                context.put(ma.emsi.repository.api.FactureRepo.class, factureRepoFactory);
                context.put(ma.emsi.repository.api.SituationFinanciereRepo.class, situationFinanciereRepoFactory);
                context.put(ma.emsi.repository.api.CertificatRepo.class, certificatRepoFactory);

                // ———————————————————— PATIENT MODULE Repositories
                var patientRepoFactory              = buildRepoFactory(properties, "patientRepo", ma.emsi.repository.api.PatientRepo.class);
                var antecedentRepoFactory            = buildRepoFactory(properties, "antecedentRepo", ma.emsi.repository.api.AntecedentRepo.class);

                context.put(ma.emsi.repository.api.PatientRepo.class, patientRepoFactory);
                context.put(ma.emsi.repository.api.AntecedentRepo.class, antecedentRepoFactory);

                // ———————————————————— PATIENT MODULE Service
                var patientService = FactoryUtils.buildImplInstance(properties, "patientService", 
                    ma.emsi.service.patientService.api.PatientService.class,
                    patientRepoFactory, antecedentRepoFactory);
                context.put(ma.emsi.service.patientService.api.PatientService.class, patientService);

                // ———————————————————— CABINET MODULE Repositories
                var cabinetMedicalRepoFactory = buildRepoFactory(properties, "cabinetMedicalRepo", ma.emsi.repository.api.CabinetMedicalRepo.class);
                var chargesRepoFactory = buildRepoFactory(properties, "chargesRepo", ma.emsi.repository.api.ChargesRepo.class);
                var revenuesRepoFactory = buildRepoFactory(properties, "revenuesRepo", ma.emsi.repository.api.RevenuesRepo.class);
                var statistiquesRepoFactory = buildRepoFactory(properties, "statistiquesRepo", ma.emsi.repository.api.StatistiquesRepo.class);

                context.put(ma.emsi.repository.api.CabinetMedicalRepo.class, cabinetMedicalRepoFactory);
                context.put(ma.emsi.repository.api.ChargesRepo.class, chargesRepoFactory);
                context.put(ma.emsi.repository.api.RevenuesRepo.class, revenuesRepoFactory);
                context.put(ma.emsi.repository.api.StatistiquesRepo.class, statistiquesRepoFactory);

                // ———————————————————— CABINET MODULE Service
                var cabinetService = FactoryUtils.buildImplInstance(properties, "cabinetService",
                    ma.emsi.service.cabinetService.api.CabinetService.class,
                    cabinetMedicalRepoFactory, chargesRepoFactory, revenuesRepoFactory, statistiquesRepoFactory);
                context.put(ma.emsi.service.cabinetService.api.CabinetService.class, cabinetService);

                // ———————————————————— AGENDA MODULE Repositories
                var agendaMensuelRepoFactory = buildRepoFactory(properties, "agendaMensuelRepo", ma.emsi.repository.api.AgendaMensuelRepo.class);
                var rdvRepoFactory = buildRepoFactory(properties, "rdvRepo", ma.emsi.repository.api.RDVRepo.class);

                context.put(ma.emsi.repository.api.AgendaMensuelRepo.class, agendaMensuelRepoFactory);
                context.put(ma.emsi.repository.api.RDVRepo.class, rdvRepoFactory);

                // ———————————————————— AGENDA MODULE Service
                var agendaService = FactoryUtils.buildImplInstance(properties, "agendaService",
                    ma.emsi.service.agendaService.api.AgendaService.class,
                    agendaMensuelRepoFactory, rdvRepoFactory);
                context.put(ma.emsi.service.agendaService.api.AgendaService.class, agendaService);

                // ———————————————————— DOSSIER MEDICAL MODULE Services
                var dossierMedicalService = FactoryUtils.buildImplInstance(properties, "dossierMedicalService", 
                        ma.emsi.service.dossierMedicalService.api.DossierMedicalService.class,
                        dossierMedicalRepoFactory, situationFinanciereRepoFactory);
                context.put(ma.emsi.service.dossierMedicalService.api.DossierMedicalService.class, dossierMedicalService);

                var consultationFormValidator = FactoryUtils.buildImplInstance(properties, "consultationFormValidator",
                        ma.emsi.service.dossierMedicalService.api.ConsultationFormValidator.class);
                
                var consultationService = FactoryUtils.buildImplInstance(properties, "consultationService",
                        ma.emsi.service.dossierMedicalService.api.ConsultationService.class,
                        consultationRepoFactory, dossierMedicalRepoFactory, interventionMedecinRepoFactory, consultationFormValidator);
                context.put(ma.emsi.service.dossierMedicalService.api.ConsultationService.class, consultationService);

                var situationFinanciereService = FactoryUtils.buildImplInstance(properties, "situationFinanciereService",
                        ma.emsi.service.dossierMedicalService.api.SituationFinanciereService.class,
                        situationFinanciereRepoFactory, interventionMedecinRepoFactory);
                context.put(ma.emsi.service.dossierMedicalService.api.SituationFinanciereService.class, situationFinanciereService);

                // ———————————————————— CAISSE MODULE Service
                var consultationRepoFactoryForCaisse = buildRepoFactory(properties, "consultationRepo", ma.emsi.repository.api.ConsultationRepo.class);
                var staffRepoFactoryForCaisse = buildRepoFactory(properties, "staffRepo", ma.emsi.repository.api.StaffRepo.class);
                var cabinetRepoFactoryForCaisse = buildRepoFactory(properties, "cabinetMedicalRepo", ma.emsi.repository.api.CabinetMedicalRepo.class);
                var revenuesRepoFactoryForCaisse = buildRepoFactory(properties, "revenuesRepo", ma.emsi.repository.api.RevenuesRepo.class);
                var caisseService = FactoryUtils.buildImplInstance(properties, "caisseService",
                    ma.emsi.service.caisseService.api.CaisseService.class,
                    factureRepoFactory, situationFinanciereRepoFactory, 
                    consultationRepoFactoryForCaisse, staffRepoFactoryForCaisse, 
                    cabinetRepoFactoryForCaisse, revenuesRepoFactoryForCaisse,
                    situationFinanciereService);
                context.put(ma.emsi.service.caisseService.api.CaisseService.class, caisseService);

                // ———————————————————— NOTIFICATION MODULE Repositories
                var notificationRepoFactory = buildRepoFactory(properties, "notificationRepo", ma.emsi.repository.api.NotificationRepo.class);
                context.put(ma.emsi.repository.api.NotificationRepo.class, notificationRepoFactory);

                // ———————————————————— NOTIFICATION MODULE Service
                var notificationService = FactoryUtils.buildImplInstance(properties, "notificationService",
                    ma.emsi.service.notificationService.api.NotificationService.class,
                    notificationRepoFactory);
                context.put(ma.emsi.service.notificationService.api.NotificationService.class, notificationService);

                var loginValidator                = FactoryUtils.buildImplInstance(properties,"loginFormValidator", LoginFormValidator.class);
                var passwordEncoder               = FactoryUtils.buildImplInstance(properties, "passwordEncoder",    PasswordEncoder.class);
                context.put(PasswordEncoder.class, passwordEncoder); // Enregistrer PasswordEncoder dans le context
                var userAuthService               = FactoryUtils.buildImplInstance(properties, "userAuthService",    AuthService.class,
                                                                                    userRepoFactory, roleRepoFactory, loginValidator, passwordEncoder );


                var userAuthorization               = FactoryUtils.buildImplInstance(properties, "userAuthorizationService", AuthorizationService.class);


                context.put(AuthService.class, userAuthService);
                context.put(AuthorizationService.class, userAuthorization);

                var loginController               = FactoryUtils.buildImplInstance(properties, "userAuthController",    LoginController.class,
                                                            userAuthService);


                context.put(LoginController.class, loginController);


                var patientsController = FactoryUtils.buildImplInstance(properties, "patientsController", PatientsController.class,
                    patientService);
                var agendaController   = FactoryUtils.buildImplInstance(properties, "agendaController",   AgendaController.class,
                    agendaService);
                var rendezVousController = FactoryUtils.buildImplInstance(properties, "rendezVousController", RendezVousController.class,
                    agendaService);
                
                // Récupérer factureService depuis le context (défini plus bas, ligne ~248)
                // On doit le définir avant les contrôleurs, donc on le récupère depuis le context
                var factureServiceForController = context.get(ma.emsi.service.dossierMedicalService.api.FactureService.class);
                if (factureServiceForController == null) {
                    // Si pas encore défini, le créer maintenant
                    factureServiceForController = FactoryUtils.buildImplInstance(properties, "factureService",
                        ma.emsi.service.dossierMedicalService.api.FactureService.class,
                        factureRepoFactory, consultationRepoFactory, interventionMedecinRepoFactory, situationFinanciereRepoFactory);
                    context.put(ma.emsi.service.dossierMedicalService.api.FactureService.class, factureServiceForController);
                }
                var facturesController = FactoryUtils.buildImplInstance(properties, "facturesController", FacturesController.class,
                    factureServiceForController);
                var caisseController   = FactoryUtils.buildImplInstance(properties, "caisseController",   CaisseController.class,
                    caisseService);
                var usersController    = FactoryUtils.buildImplInstance(properties, "usersController",    UsersController.class);
                var cabinetsController = FactoryUtils.buildImplInstance(properties, "cabinetsController", CabinetsController.class);
                var rolesController    = FactoryUtils.buildImplInstance(properties, "rolesController",    RolesController.class);
                var dossiersController = FactoryUtils.buildImplInstance(properties, "dossiersController", DossiersController.class);
                var parametrageController = FactoryUtils.buildImplInstance(properties, "parametrageController", ParametrageController.class);

                context.put(PatientsController.class, patientsController);
                context.put(AgendaController.class, agendaController);
                context.put(RendezVousController.class, rendezVousController);
                context.put(FacturesController.class, facturesController);
                context.put(CaisseController.class, caisseController);
                context.put(UsersController.class, usersController);
                context.put(CabinetsController.class, cabinetsController);
                context.put(RolesController.class, rolesController);
                context.put(DossiersController.class, dossiersController);
                context.put(ParametrageController.class, parametrageController);


                // ———————————————————— DASHBOARD Module

                var dashboardController               = FactoryUtils.buildImplInstance
                        (properties, "dashboardController",    DashboardController.class,
                                        userAuthorization, loginController);

                context.put(DashboardController.class, dashboardController);


                // —————————— PROFILE MODULE :  Validator + Service + Controller
                // Validator Profile (pour update : email/tel/cin etc.)
                var profileValidator = FactoryUtils.buildImplInstance( properties, "profileValidator", ProfileValidator.class);

                context.put(ProfileValidator.class, profileValidator);

                var changePasswordValidator = FactoryUtils.buildImplInstance(properties, "changePasswordValidator", ChangePasswordValidator.class);
                context.put(ChangePasswordValidator.class, changePasswordValidator);

                // Service Profile (charge + update multi-tables via Transaction, etc.)
                var profileService = FactoryUtils.buildImplInstance(properties, "profileService", ProfileService.class,
                                        userRepoFactory, staffRepoFactory, medecinRepoFactory,
                                        secretaireRepoFactory, adminRepoFactory, roleRepoFactory, profileValidator,
                                        changePasswordValidator, passwordEncoder);
                context.put(ProfileService.class, profileService);


                    // Controller Profile (getView(principal) => service.loadByUserId(principal.id()))
                var profileController = FactoryUtils.buildImplInstance( properties,  "profileController", ProfileController.class,
                        profileService );
                context.put(ProfileController.class, profileController);

                var ordonnanceService = FactoryUtils.buildImplInstance(properties, "ordonnanceService",
                        ma.emsi.service.dossierMedicalService.api.OrdonnanceService.class,
                        ordonnanceRepoFactory, prescriptionRepoFactory);
                context.put(ma.emsi.service.dossierMedicalService.api.OrdonnanceService.class, ordonnanceService);

                // factureService est déjà créé plus haut (ligne ~189) si nécessaire pour FacturesController
                // Si pas encore créé, le créer maintenant
                var factureServiceCheck = context.get(ma.emsi.service.dossierMedicalService.api.FactureService.class);
                if (factureServiceCheck == null) {
                    var factureService = FactoryUtils.buildImplInstance(properties, "factureService",
                            ma.emsi.service.dossierMedicalService.api.FactureService.class,
                            factureRepoFactory, consultationRepoFactory, interventionMedecinRepoFactory, situationFinanciereRepoFactory);
                    context.put(ma.emsi.service.dossierMedicalService.api.FactureService.class, factureService);
                }

                context.put(ma.emsi.service.dossierMedicalService.api.ConsultationFormValidator.class, consultationFormValidator);

                ConsoleLogger.info("ApplicationContext initialisé avec succès.");

            }
            catch (Exception e) {
                ConsoleLogger.error("Erreur init ApplicationContext: " + e.getMessage());
                throw new RuntimeException(e);
            }
        }
    }

    public static ApplicationContext getInstance() {
        if (INSTANCE == null) {
            synchronized (ApplicationContext.class) {
                if (INSTANCE == null) {
                    INSTANCE = new ApplicationContext();
                }
            }
        }
        return INSTANCE;
    }




    public static <T> T getBean(Class<T> beanClass) {
        ConsoleLogger.info("Call for " +  splitCamelCase(beanClass.getSimpleName()));
        return beanClass.cast(context.get(beanClass));
    }

    /**
     * Obtient un RepoFactory pour un repository donné
     */
    @SuppressWarnings("unchecked")
    public static <T> ma.emsi.common.utils.RepoFactory<T> getRepoFactory(Class<T> repoClass) {
        Object factory = context.get(repoClass);
        if (factory == null) {
            throw new IllegalArgumentException("RepoFactory non trouvé pour: " + repoClass.getName());
        }
        return (ma.emsi.common.utils.RepoFactory<T>) factory;
    }


    // ——————————— Helper Methods
    public String getProperty(String key, String defaultValue)
    {
        if (props == null) return defaultValue;
        String v = props.getProperty(key);
        return (v == null || v.isBlank()) ? defaultValue : v.trim();
    }


    private <T> RepoFactory<T> buildRepoFactory(Properties props,
                                                String key,
                                                Class<T> apiType) {

        String implClassName = props.getProperty(key);
        if (implClassName == null || implClassName.isBlank()) {
            throw new IllegalArgumentException("Property manquante: " + key);
        }

        return (java.sql.Connection c) -> {
            try {
                Class<?> implClass = Class.forName(implClassName);
                Object obj = implClass.getDeclaredConstructor(java.sql.Connection.class)
                        .newInstance(c);
                return apiType.cast(obj);
            } catch (Exception e) {
                throw new RuntimeException("Impossible de créer " + implClassName +
                                           " avec constructeur(Connection)", e);
            }
        };
    }




    // ————— utilisé pour le ConsolLog pour affichage des noms des contrôleurs normalisés
    public static String splitCamelCase(String input) {
        if (input == null || input.isBlank()) {
            return input;
        }

        return input
                // Cas : lettre minuscule suivie d’une majuscule → aB → a B
                .replaceAll("([a-z])([A-Z])", "$1 $2")
                // Cas : suite de majuscules suivie d’une minuscule → XMLParser → XML Parser
                .replaceAll("([A-Z]+)([A-Z][a-z])", "$1 $2");
    }

}
