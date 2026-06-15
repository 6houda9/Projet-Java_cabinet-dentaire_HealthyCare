package ma.emsi.mvc.ui.pages.otherPages;

import ma.emsi.common.utils.RepoFactory;
import ma.emsi.config.ApplicationContext;
import ma.emsi.entities.modules.cabinet.CabinetMedical;
import ma.emsi.entities.modules.enums.RoleType;
import ma.emsi.entities.modules.enums.Sexe;
import ma.emsi.entities.modules.users.*;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.ui.palette.alert.Alert;
import ma.emsi.mvc.ui.palette.combos.CustomEnumComboBox;
import ma.emsi.mvc.ui.palette.components.ModernButton;
import ma.emsi.mvc.ui.palette.components.ModernTable;
import ma.emsi.mvc.ui.palette.design.DesignSystem;
import ma.emsi.mvc.ui.palette.fields.CustomTextField;
import ma.emsi.repository.api.*;
import ma.emsi.service.authentificationService.api.PasswordEncoder;
import ma.emsi.service.cabinetService.api.CabinetService;
import ma.emsi.service.common.Transaction;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

public class UsersPanel extends JPanel {

    private final UserPrincipal principal;
    
    private ModernTable tableUsers;
    private DefaultTableModel tableModel;
    private JButton btNew, btEdit, btDelete, btRefresh;
    private CustomTextField tfSearch;


