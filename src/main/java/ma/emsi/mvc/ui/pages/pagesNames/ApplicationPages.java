package ma.emsi.mvc.ui.pages.pagesNames;

public enum ApplicationPages {
    DASHBOARD,

    // Général
    PROFILE,
    NOTIFICATIONS,

    // Métier
    PATIENTS,
    AGENDA,        // Agenda mensuel du médecin (vue calendrier)
    RENDEZ_VOUS,   // Gestion des rendez-vous (liste, créer, annuler) - pour secrétaire
    FACTURES,      // Gestion des factures (liste, consulter) - pour secrétaire
    CAISSE,        // Gestion de la caisse (encaissements, paiements)
    CABINET, // page cabinet courant (infos du cabinet)

    // Backoffice
    USERS,
    CABINETS,
    ROLES,
    BACKUP_SECURITY,
    REFERENCE_DATA,

    // Cabinet
    DOSSIERS_MEDICAUX,
    PARAMETRAGE
}
