package ma.emsi.mvc.ui.palette.sidebarBuilder;

import ma.emsi.entities.modules.enums.RoleType;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.ui.pages.pagesNames.ApplicationPages;

import java.util.ArrayList;
import java.util.List;

import static ma.emsi.entities.modules.enums.Privileges.*;

public final class NavigationSpecs {

    private NavigationSpecs(){}

    public static List<NavSpec> forPrincipal(UserPrincipal principal) {

        boolean isAdmin   = principal != null && principal.roles() != null && principal.roles().contains(RoleType.ADMIN);
        boolean isMedecin = principal != null && principal.roles() != null && principal.roles().contains(RoleType.MEDECIN);

        List<NavSpec> items = new ArrayList<>();

        // -------- Général (commun)
        items.add(item("Général", "Dashboard", "/static/icons/home.png", ApplicationPages.DASHBOARD, null));
        items.add(item("Général", "Profil", "/static/icons/profile.png", ApplicationPages.PROFILE, null));
        items.add(item("Général", "Notifications", "/static/icons/bell.png", ApplicationPages.NOTIFICATIONS, null));

        // -------- Admin
        if (isAdmin) {
            items.add(item("Administration", "Cabinets", "/static/icons/cabinet.png", ApplicationPages.CABINETS, CABINET_ACCESS));
            items.add(item("Administration", "Utilisateurs", "/static/icons/users.png", ApplicationPages.USERS, USERS_ACCESS));
            items.add(item("Administration", "Rôles", "/static/icons/users.png", ApplicationPages.ROLES, ROLES_ACCESS));
            // items.add(item("Système", "Sauvegardes & Sécurité", "/static/icons/settings.png", ApplicationPages.BACKUP_SECURITY, SECURITY_ACCESS));
            // items.add(item("Système", "Données Référentielles", "/static/icons/settings.png", ApplicationPages.REFERENCE_DATA, null));
            // items.add(item("Système", "Paramètres", "/static/icons/param.png", ApplicationPages.PARAMETRAGE, CABINET_ACCESS));
        }

        // -------- Médecin
        if (isMedecin) {
            items.add(item("Cabinet", "Patients", "/static/icons/patient.png", ApplicationPages.PATIENTS, PATIENT_ACCESS));
            items.add(item("Cabinet", "Agenda", "/static/icons/time-and-calendar.png", ApplicationPages.AGENDA, AGENDA_ACCESS));
            // items.add(item("Cabinet", "Dossiers Médicaux", "/static/icons/file-and-folder.png", ApplicationPages.DOSSIERS_MEDICAUX, DOSSIER_ACCESS));
            items.add(item("Cabinet", "Caisse", "/static/icons/caisse.png", ApplicationPages.CAISSE, CAISSE_ACCESS));
            items.add(item("Cabinet", "Cabinet", "/static/icons/cabinet.png", ApplicationPages.CABINET, null));
            // items.add(item("Système", "Paramètres", "/static/icons/param.png", ApplicationPages.PARAMETRAGE, CABINET_ACCESS));
        }

        // -------- Secrétaire (selon diagramme de cas d'utilisation)
        boolean isSecretaire = principal != null && principal.roles() != null && principal.roles().contains(RoleType.SECRETAIRE);
        if (isSecretaire) {
            // Gérer patients
            items.add(item("Patients", "Patients", "/static/icons/patient.png", ApplicationPages.PATIENTS, PATIENT_ACCESS));
            
            // Gérer rendez-vous patients (liste, créer, annuler)
            items.add(item("Rendez-vous", "Rendez-vous", "/static/icons/rendez-vous.png", ApplicationPages.RENDEZ_VOUS, RDV_ACCESS));
            
            // Gérer agenda médecin (vue calendrier mensuel)
            items.add(item("Agenda", "Agenda Médecin", "/static/icons/time-and-calendar.png", ApplicationPages.AGENDA, AGENDA_ACCESS));
            
            // Gérer dossiers médicaux (consultation uniquement)
            // items.add(item("Dossiers", "Dossiers Médicaux", "/static/icons/file-and-folder.png", ApplicationPages.DOSSIERS_MEDICAUX, DOSSIER_ACCESS));
            
            // Consulter factures (liste, voir détails)
            items.add(item("Facturation", "Factures", "/static/icons/facturer.png", ApplicationPages.FACTURES, FACTURES_ACCESS));
            
            // Gérer caisse (encaissements, paiements)
            items.add(item("Caisse", "Caisse", "/static/icons/caisse.png", ApplicationPages.CAISSE, CAISSE_ACCESS));
            
            // Cabinet (pour paramétrage)
            items.add(item("Cabinet", "Cabinet", "/static/icons/cabinet.png", ApplicationPages.CABINET, null));
        }

        return items;
    }

    private static NavSpec item(String section, String label, String iconPath,
                                ApplicationPages page, String privilegeOrNull) {
        return new NavSpec(section, label, iconPath, page.name(), privilegeOrNull);
    }
}