    public UsersPanel(UserPrincipal principal) {
        this.principal = principal;
        
        setLayout(new BorderLayout(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        setBackground(DesignSystem.BG_LIGHT);
        setBorder(new EmptyBorder(DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL));
        setOpaque(true);
        
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableWithControls(), BorderLayout.CENTER);
        
        loadUsers();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        
        JLabel title = new JLabel("Gestion des Utilisateurs");
        title.setFont(DesignSystem.FONT_TITLE_LARGE);
        title.setForeground(DesignSystem.TEXT_PRIMARY);
        
        header.add(title, BorderLayout.WEST);
        
        return header;
    }

    private JComponent buildTableWithControls() {
        JPanel container = new JPanel(new BorderLayout(0, 12));
        container.setOpaque(false);
        
        // Top bar: Search (left) + Action buttons (right)
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(0, 0, 0, 0));
        
        // Search on left
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        searchPanel.setOpaque(false);
        
        tfSearch = new CustomTextField("Rechercher par nom...");
        tfSearch.setPreferredSize(new Dimension(300, 42));
        
        JButton btSearch = createStyledButton("Rechercher", DesignSystem.PRIMARY_BLUE, e -> onSearch());
        
        searchPanel.add(tfSearch);
        searchPanel.add(btSearch);
        
        // Action buttons on right
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionPanel.setOpaque(false);
        
        btNew = createStyledButton("Nouveau", DesignSystem.SUCCESS_GREEN, e -> onNew());
        btEdit = createStyledButton("Modifier", DesignSystem.PRIMARY_BLUE, e -> onEdit());
        btDelete = createStyledButton("Supprimer", DesignSystem.ERROR_RED, e -> onDelete());
        btRefresh = createStyledButton("Actualiser", DesignSystem.TEXT_SECONDARY, e -> loadUsers());
        
        actionPanel.add(btNew);
        actionPanel.add(btEdit);
        actionPanel.add(btDelete);
        actionPanel.add(btRefresh);
        
        topBar.add(searchPanel, BorderLayout.WEST);
        topBar.add(actionPanel, BorderLayout.EAST);
        
        // Table
        String[] columns = {"ID", "Nom", "Prénom", "Email", "Login", "Rôle", "Cabinet", "Salaire", "Date Recrutement"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableUsers = new ModernTable(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(tableUsers);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setOpaque(true);
        scrollPane.getViewport().setOpaque(true);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBackground(DesignSystem.BG_WHITE);
        
        container.add(topBar, BorderLayout.NORTH);
        container.add(scrollPane, BorderLayout.CENTER);
        
        return container;
    }

    private void onNew() {
        showUserDialog(null);
    }

    private void showUserDialog(Staff existingStaff) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), 
            existingStaff == null ? "Nouvel Utilisateur" : "Modifier Utilisateur", 
            Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT));
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(DesignSystem.BG_WHITE);
        content.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        
        // Champs du formulaire
        CustomTextField tfNom = new CustomTextField("Nom *");
        tfNom.setPreferredSize(new Dimension(350, 42));
        CustomTextField tfPrenom = new CustomTextField("Prénom *");
        tfPrenom.setPreferredSize(new Dimension(350, 42));
        CustomTextField tfEmail = new CustomTextField("Email");
        tfEmail.setPreferredSize(new Dimension(350, 42));
        CustomTextField tfLogin = new CustomTextField("Login *");
        tfLogin.setPreferredSize(new Dimension(350, 42));
        CustomTextField tfPassword = new CustomTextField(existingStaff == null ? "Mot de passe *" : "Nouveau mot de passe (laisser vide si inchangé)");
        tfPassword.setPreferredSize(new Dimension(350, 42));
        CustomTextField tfTel = new CustomTextField("Téléphone");
        tfTel.setPreferredSize(new Dimension(350, 42));
        CustomTextField tfAdresse = new CustomTextField("Adresse");
        tfAdresse.setPreferredSize(new Dimension(350, 42));
        CustomTextField tfCin = new CustomTextField("CIN");
        tfCin.setPreferredSize(new Dimension(350, 42));
        CustomTextField tfSalaire = new CustomTextField("Salaire");
        tfSalaire.setPreferredSize(new Dimension(350, 42));
        CustomTextField tfPrime = new CustomTextField("Prime");
        tfPrime.setPreferredSize(new Dimension(350, 42));
        CustomTextField tfSoldeConge = new CustomTextField("Solde congé");
        tfSoldeConge.setPreferredSize(new Dimension(350, 42));
        
        // Champs spécifiques selon le rôle
        CustomTextField tfSpecialite = new CustomTextField("Spécialité (Médecin)");
        tfSpecialite.setPreferredSize(new Dimension(350, 42));
        CustomTextField tfNumCNSS = new CustomTextField("Num CNSS (Secrétaire)");
        tfNumCNSS.setPreferredSize(new Dimension(350, 42));
        CustomTextField tfCommission = new CustomTextField("Commission (Secrétaire)");
        tfCommission.setPreferredSize(new Dimension(350, 42));
        
        // Date de naissance
        JSpinner spDateNaissance = new JSpinner(new SpinnerDateModel());
        java.util.Calendar calNaissance = java.util.Calendar.getInstance();
        calNaissance.add(java.util.Calendar.YEAR, -30);
        spDateNaissance.setValue(calNaissance.getTime());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spDateNaissance, "dd/MM/yyyy");
        spDateNaissance.setEditor(dateEditor);
        spDateNaissance.setPreferredSize(new Dimension(350, 42));
        
        // Date de recrutement
        JSpinner spDateRecrutement = new JSpinner(new SpinnerDateModel());
        spDateRecrutement.setValue(new Date());
        JSpinner.DateEditor recrutEditor = new JSpinner.DateEditor(spDateRecrutement, "dd/MM/yyyy");
        spDateRecrutement.setEditor(recrutEditor);
        spDateRecrutement.setPreferredSize(new Dimension(350, 42));
        
        CustomEnumComboBox<Sexe> cbSexe = new CustomEnumComboBox<>(Sexe.class, "— Sexe —");
        cbSexe.setPreferredFieldSize(350, 42);
        CustomEnumComboBox<RoleType> cbRole = new CustomEnumComboBox<>(RoleType.class, "— Rôle —");
        cbRole.setPreferredFieldSize(350, 42);
        
        // Combo box pour le cabinet
        JComboBox<CabinetMedical> cbCabinet = new JComboBox<>();
        cbCabinet.setPreferredSize(new Dimension(350, 42));
        cbCabinet.addItem(null); // Option "Aucun"
        try {
            CabinetService cabinetService = ApplicationContext.getBean(CabinetService.class);
            List<CabinetMedical> cabinets = cabinetService.findAllCabinets();
            for (CabinetMedical cabinet : cabinets) {
                cbCabinet.addItem(cabinet);
            }
            cbCabinet.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value == null) {
                        setText("— Aucun cabinet —");
                    } else if (value instanceof CabinetMedical) {
                        setText(((CabinetMedical) value).getNom() != null ? ((CabinetMedical) value).getNom() : "Cabinet #" + ((CabinetMedical) value).getId());
                    }
                    return this;
                }
            });
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement des cabinets: " + e.getMessage());
        }
        
        // Panel pour les champs spécifiques au rôle (caché par défaut)
        JPanel roleSpecificPanel = new JPanel(new GridBagLayout());
        roleSpecificPanel.setOpaque(false);
        roleSpecificPanel.setBorder(BorderFactory.createTitledBorder("Informations spécifiques au rôle"));
        GridBagConstraints gcRole = new GridBagConstraints();
        gcRole.insets = new Insets(5, 5, 5, 5);
        gcRole.fill = GridBagConstraints.HORIZONTAL;
        gcRole.weightx = 1;
        
        int rowRole = 0;
        rowRole = addFormRow(roleSpecificPanel, gcRole, rowRole, "Spécialité", tfSpecialite);
        rowRole = addFormRow(roleSpecificPanel, gcRole, rowRole, "Num CNSS", tfNumCNSS);
        rowRole = addFormRow(roleSpecificPanel, gcRole, rowRole, "Commission", tfCommission);
        
        // Listener pour afficher/cacher les champs spécifiques selon le rôle
        cbRole.addActionListener(e -> {
            RoleType selectedRole = cbRole.getSelectedEnum();
            tfSpecialite.setVisible(selectedRole == RoleType.MEDECIN);
            tfNumCNSS.setVisible(selectedRole == RoleType.SECRETAIRE);
            tfCommission.setVisible(selectedRole == RoleType.SECRETAIRE);
            roleSpecificPanel.setVisible(selectedRole != null && selectedRole != RoleType.ADMIN);
            dialog.pack();
        });
        
        // Remplir les champs si modification
        if (existingStaff != null) {
            tfNom.setText(existingStaff.getNom() != null ? existingStaff.getNom() : "");
            tfPrenom.setText(existingStaff.getPrenom() != null ? existingStaff.getPrenom() : "");
            tfEmail.setText(existingStaff.getEmail() != null ? existingStaff.getEmail() : "");
            tfLogin.setText(existingStaff.getLogin() != null ? existingStaff.getLogin() : "");
            tfTel.setText(existingStaff.getTel() != null ? existingStaff.getTel() : "");
            tfAdresse.setText(existingStaff.getAdresse() != null ? existingStaff.getAdresse() : "");
            tfCin.setText(existingStaff.getCin() != null ? existingStaff.getCin() : "");
            if (existingStaff.getSalaire() != null) tfSalaire.setText(String.valueOf(existingStaff.getSalaire()));
            if (existingStaff.getPrime() != null) tfPrime.setText(String.valueOf(existingStaff.getPrime()));
            if (existingStaff.getSoldeConge() != null) tfSoldeConge.setText(String.valueOf(existingStaff.getSoldeConge()));
            if (existingStaff.getDateNaissance() != null) {
                spDateNaissance.setValue(Date.from(existingStaff.getDateNaissance().atStartOfDay(ZoneId.systemDefault()).toInstant()));
            }
            if (existingStaff.getDateRecrutement() != null) {
                spDateRecrutement.setValue(Date.from(existingStaff.getDateRecrutement().atStartOfDay(ZoneId.systemDefault()).toInstant()));
            }
            if (existingStaff.getSexe() != null) {
                cbSexe.setSelectedEnum(existingStaff.getSexe());
            }
            if (existingStaff.getCabinetId() != null) {
                try {
                    CabinetService cabinetService = ApplicationContext.getBean(CabinetService.class);
                    CabinetMedical cabinet = cabinetService.loadCabinetComplete(existingStaff.getCabinetId());
                    if (cabinet != null) {
                        for (int i = 0; i < cbCabinet.getItemCount(); i++) {
                            if (cbCabinet.getItemAt(i) != null && cbCabinet.getItemAt(i).getId().equals(cabinet.getId())) {
                                cbCabinet.setSelectedIndex(i);
                                break;
                            }
                        }
                    }
                } catch (Exception e) {
                    // Ignorer
                }
            }
            
            // Déterminer le rôle
            if (existingStaff instanceof Admin) {
                cbRole.setSelectedEnum(RoleType.ADMIN);
            } else if (existingStaff instanceof Medecin) {
                cbRole.setSelectedEnum(RoleType.MEDECIN);
                tfSpecialite.setText(((Medecin) existingStaff).getSpecialite() != null ? ((Medecin) existingStaff).getSpecialite() : "");
            } else if (existingStaff instanceof Secretaire) {
                cbRole.setSelectedEnum(RoleType.SECRETAIRE);
                tfNumCNSS.setText(((Secretaire) existingStaff).getNumCNSS() != null ? ((Secretaire) existingStaff).getNumCNSS() : "");
                if (((Secretaire) existingStaff).getCommission() != null) {
                    tfCommission.setText(String.valueOf(((Secretaire) existingStaff).getCommission()));
                }
            }
        } else {
            // Par défaut pour nouveau
            cbRole.setSelectedIndex(0); // Placeholder
        }
        
        // Formulaire
        int row = 0;
        row = addFormRow(content, gc, row, "Rôle *", cbRole);
        row = addFormRow(content, gc, row, "Nom *", tfNom);
        row = addFormRow(content, gc, row, "Prénom *", tfPrenom);
        row = addFormRow(content, gc, row, "Email *", tfEmail);
        row = addFormRow(content, gc, row, "Login *", tfLogin);
        row = addFormRow(content, gc, row, existingStaff == null ? "Mot de passe *" : "Nouveau mot de passe", tfPassword);
        row = addFormRow(content, gc, row, "Téléphone", tfTel);
        row = addFormRow(content, gc, row, "Adresse", tfAdresse);
        row = addFormRow(content, gc, row, "CIN", tfCin);
        row = addFormRow(content, gc, row, "Sexe *", cbSexe);
        row = addFormRow(content, gc, row, "Date de naissance", spDateNaissance);
        row = addFormRow(content, gc, row, "Salaire", tfSalaire);
        row = addFormRow(content, gc, row, "Prime", tfPrime);
        row = addFormRow(content, gc, row, "Solde congé", tfSoldeConge);
        row = addFormRow(content, gc, row, "Date de recrutement", spDateRecrutement);
        row = addFormRow(content, gc, row, "Cabinet", cbCabinet);
        
        gc.gridy = row;
        gc.gridx = 0;
        gc.gridwidth = 2;
        roleSpecificPanel.setVisible(false);
        content.add(roleSpecificPanel, gc);
        
        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        JButton btCancel = createStyledButton("Annuler", DesignSystem.TEXT_SECONDARY, e -> dialog.dispose());
        
        JButton btSave = createStyledButton("Enregistrer", DesignSystem.SUCCESS_GREEN, null);
        btSave.addActionListener(e -> {
            if (saveUser(existingStaff, cbRole.getSelectedEnum(), tfNom, tfPrenom, tfEmail, tfLogin, tfPassword, 
                        tfTel, tfAdresse, tfCin, cbSexe.getSelectedEnum(), spDateNaissance, 
                        tfSalaire, tfPrime, tfSoldeConge, spDateRecrutement, 
                        (CabinetMedical) cbCabinet.getSelectedItem(),
                        tfSpecialite, tfNumCNSS, tfCommission)) {
                dialog.dispose();
                loadUsers();
            }
        });
        
        buttonPanel.add(btCancel);
        buttonPanel.add(btSave);
        
        // Mettre le contenu dans un scrollPane pour permettre le défilement
        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(DesignSystem.BG_WHITE);
        
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // Configurer la taille et centrer
        dialog.pack();
        dialog.setMinimumSize(new Dimension(650, 600));
        dialog.setPreferredSize(new Dimension(700, 800));
        dialog.setSize(700, 800);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(true);
        dialog.setVisible(true);
    }

    private int addFormRow(JPanel panel, GridBagConstraints gc, int row, String label, JComponent component) {
        gc.gridy = row;
        gc.gridx = 0;
        gc.weightx = 0;
        gc.gridwidth = 1;
        
        JLabel lbl = new JLabel(label + ":");
        lbl.setFont(DesignSystem.FONT_BOLD);
        lbl.setForeground(DesignSystem.TEXT_PRIMARY);
        lbl.setPreferredSize(new Dimension(180, 30));
        panel.add(lbl, gc);
        
        gc.gridx = 1;
        gc.weightx = 1;
        component.setPreferredSize(new Dimension(350, 42));
        panel.add(component, gc);
        
        return row + 1;
    }

    private boolean saveUser(Staff existingStaff, RoleType roleType, CustomTextField tfNom, CustomTextField tfPrenom,
                            CustomTextField tfEmail, CustomTextField tfLogin, CustomTextField tfPassword,
                            CustomTextField tfTel, CustomTextField tfAdresse, CustomTextField tfCin,
                            Sexe sexe, JSpinner spDateNaissance,
                            CustomTextField tfSalaire, CustomTextField tfPrime, CustomTextField tfSoldeConge,
                            JSpinner spDateRecrutement, CabinetMedical cabinet,
                            CustomTextField tfSpecialite, CustomTextField tfNumCNSS, CustomTextField tfCommission) {
        
        // Validation
        if (roleType == null) {
            Alert.warning(this, "Veuillez sélectionner un rôle.");
            return false;
        }
        
        String nom = getTextValue(tfNom);
        String prenom = getTextValue(tfPrenom);
        String login = getTextValue(tfLogin);
        String password = getTextValue(tfPassword);
        
        if (nom == null || nom.isEmpty() || nom.trim().isEmpty()) {
            Alert.warning(this, "Le nom est obligatoire (*).");
            return false;
        }
        
        if (prenom == null || prenom.isEmpty() || prenom.trim().isEmpty()) {
            Alert.warning(this, "Le prénom est obligatoire (*).");
            return false;
        }
        
        if (login == null || login.isEmpty() || login.trim().isEmpty()) {
            Alert.warning(this, "Le login est obligatoire (*).");
            return false;
        }
        
        if (existingStaff == null && (password == null || password.isEmpty() || password.trim().isEmpty())) {
            Alert.warning(this, "Le mot de passe est obligatoire pour un nouvel utilisateur.");
            return false;
        }
        
        // Vérifier email (obligatoire dans la base)
        String email = getTextValue(tfEmail);
        if (email == null || email.isEmpty() || email.trim().isEmpty()) {
            Alert.warning(this, "L'email est obligatoire (*).");
            return false;
        }
        
        // Vérifier le sexe si obligatoire (pour nouveau utilisateur)
        Sexe sexeToUse = sexe;
        if (sexeToUse == null) {
            if (existingStaff == null) {
                // Nouvel utilisateur : sexe obligatoire
                Alert.warning(this, "Veuillez sélectionner un sexe (*).");
                return false;
            } else {
                // Modification : utiliser le sexe existant si non sélectionné
                sexeToUse = existingStaff.getSexe();
                if (sexeToUse == null) {
                    Alert.warning(this, "Le sexe est obligatoire (*).");
                    return false;
                }
            }
        }
        
        // Nettoyer les valeurs - rendre finales pour les lambdas
        final String finalNom = nom.trim();
        final String finalPrenom = prenom.trim();
        final String finalLogin = login.trim();
        final String finalPassword = password != null ? password.trim() : "";
        final String finalEmail = email.trim();
        final Sexe finalSexeForLambda = sexeToUse;
        final Staff finalExistingStaff = existingStaff;
        final RoleType finalRoleType = roleType;
        final CabinetMedical finalCabinet = cabinet;
        
        try {
            var userRepoFactory = ApplicationContext.getRepoFactory(UserRepo.class);
            var staffRepoFactory = ApplicationContext.getRepoFactory(StaffRepo.class);
            var roleRepoFactory = ApplicationContext.getRepoFactory(RoleRepo.class);
            var adminRepoFactory = ApplicationContext.getRepoFactory(AdminRepo.class);
            var medecinRepoFactory = ApplicationContext.getRepoFactory(MedecinRepo.class);
            var secretaireRepoFactory = ApplicationContext.getRepoFactory(SecretaireRepo.class);
            var passwordEncoder = ApplicationContext.getBean(PasswordEncoder.class);
            
            if (passwordEncoder == null) {
                Alert.error(this, "Erreur de configuration: PasswordEncoder non trouvé. Veuillez redémarrer l'application.");
                return false;
            }
            
            final PasswordEncoder finalPasswordEncoder = passwordEncoder;
            
            Transaction.initTransaction(cnx -> {
                UserRepo userRepo = userRepoFactory.create(cnx);
                StaffRepo staffRepo = staffRepoFactory.create(cnx);
                RoleRepo roleRepo = roleRepoFactory.create(cnx);
                
                // Vérifier unicité login/email
                if (finalExistingStaff == null || !finalExistingStaff.getLogin().equals(finalLogin)) {
                    if (userRepo.existsByLogin(finalLogin)) {
                        throw new IllegalArgumentException("Ce login est déjà utilisé.");
                    }
                }
                if (finalExistingStaff == null || !finalEmail.equals(finalExistingStaff.getEmail())) {
                    if (userRepo.existsByEmail(finalEmail)) {
                        throw new IllegalArgumentException("Cet email est déjà utilisé.");
                    }
                }
                
                // Récupérer le rôle
                Role role = roleRepo.findByType(finalRoleType).orElseThrow(() -> new IllegalStateException("Rôle introuvable: " + finalRoleType));
                
                if (finalExistingStaff == null) {
                    // CRÉATION
                    // Créer Utilisateur
                    String telVal = getTextValue(tfTel);
                    String adresseVal = getTextValue(tfAdresse);
                    String cinVal = getTextValue(tfCin);
                    
                    // email et sexe sont déjà validés et non null à ce stade
                    Utilisateur user = Utilisateur.builder()
                        .nom(finalNom)
                        .prenom(finalPrenom)
                        .email(finalEmail)
                        .login(finalLogin)
                        .motDePasse(finalPasswordEncoder.encode(finalPassword))
                        .tel(telVal != null && !telVal.isEmpty() ? telVal.trim() : null)
                        .adresse(adresseVal != null && !adresseVal.isEmpty() ? adresseVal.trim() : null)
                        .cin(cinVal != null && !cinVal.isEmpty() ? cinVal.trim() : null)
                        .sexe(finalSexeForLambda)
                        .dateNaissance(spDateNaissance.getValue() != null ? 
                            ((Date) spDateNaissance.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate() : null)
                        .creePar(principal.login())
                        .modifiePar(principal.login())
                        .build();
                    
                    userRepo.create(user);
                    
                    // Créer Staff
                    String salaireStr = getTextValue(tfSalaire);
                    String primeStr = getTextValue(tfPrime);
                    String soldeCongeStr = getTextValue(tfSoldeConge);
                    Double salaire = salaireStr.isEmpty() ? null : Double.parseDouble(salaireStr);
                    Double prime = primeStr.isEmpty() ? null : Double.parseDouble(primeStr);
                    Integer soldeConge = soldeCongeStr.isEmpty() ? null : Integer.parseInt(soldeCongeStr);
                    LocalDate dateRecrutement = spDateRecrutement.getValue() != null ? 
                        ((Date) spDateRecrutement.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate() : LocalDate.now();
                    
                    Long userId = user.getId();
                    Long cabinetId = finalCabinet != null ? finalCabinet.getId() : null;
                    
                    Staff staff = Staff.builder()
                        .id(userId)
                        .salaire(salaire)
                        .prime(prime)
                        .soldeConge(soldeConge)
                        .dateRecrutement(dateRecrutement)
                        .cabinetId(cabinetId)
                        .build();
                    
                    staffRepo.insertStaffFields(staff);
                    
                    // Créer selon le type
                    if (finalRoleType == RoleType.ADMIN) {
                        AdminRepo adminRepo = adminRepoFactory.create(cnx);
                        Admin admin = Admin.builder().id(userId).build();
                        adminRepo.insertAdminFields(admin);
                    } else if (finalRoleType == RoleType.MEDECIN) {
                        MedecinRepo medRepo = medecinRepoFactory.create(cnx);
                        String specialiteVal = getTextValue(tfSpecialite);
                        Medecin medecin = Medecin.builder()
                            .id(userId)
                            .specialite(specialiteVal.isEmpty() ? null : specialiteVal)
                            .build();
                        medRepo.insertMedecinFields(medecin);
                    } else if (finalRoleType == RoleType.SECRETAIRE) {
                        SecretaireRepo secRepo = secretaireRepoFactory.create(cnx);
                        String numCNSS = getTextValue(tfNumCNSS);
                        String commissionStr = getTextValue(tfCommission);
                        Double commission = commissionStr.isEmpty() ? null : Double.parseDouble(commissionStr);
                        Secretaire secretaire = Secretaire.builder()
                            .id(userId)
                            .numCNSS(numCNSS.isEmpty() ? null : numCNSS)
                            .commission(commission)
                            .build();
                        secRepo.insertSecretaireFields(secretaire);
                    }
                    
                    // Assigner le rôle
                    Long roleId = role.getId();
                    roleRepo.assignRoleToUser(userId, roleId);
                    
                } else {
                    // MODIFICATION
                    Long existingStaffId = finalExistingStaff.getId();
                    Utilisateur user = userRepo.findById(existingStaffId);
                    if (user == null) {
                        throw new IllegalStateException("Utilisateur introuvable.");
                    }
                    
                    String telVal = getTextValue(tfTel);
                    String adresseVal = getTextValue(tfAdresse);
                    String cinVal = getTextValue(tfCin);
                    
                    user.setNom(finalNom);
                    user.setPrenom(finalPrenom);
                    user.setEmail(finalEmail);
                    user.setLogin(finalLogin);
                    if (!finalPassword.isEmpty()) {
                        user.setMotDePasse(finalPasswordEncoder.encode(finalPassword));
                    }
                    user.setTel(telVal != null && !telVal.isEmpty() ? telVal.trim() : null);
                    user.setAdresse(adresseVal != null && !adresseVal.isEmpty() ? adresseVal.trim() : null);
                    user.setCin(cinVal != null && !cinVal.isEmpty() ? cinVal.trim() : null);
                    user.setSexe(finalSexeForLambda);
                    user.setDateNaissance(spDateNaissance.getValue() != null ? 
                        ((Date) spDateNaissance.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate() : null);
                    user.setModifiePar(principal.login());
                    
                    userRepo.update(user);
                    
                    // Mettre à jour Staff
                    String salaireStr = getTextValue(tfSalaire);
                    String primeStr = getTextValue(tfPrime);
                    String soldeCongeStr = getTextValue(tfSoldeConge);
                    Double salaire = salaireStr.isEmpty() ? null : Double.parseDouble(salaireStr);
                    Double prime = primeStr.isEmpty() ? null : Double.parseDouble(primeStr);
                    Integer soldeConge = soldeCongeStr.isEmpty() ? null : Integer.parseInt(soldeCongeStr);
                    LocalDate dateRecrutement = spDateRecrutement.getValue() != null ? 
                        ((Date) spDateRecrutement.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate() : LocalDate.now();
                    
                    finalExistingStaff.setSalaire(salaire);
                    finalExistingStaff.setPrime(prime);
                    finalExistingStaff.setSoldeConge(soldeConge);
                    finalExistingStaff.setDateRecrutement(dateRecrutement);
                    Long cabinetId = finalCabinet != null ? finalCabinet.getId() : null;
                    finalExistingStaff.setCabinetId(cabinetId);
                    
                    staffRepo.updateStaffFields(finalExistingStaff);
                    
                    // Mettre à jour selon le type (si changement de rôle, nécessiterait suppression/création)
                    if (finalExistingStaff instanceof Medecin) {
                        MedecinRepo medRepo = medecinRepoFactory.create(cnx);
                        String specialiteVal = getTextValue(tfSpecialite);
                        ((Medecin) finalExistingStaff).setSpecialite(specialiteVal.isEmpty() ? null : specialiteVal);
                        medRepo.updateMedecinFields((Medecin) finalExistingStaff);
                    } else if (finalExistingStaff instanceof Secretaire) {
                        SecretaireRepo secRepo = secretaireRepoFactory.create(cnx);
                        String numCNSS = getTextValue(tfNumCNSS);
                        String commissionStr = getTextValue(tfCommission);
                        Double commission = commissionStr.isEmpty() ? null : Double.parseDouble(commissionStr);
                        ((Secretaire) finalExistingStaff).setNumCNSS(numCNSS.isEmpty() ? null : numCNSS);
                        ((Secretaire) finalExistingStaff).setCommission(commission);
                        secRepo.updateSecretaireFields((Secretaire) finalExistingStaff);
                    }
                }
                
                return null;
            });
            
            Alert.success(this, existingStaff == null ? "Utilisateur créé avec succès." : "Utilisateur modifié avec succès.");
            
            // Rafraîchir la liste des utilisateurs après modification
            SwingUtilities.invokeLater(() -> {
                loadUsers();
            });
            
            return true;
            
        } catch (NumberFormatException e) {
            Alert.error(this, "Erreur de format numérique. Vérifiez les champs numériques (Salaire, Prime, Solde congé, Commission).");
            return false;
        } catch (IllegalArgumentException e) {
            Alert.error(this, e.getMessage());
            return false;
        } catch (IllegalStateException e) {
            Alert.error(this, "Erreur: " + e.getMessage());
            return false;
        } catch (RuntimeException e) {
            // Extraire le message SQL si disponible
            String message = e.getMessage();
            if (e.getCause() instanceof java.sql.SQLException) {
                java.sql.SQLException sqlEx = (java.sql.SQLException) e.getCause();
                message = "Erreur de base de données: " + sqlEx.getMessage();
            }
            Alert.error(this, "Erreur lors de la sauvegarde: " + message);
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            String message = e.getMessage();
            if (e.getCause() != null) {
                message = e.getCause().getMessage();
            }
            Alert.error(this, "Erreur lors de la sauvegarde: " + message);
            e.printStackTrace();
            return false;
        }
    }

    private void onEdit() {
        int row = tableUsers.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner un utilisateur à modifier.");
            return;
        }
        
        Long userId = (Long) tableModel.getValueAt(row, 0);
        try {
            var staffRepoFactory = ApplicationContext.getRepoFactory(ma.emsi.repository.api.StaffRepo.class);
            Staff staff = ma.emsi.service.common.Transaction.initTransaction(cnx -> {
                var staffRepo = staffRepoFactory.create(cnx);
                return staffRepo.findById(userId);
            });
            
            if (staff != null) {
                showUserDialog(staff);
            } else {
                Alert.error(this, "Utilisateur introuvable.");
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement de l'utilisateur: " + e.getMessage());
        }
    }

    private void onDelete() {
        int row = tableUsers.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner un utilisateur à supprimer.");
            return;
        }
        
        Long userId = (Long) tableModel.getValueAt(row, 0);
        String nom = (String) tableModel.getValueAt(row, 1);
        String prenom = (String) tableModel.getValueAt(row, 2);
        
        if (!Alert.confirm(this, "Voulez-vous vraiment supprimer l'utilisateur " + nom + " " + prenom + " ?")) {
            return;
        }
        
        try {
            var staffRepoFactory = ApplicationContext.getRepoFactory(ma.emsi.repository.api.StaffRepo.class);
            var userRepoFactory = ApplicationContext.getRepoFactory(ma.emsi.repository.api.UserRepo.class);
            var roleRepoFactory = ApplicationContext.getRepoFactory(ma.emsi.repository.api.RoleRepo.class);
            
            ma.emsi.service.common.Transaction.initTransaction(cnx -> {
                var staffRepo = staffRepoFactory.create(cnx);
                var userRepo = userRepoFactory.create(cnx);
                var roleRepo = roleRepoFactory.create(cnx);
                
                // Supprimer les rôles associés
                List<Role> roles = roleRepo.findRolesByUtilisateurId(userId);
                for (Role role : roles) {
                    roleRepo.removeRoleFromUser(userId, role.getId());
                }
                
                // Supprimer Staff (qui supprimera aussi les tables spécifiques par CASCADE)
                staffRepo.deleteById(userId);
                
                // Supprimer Utilisateur
                userRepo.deleteById(userId);
                
                return null;
            });
            
            Alert.success(this, "Utilisateur supprimé avec succès.");
            loadUsers();
        } catch (Exception e) {
            Alert.error(this, "Erreur lors de la suppression: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadUsers() {
        try {
            var staffRepoFactory = ApplicationContext.getRepoFactory(ma.emsi.repository.api.StaffRepo.class);
            var roleRepoFactory = ApplicationContext.getRepoFactory(ma.emsi.repository.api.RoleRepo.class);
            
            List<Staff> users = ma.emsi.service.common.Transaction.initTransaction(cnx -> {
                var staffRepo = staffRepoFactory.create(cnx);
                return staffRepo.findAllOrderByNom();
            });
            
            tableModel.setRowCount(0);
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            
            for (Staff s : users) {
                // Déterminer le rôle principal via RoleRepo
                String rolePrincipal = "—";
                try {
                    List<Role> roles = ma.emsi.service.common.Transaction.initTransaction(cnx -> {
                        var roleRepo = roleRepoFactory.create(cnx);
                        return roleRepo.findRolesByUtilisateurId(s.getId());
                    });
                    
                    if (!roles.isEmpty()) {
                        RoleType roleType = roles.get(0).getType();
                        if (roleType != null) {
                            rolePrincipal = roleType.name();
                        }
                    }
                } catch (Exception e) {
                    // Si erreur, on laisse "—"
                    System.err.println("Erreur lors de la récupération du rôle pour l'utilisateur " + s.getId() + ": " + e.getMessage());
                }
                
                tableModel.addRow(new Object[]{
                    s.getId(),
                    s.getNom() != null ? s.getNom() : "—",
                    s.getPrenom() != null ? s.getPrenom() : "—",
                    s.getEmail() != null ? s.getEmail() : "—",
                    s.getLogin() != null ? s.getLogin() : "—",
                    rolePrincipal,
                    s.getCabinetId() != null ? "Cabinet #" + s.getCabinetId() : "—",
                    s.getSalaire() != null ? String.format("%.2f MAD", s.getSalaire()) : "—",
                    s.getDateRecrutement() != null ? s.getDateRecrutement().format(formatter) : "—"
                });
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement des utilisateurs: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void onSearch() {
        String keyword = tfSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadUsers();
            return;
        }
        
        try {
            // Utiliser StaffRepo pour rechercher directement les Staff
            var staffRepoFactory = ApplicationContext.getRepoFactory(StaffRepo.class);
            
            List<Staff> staffs = ma.emsi.service.common.Transaction.initTransaction(cnx -> {
                var staffRepo = staffRepoFactory.create(cnx);
                return staffRepo.searchByNom(keyword);
            });
            
            tableModel.setRowCount(0);
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            
            var roleRepoFactory = ApplicationContext.getRepoFactory(RoleRepo.class);
            
            for (Staff s : staffs) {
                String rolePrincipal = "—";
                
                // Récupérer le rôle via RoleRepo
                try {
                    List<Role> roles = ma.emsi.service.common.Transaction.initTransaction(cnx -> {
                        var roleRepo = roleRepoFactory.create(cnx);
                        return roleRepo.findRolesByUtilisateurId(s.getId());
                    });
                    
                    if (!roles.isEmpty()) {
                        RoleType roleType = roles.get(0).getType();
                        if (roleType != null) {
                            rolePrincipal = roleType.name();
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Erreur lors de la récupération du rôle pour l'utilisateur " + s.getId() + ": " + e.getMessage());
                }
                
                tableModel.addRow(new Object[]{
                    s.getId(),
                    s.getNom() != null ? s.getNom() : "—",
                    s.getPrenom() != null ? s.getPrenom() : "—",
                    s.getEmail() != null ? s.getEmail() : "—",
                    s.getLogin() != null ? s.getLogin() : "—",
                    rolePrincipal,
                    s.getCabinetId() != null ? "Cabinet #" + s.getCabinetId() : "—",
                    s.getSalaire() != null ? String.format("%.2f MAD", s.getSalaire()) : "—",
                    s.getDateRecrutement() != null ? s.getDateRecrutement().format(formatter) : "—"
                });
            }
            
            if (staffs.isEmpty()) {
                Alert.info(this, "Aucun utilisateur trouvé pour: " + keyword);
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors de la recherche: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Récupère la valeur d'un CustomTextField en gérant le placeholder
     */
    private String getTextValue(CustomTextField field) {
        String text = field.getText().trim();
        // Vérifier si le texte correspond au hint (placeholder)
        // Si le champ est vide ou contient le hint, retourner une chaîne vide
        if (text.isEmpty() || (field.getHint() != null && text.equals(field.getHint()))) {
            return "";
        }
        return text;
    }

    private JButton createStyledButton(String text, Color bgColor, java.awt.event.ActionListener listener) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Optima", Font.PLAIN, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bgColor.darker(), 1),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        btn.setOpaque(true);
        btn.setPreferredSize(new Dimension(100, 32));
        btn.setMinimumSize(new Dimension(90, 32));
        btn.setMaximumSize(new Dimension(120, 32));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (listener != null) {
            btn.addActionListener(listener);
        }
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor.darker());
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(bgColor.darker().darker(), 1),
                    BorderFactory.createEmptyBorder(6, 12, 6, 12)
                ));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(bgColor.darker(), 1),
                    BorderFactory.createEmptyBorder(6, 12, 6, 12)
                ));
            }
        });
        
        return btn;
    }
}
