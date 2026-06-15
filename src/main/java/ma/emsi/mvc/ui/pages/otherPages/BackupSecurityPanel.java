package ma.emsi.mvc.ui.pages.otherPages;

import ma.emsi.config.ApplicationContext;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.ui.palette.alert.Alert;
import ma.emsi.mvc.ui.palette.components.ModernButton;
import ma.emsi.mvc.ui.palette.components.ModernTable;
import ma.emsi.mvc.ui.palette.design.DesignSystem;
import ma.emsi.repository.api.UserRepo;
import ma.emsi.service.common.Transaction;
import ma.emsi.service.securityService.api.LoggingService;
import ma.emsi.service.securityService.impl.LoggingServiceImpl;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.common.utils.RepoFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class BackupSecurityPanel extends JPanel {

    private final UserPrincipal principal;
    private final LoggingService loggingService;
    private final RepoFactory<UserRepo> userRepoFactory;

    public BackupSecurityPanel(UserPrincipal principal) {
        this.principal = principal;
        this.loggingService = new LoggingServiceImpl();
        this.userRepoFactory = ApplicationContext.getRepoFactory(UserRepo.class);
        
        // Logger l'accès à ce panel
        loggingService.log("INFO", "Accès au panel Sauvegardes & Sécurité par " + principal.login());
        
        setLayout(new BorderLayout(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        setBackground(DesignSystem.BG_LIGHT);
        setBorder(new EmptyBorder(DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL));
        
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(DesignSystem.SPACING_MD, 0));
        header.setOpaque(false);
        
        JLabel title = new JLabel("Sauvegardes & Sécurité");
        title.setFont(DesignSystem.FONT_TITLE_LARGE);
        title.setForeground(DesignSystem.TEXT_PRIMARY);
        
        header.add(title, BorderLayout.WEST);
        return header;
    }

    private JComponent buildTabs() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(DesignSystem.FONT_BOLD);
        tabbedPane.setBackground(DesignSystem.BG_WHITE);
        
        tabbedPane.addTab("🔐 Sessions", buildSessionsPanel());
        tabbedPane.addTab("💾 Sauvegardes", buildBackupsPanel());
        tabbedPane.addTab("📋 Logs", buildLogsPanel());
        
        return tabbedPane;
    }

    // ========== ONGLET SESSIONS ==========
    
    private JPanel buildSessionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(DesignSystem.SPACING_MD, DesignSystem.SPACING_MD));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        String[] columns = {"ID Utilisateur", "Login", "Nom", "Dernière Connexion", "Rôle Principal"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new ModernTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT));
        
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, DesignSystem.SPACING_SM, 0));
        toolbar.setOpaque(false);
        
        ModernButton btRefresh = new ModernButton("🔄 Actualiser", DesignSystem.TEXT_SECONDARY);
        btRefresh.addActionListener(e -> loadSessions(model));
        ModernButton btTerminate = new ModernButton("🚫 Terminer Session", DesignSystem.ERROR_RED);
        btTerminate.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                Alert.warning(this, "Veuillez sélectionner une session.");
                return;
            }
            Long userId = (Long) model.getValueAt(row, 0);
            String userLogin = (String) model.getValueAt(row, 1);
            
            if (Alert.confirm(this, "Terminer la session de l'utilisateur '" + userLogin + "' ?\n\nCette action réinitialisera sa date de dernière connexion.")) {
                terminateSession(userId, userLogin, model);
            }
        });
        
        toolbar.add(btRefresh);
        toolbar.add(btTerminate);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(toolbar, BorderLayout.SOUTH);
        
        loadSessions(model);
        return panel;
    }

    private void loadSessions(DefaultTableModel model) {
        try {
            List<Object[]> sessions = Transaction.initTransaction((c) -> {
                List<Object[]> out = new ArrayList<>();
                // Récupérer les utilisateurs avec leur dernière connexion
                String sql = """
                    SELECT u.id, u.login, u.nom, u.lastLoginDate, 
                           (SELECT r.type FROM Roles r 
                            JOIN Utilisateur_Roles ur ON ur.role_id = r.id 
                            WHERE ur.utilisateur_id = u.id LIMIT 1) as roleType
                    FROM Utilisateurs u
                    WHERE u.lastLoginDate IS NOT NULL
                    ORDER BY u.lastLoginDate DESC
                    LIMIT 50
                    """;
                try (PreparedStatement ps = c.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        out.add(new Object[]{
                            rs.getLong("id"),
                            rs.getString("login"),
                            rs.getString("nom"),
                            rs.getDate("lastLoginDate") != null ? rs.getDate("lastLoginDate").toString() : "—",
                            rs.getString("roleType") != null ? rs.getString("roleType") : "—"
                        });
                    }
                }
                return out;
            });
            
            model.setRowCount(0);
            for (Object[] session : sessions) {
                model.addRow(session);
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement: " + e.getMessage());
            loggingService.log("ERROR", "Erreur lors du chargement des sessions: " + e.getMessage());
        }
    }
    
    private void terminateSession(Long userId, String userLogin, DefaultTableModel model) {
        try {
            Transaction.initTransaction((c) -> {
                UserRepo userRepo = userRepoFactory.create(c);
                userRepo.clearLastLoginDate(userId);
                loggingService.log("INFO", 
                    "Session terminée pour l'utilisateur " + userLogin + " (ID: " + userId + ") par " + principal.login());
                return true;
            });
            
            Alert.success(this, "Session de l'utilisateur '" + userLogin + "' terminée avec succès.");
            loadSessions(model); // Recharger la liste
        } catch (Exception e) {
            Alert.error(this, "Erreur lors de la terminaison de session: " + e.getMessage());
            loggingService.log("ERROR", "Erreur lors de la terminaison de session pour " + userLogin + ": " + e.getMessage());
            ConsoleLogger.error("Erreur lors de la terminaison de session", e);
        }
    }

    // ========== ONGLET SAUVEGARDES ==========
    
    private JPanel buildBackupsPanel() {
        JPanel panel = new JPanel(new BorderLayout(DesignSystem.SPACING_MD, DesignSystem.SPACING_MD));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        // Liste des sauvegardes
        String[] columns = {"Fichier", "Date", "Taille", "Statut"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new ModernTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT));
        
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, DesignSystem.SPACING_SM, 0));
        toolbar.setOpaque(false);
        
        ModernButton btCreate = new ModernButton("💾 Créer Sauvegarde", DesignSystem.SUCCESS_GREEN);
        btCreate.addActionListener(e -> createBackup(model));
        ModernButton btRestore = new ModernButton("📥 Restaurer", DesignSystem.PRIMARY_BLUE);
        btRestore.addActionListener(e -> restoreBackup());
        ModernButton btRefresh = new ModernButton("🔄 Actualiser", DesignSystem.TEXT_SECONDARY);
        btRefresh.addActionListener(e -> loadBackups(model));
        
        toolbar.add(btCreate);
        toolbar.add(btRestore);
        toolbar.add(btRefresh);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(toolbar, BorderLayout.SOUTH);
        
        loadBackups(model);
        return panel;
    }

    private void createBackup(DefaultTableModel model) {
        try {
            // Récupérer les informations de connexion
            Properties props = new Properties();
            try (InputStream is = getClass().getClassLoader().getResourceAsStream("config/application.properties")) {
                props.load(is);
            }
            
            String dbUrl = props.getProperty("datasource.url");
            String dbUser = props.getProperty("datasource.username");
            String dbPassword = props.getProperty("datasource.password");
            
            // Extraire le nom de la base de données de l'URL
            String dbName = dbUrl.substring(dbUrl.lastIndexOf("/") + 1);
            
            // Créer le nom du fichier de sauvegarde
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String backupFileName = "backup_" + dbName + "_" + timestamp + ".sql";
            
            // Créer le répertoire de sauvegarde par défaut
            Path backupDir = Paths.get(System.getProperty("user.home"), "DesktopAppBackups");
            if (!Files.exists(backupDir)) {
                Files.createDirectories(backupDir);
            }
            
            // Demander où sauvegarder (répertoire par défaut = DesktopAppBackups)
            JFileChooser fileChooser = new JFileChooser(backupDir.toFile());
            fileChooser.setDialogTitle("Choisir l'emplacement de la sauvegarde");
            fileChooser.setSelectedFile(new File(backupDir.toFile(), backupFileName));
            fileChooser.setFileFilter(new FileNameExtensionFilter("Fichiers SQL", "sql"));
            
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File backupFile = fileChooser.getSelectedFile();
                
                // Exécuter mysqldump
                SwingUtilities.invokeLater(() -> {
                    try {
                        ProcessBuilder pb = new ProcessBuilder(
                            "mysqldump",
                            "-u", dbUser,
                            dbPassword != null && !dbPassword.isEmpty() ? "-p" + dbPassword : "",
                            "--single-transaction",
                            "--routines",
                            "--triggers",
                            dbName
                        );
                        pb.redirectOutput(backupFile);
                        pb.redirectErrorStream(true);
                        
                        Process process = pb.start();
                        int exitCode = process.waitFor();
                        
                        if (exitCode == 0) {
                            Alert.success(this, "Sauvegarde créée avec succès: " + backupFile.getName());
                            loggingService.log("INFO", 
                                "Sauvegarde créée: " + backupFile.getName() + " par " + principal.login());
                            loadBackups(model);
                        } else {
                            // Lire l'erreur
                            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                                StringBuilder error = new StringBuilder();
                                String line;
                                while ((line = reader.readLine()) != null) {
                                    error.append(line).append("\n");
                                }
                                Alert.error(this, "Erreur lors de la sauvegarde:\n" + error.toString());
                            }
                        }
                    } catch (Exception ex) {
                        Alert.error(this, "Erreur: " + ex.getMessage() + 
                            "\n\nAssurez-vous que mysqldump est installé et accessible dans le PATH.");
                    }
                });
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors de la création de la sauvegarde: " + e.getMessage());
        }
    }

    private void restoreBackup() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Sélectionner le fichier de sauvegarde à restaurer");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Fichiers SQL", "sql"));
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File backupFile = fileChooser.getSelectedFile();
            if (!Alert.confirm(this, "ATTENTION: La restauration va écraser toutes les données actuelles.\nContinuer ?")) {
                return;
            }
            
            try {
                Properties props = new Properties();
                try (InputStream is = getClass().getClassLoader().getResourceAsStream("config/application.properties")) {
                    props.load(is);
                }
                
                String dbUrl = props.getProperty("datasource.url");
                String dbUser = props.getProperty("datasource.username");
                String dbPassword = props.getProperty("datasource.password");
                String dbName = dbUrl.substring(dbUrl.lastIndexOf("/") + 1);
                
                SwingUtilities.invokeLater(() -> {
                    try {
                        ProcessBuilder pb = new ProcessBuilder(
                            "mysql",
                            "-u", dbUser,
                            dbPassword != null && !dbPassword.isEmpty() ? "-p" + dbPassword : "",
                            dbName
                        );
                        pb.redirectInput(backupFile);
                        pb.redirectErrorStream(true);
                        
                        Process process = pb.start();
                        int exitCode = process.waitFor();
                        
                        if (exitCode == 0) {
                            Alert.success(this, "Base de données restaurée avec succès.");
                            loggingService.log("WARN", 
                                "Base de données restaurée depuis " + backupFile.getName() + " par " + principal.login());
                        } else {
                            Alert.error(this, "Erreur lors de la restauration.\nAssurez-vous que mysql est installé.");
                        }
                    } catch (Exception ex) {
                        Alert.error(this, "Erreur: " + ex.getMessage());
                    }
                });
            } catch (Exception e) {
                Alert.error(this, "Erreur: " + e.getMessage());
            }
        }
    }

    private void loadBackups(DefaultTableModel model) {
        // Chercher les fichiers de sauvegarde dans le répertoire de l'application
        try {
            Path backupDir = Paths.get(System.getProperty("user.home"), "DesktopAppBackups");
            if (!Files.exists(backupDir)) {
                Files.createDirectories(backupDir);
            }
            
            model.setRowCount(0);
            Files.list(backupDir)
                .filter(p -> p.getFileName().toString().endsWith(".sql"))
                .sorted((a, b) -> {
                    try {
                        return Files.getLastModifiedTime(b).compareTo(Files.getLastModifiedTime(a));
                    } catch (IOException e) {
                        return 0;
                    }
                })
                .forEach(p -> {
                    try {
                        long size = Files.size(p);
                        String sizeStr = size < 1024 ? size + " B" : 
                                       size < 1024 * 1024 ? (size / 1024) + " KB" : 
                                       (size / (1024 * 1024)) + " MB";
                        model.addRow(new Object[]{
                            p.getFileName().toString(),
                            Files.getLastModifiedTime(p).toString().substring(0, 19),
                            sizeStr,
                            "Disponible"
                        });
                    } catch (IOException e) {
                        // Ignore
                    }
                });
        } catch (Exception e) {
            // Pas de sauvegardes trouvées
        }
    }

    // ========== ONGLET LOGS ==========
    
    private JPanel buildLogsPanel() {
        JPanel panel = new JPanel(new BorderLayout(DesignSystem.SPACING_MD, DesignSystem.SPACING_MD));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        JTabbedPane logsTabs = new JTabbedPane();
        logsTabs.setFont(DesignSystem.FONT_BOLD);
        
        logsTabs.addTab("📋 Logs Système", buildSystemLogsPanel());
        logsTabs.addTab("🔍 Logs d'Audit", buildAuditLogsPanel());
        
        panel.add(logsTabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSystemLogsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        String[] columns = {"Date/Heure", "Niveau", "Message"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new ModernTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT));
        
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, DesignSystem.SPACING_SM, 0));
        toolbar.setOpaque(false);
        
        ModernButton btRefresh = new ModernButton("🔄 Actualiser", DesignSystem.TEXT_SECONDARY);
        btRefresh.addActionListener(e -> loadSystemLogs(model));
        ModernButton btClear = new ModernButton("🗑️ Effacer", DesignSystem.ERROR_RED);
        btClear.addActionListener(e -> {
            if (Alert.confirm(this, "Effacer tous les logs système ?\n\nCette action est irréversible.")) {
                loggingService.clearSystemLogs();
                loggingService.log("INFO", "Logs système effacés par " + principal.login());
                model.setRowCount(0);
                Alert.success(this, "Logs système effacés avec succès.");
                loadSystemLogs(model); // Recharger pour afficher le message
            }
        });
        
        toolbar.add(btRefresh);
        toolbar.add(btClear);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(toolbar, BorderLayout.SOUTH);
        
        loadSystemLogs(model);
        return panel;
    }

    private void loadSystemLogs(DefaultTableModel model) {
        try {
            List<String[]> logs = loggingService.getSystemLogs(500); // Limiter à 500 logs
            
            model.setRowCount(0);
            if (logs.isEmpty()) {
                model.addRow(new Object[]{
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                    "INFO",
                    "Aucun log système disponible. Les logs seront créés automatiquement lors des opérations."
                });
            } else {
                for (String[] log : logs) {
                    model.addRow(log);
                }
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement des logs système: " + e.getMessage());
            ConsoleLogger.error("Erreur lors du chargement des logs système", e);
        }
    }

    private JPanel buildAuditLogsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        String[] columns = {"Date/Heure", "Utilisateur", "Action", "Détails"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new ModernTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT));
        
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, DesignSystem.SPACING_SM, 0));
        toolbar.setOpaque(false);
        
        ModernButton btRefresh = new ModernButton("🔄 Actualiser", DesignSystem.TEXT_SECONDARY);
        btRefresh.addActionListener(e -> loadAuditLogs(model));
        
        toolbar.add(btRefresh);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(toolbar, BorderLayout.SOUTH);
        
        loadAuditLogs(model);
        return panel;
    }

    private void loadAuditLogs(DefaultTableModel model) {
        try {
            List<Object[]> allLogs = new ArrayList<>();
            
            // Liste des tables à auditer avec leurs informations
            List<String[]> auditTables = List.of(
                new String[]{"Utilisateurs", "id"},
                new String[]{"Patients", "id"},
                new String[]{"DossiersMedicaux", "id"},
                new String[]{"Consultations", "id"},
                new String[]{"Factures", "id"},
                new String[]{"Charges", "id"},
                new String[]{"Revenues", "id"},
                new String[]{"Actes", "id"},
                new String[]{"Medicaments", "id"},
                new String[]{"Antecedents", "id"}
            );
            
            // Récupérer les logs de chaque table séparément et les combiner
            for (String[] tableInfo : auditTables) {
                String tableName = tableInfo[0];
                String idColumn = tableInfo[1];
                
                List<Object[]> tableLogs = Transaction.initTransaction((c) -> {
                    List<Object[]> out = new ArrayList<>();
                    
                    // Récupérer les modifications
                    String sqlModif = String.format("""
                        SELECT dateDerniereModification, modifiePar, 'MODIFICATION' as action, 
                               CONCAT('Table: %s (ID: ', %s, ')') as details
                        FROM %s
                        WHERE modifiePar IS NOT NULL
                        ORDER BY dateDerniereModification DESC
                        LIMIT 50
                        """, tableName, idColumn, tableName);
                    
                    try (PreparedStatement ps = c.prepareStatement(sqlModif);
                         ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            Timestamp dateValue = rs.getTimestamp("dateDerniereModification");
                            String dateStr = dateValue != null ? dateValue.toString() : "—";
                            out.add(new Object[]{
                                dateStr,
                                rs.getString("modifiePar"),
                                rs.getString("action"),
                                rs.getString("details")
                            });
                        }
                    }
                    
                    // Récupérer les créations (uniquement celles créées par des utilisateurs, pas SYSTEM)
                    String sqlCreate = String.format("""
                        SELECT dateCreation, creePar, 'CREATION' as action, 
                               CONCAT('Table: %s (ID: ', %s, ')') as details
                        FROM %s
                        WHERE creePar IS NOT NULL AND creePar != 'SYSTEM'
                        ORDER BY dateCreation DESC
                        LIMIT 50
                        """, tableName, idColumn, tableName);
                    
                    try (PreparedStatement ps = c.prepareStatement(sqlCreate);
                         ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            // dateCreation est de type DATE, on le convertit en String directement
                            java.sql.Date dateValue = rs.getDate("dateCreation");
                            String dateStr = dateValue != null ? dateValue.toString() + " 00:00:00" : "—";
                            out.add(new Object[]{
                                dateStr,
                                rs.getString("creePar"),
                                rs.getString("action"),
                                rs.getString("details")
                            });
                        }
                    }
                    
                    return out;
                });
                
                allLogs.addAll(tableLogs);
            }
            
            // Trier par date décroissante et limiter à 500
            allLogs.sort((a, b) -> {
                String dateA = (String) a[0];
                String dateB = (String) b[0];
                if (dateA.equals("—")) return 1;
                if (dateB.equals("—")) return -1;
                return dateB.compareTo(dateA); // Décroissant
            });
            
            if (allLogs.size() > 500) {
                allLogs = allLogs.subList(0, 500);
            }
            
            model.setRowCount(0);
            for (Object[] log : allLogs) {
                model.addRow(log);
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement: " + e.getMessage());
            loggingService.log("ERROR", "Erreur lors du chargement des logs d'audit: " + e.getMessage());
            ConsoleLogger.error("Erreur lors du chargement des logs d'audit", e);
        }
    }
}

