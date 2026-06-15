package ma.emsi.entities.modules.enums;


public final class Privileges {
    private Privileges() {}

    // ---- Administration
    public static final String USERS_ACCESS   = "GESTION_UTILISATEURS";
    public static final String CABINET_ACCESS = "GESTION_CABINET";
    public static final String ROLES_ACCESS   = "GESTION_ROLES";
    public static final String BACKUP_ACCESS  = "GESTION_SAUVEGARDES";
    public static final String SECURITY_ACCESS = "GESTION_SECURITE";
    public static final String LOGS_ACCESS    = "CONSULTER_LOGS";
    
    // ---- Données référentielles (Admin)
    public static final String ASSURANCES_ACCESS = "GESTION_ASSURANCES";
    public static final String ACTES_ACCESS      = "GESTION_ACTES";
    public static final String MEDICAMENTS_ACCESS = "GESTION_MEDICAMENTS";
    public static final String ANTECEDENTS_ACCESS = "GESTION_ANTECEDENTS";

    // ---- Métier
    public static final String PATIENT_ACCESS = "GESTION_PATIENTS";
    public static final String DOSSIER_ACCESS = "GERER_DOSSIERS";
    public static final String RDV_ACCESS     = "GERER_RDV";
    public static final String CAISSE_ACCESS  = "GESTION_CAISSE";
    public static final String AGENDA_ACCESS  = "GERER_AGENDA_MEDECIN";
    public static final String FACTURES_ACCESS = "GESTION_FACTURES";

}
