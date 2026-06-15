package ma.emsi.mvc.ui.pages.otherPages;

import ma.emsi.config.ApplicationContext;
import ma.emsi.entities.modules.enums.Assurance;
import ma.emsi.entities.modules.enums.Sexe;
import ma.emsi.mvc.controllers.otherModules.api.PatientsController;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.patientDtos.CreatePatientRequest;
import ma.emsi.mvc.dto.patientDtos.PatientDTO;
import ma.emsi.mvc.dto.patientDtos.UpdatePatientRequest;
import ma.emsi.mvc.ui.frames.DashboardUI;
import ma.emsi.mvc.ui.pages.otherPages.DossiersPanel;
import ma.emsi.mvc.ui.pages.commonPages.CenterPanel;
import ma.emsi.mvc.ui.pages.pagesNames.ApplicationPages;
import ma.emsi.mvc.ui.palette.alert.Alert;
import ma.emsi.mvc.ui.palette.combos.CustomEnumComboBox;
import ma.emsi.mvc.ui.palette.components.ModernButton;
import ma.emsi.mvc.ui.palette.components.ModernTable;
import ma.emsi.mvc.ui.palette.design.DesignSystem;
import ma.emsi.mvc.ui.palette.fields.CustomTextField;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PatientsPanel extends JPanel {

    private final PatientsController controller;
    private final UserPrincipal principal;
    
    // Composants UI
    private JTable tablePatients;
    private DefaultTableModel tableModel;
    private CustomTextField tfSearch;
    private JButton btSearch, btNew, btEdit, btDelete, btRefresh;
    
    // Formulaire
    private JDialog dialogForm;
    private CustomTextField tfNom, tfPrenom, tfEmail, tfTel, tfAdresse;
    private JSpinner spDateNaissance;
    private CustomEnumComboBox<Sexe> cbSexe;
    private CustomEnumComboBox<Assurance> cbAssurance;
    private JButton btSave, btCancel;
    private PatientDTO currentPatient; // Pour l'édition

    public PatientsPanel(UserPrincipal principal) {
        this.principal = principal;
        this.controller = ApplicationContext.getBean(PatientsController.class);
        
        setLayout(new BorderLayout(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        setBackground(DesignSystem.BG_LIGHT);
        setBorder(new EmptyBorder(DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL));
        
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableWithControls(), BorderLayout.CENTER);
        
        loadPatients();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        
        JLabel title = new JLabel("Gestion des Patients");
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
        
        tfSearch = new CustomTextField("Rechercher par nom ou prénom...");
        tfSearch.setPreferredSize(new Dimension(300, 42));
        
        btSearch = createStyledButton("Rechercher", DesignSystem.PRIMARY_BLUE, e -> onSearch());
        
        searchPanel.add(tfSearch);
        searchPanel.add(btSearch);
        
        // Action buttons on right
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionPanel.setOpaque(false);
        
        btNew = createStyledButton("Nouveau", DesignSystem.SUCCESS_GREEN, e -> onNew());
        btEdit = createStyledButton("Modifier", DesignSystem.PRIMARY_BLUE, e -> onEdit());
        btDelete = createStyledButton("Supprimer", DesignSystem.ERROR_RED, e -> onDelete());
        btRefresh = createStyledButton("Actualiser", DesignSystem.TEXT_SECONDARY, e -> loadPatients());
        
        actionPanel.add(btNew);
        actionPanel.add(btEdit);
        actionPanel.add(btDelete);
        actionPanel.add(btRefresh);
        
        topBar.add(searchPanel, BorderLayout.WEST);
        topBar.add(actionPanel, BorderLayout.EAST);
        
        // Table
        String[] columns = {"ID", "Nom", "Prénom", "Email", "Téléphone", "Sexe", "Assurance", "Date Création", "Dossier"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == columns.length - 1; // Dossier column is editable for button
            }
            
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == columns.length - 1) {
                    return JButton.class;
                }
                return Object.class;
            }
        };
        
        tablePatients = new ModernTable(tableModel);
        
        // Configure button column
        TableColumn buttonColumn = tablePatients.getColumn("Dossier");
        buttonColumn.setCellRenderer(new ButtonRenderer());
        buttonColumn.setCellEditor(new ButtonEditor(new JCheckBox()));
        
        JScrollPane scrollPane = new JScrollPane(tablePatients);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        scrollPane.setBackground(DesignSystem.BG_WHITE);
        
        container.add(topBar, BorderLayout.NORTH);
        container.add(scrollPane, BorderLayout.CENTER);
        
        return container;
    }


    private void loadPatients() {
        try {
            List<PatientDTO> patients = controller.findAllPatients(0, 100);
            tableModel.setRowCount(0);
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            for (PatientDTO p : patients) {
                JButton btnDossier = createDossierButton(p.getId());
                tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getNom(),
                    p.getPrenom(),
                    p.getEmail() != null ? p.getEmail() : "—",
                    p.getTelephone() != null ? p.getTelephone() : "—",
                    p.getSexe() != null ? p.getSexe().name() : "—",
                    p.getAssurance() != null ? p.getAssurance().name() : "—",
                    p.getDateCreation() != null ? p.getDateCreation().format(formatter) : "—",
                    btnDossier
                });
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement des patients: " + e.getMessage());
        }
    }

    private void onSearch() {
        String keyword = tfSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadPatients();
            return;
        }
        
        try {
            List<PatientDTO> patients = controller.searchPatients(keyword);
            tableModel.setRowCount(0);
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            for (PatientDTO p : patients) {
                JButton btnDossier = createDossierButton(p.getId());
                tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getNom(),
                    p.getPrenom(),
                    p.getEmail() != null ? p.getEmail() : "—",
                    p.getTelephone() != null ? p.getTelephone() : "—",
                    p.getSexe() != null ? p.getSexe().name() : "—",
                    p.getAssurance() != null ? p.getAssurance().name() : "—",
                    p.getDateCreation() != null ? p.getDateCreation().format(formatter) : "—",
                    btnDossier
                });
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors de la recherche: " + e.getMessage());
        }
    }

    private void onNew() {
        currentPatient = null;
        showFormDialog("Nouveau Patient");
    }

    private void onEdit() {
        int row = tablePatients.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner un patient à modifier.");
            return;
        }
        
        Long patientId = (Long) tableModel.getValueAt(row, 0);
        try {
            currentPatient = controller.loadPatientById(patientId);
            if (currentPatient == null) {
                Alert.error(this, "Patient non trouvé.");
                return;
            }
            showFormDialog("Modifier Patient");
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement: " + e.getMessage());
        }
    }

    private void onDelete() {
        int row = tablePatients.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner un patient à supprimer.");
            return;
        }
        
        if (!Alert.confirm(this, "Êtes-vous sûr de vouloir supprimer ce patient ?")) {
            return;
        }
        
        Long patientId = (Long) tableModel.getValueAt(row, 0);
        try {
            controller.deletePatient(patientId);
            Alert.success(this, "Patient supprimé avec succès.");
            loadPatients();
        } catch (Exception e) {
            Alert.error(this, "Erreur lors de la suppression: " + e.getMessage());
        }
    }

    private void showFormDialog(String title) {
        dialogForm = new JDialog(SwingUtilities.getWindowAncestor(this), title, Dialog.ModalityType.APPLICATION_MODAL);
        dialogForm.setLayout(new BorderLayout());
        dialogForm.getRootPane().setBorder(BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT));
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(DesignSystem.BG_WHITE);
        content.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        
        // Champs du formulaire
        tfNom = new CustomTextField("Nom");
        tfNom.setPreferredSize(new Dimension(350, 42));
        tfPrenom = new CustomTextField("Prénom");
        tfPrenom.setPreferredSize(new Dimension(350, 42));
        tfEmail = new CustomTextField("Email");
        tfEmail.setPreferredSize(new Dimension(350, 42));
        tfTel = new CustomTextField("Téléphone");
        tfTel.setPreferredSize(new Dimension(350, 42));
        tfAdresse = new CustomTextField("Adresse");
        tfAdresse.setPreferredSize(new Dimension(350, 42));
        
        // Date de naissance
        spDateNaissance = new JSpinner(new SpinnerDateModel());
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.YEAR, -30); // Par défaut: il y a 30 ans
        spDateNaissance.setValue(cal.getTime());
        JSpinner.DateEditor dateNaissanceEditor = new JSpinner.DateEditor(spDateNaissance, "dd/MM/yyyy");
        spDateNaissance.setEditor(dateNaissanceEditor);
        spDateNaissance.setPreferredSize(new Dimension(350, 42));
        
        cbSexe = new CustomEnumComboBox<>(Sexe.class, "— Sexe —");
        cbSexe.setPreferredFieldSize(350, 42);
        cbAssurance = new CustomEnumComboBox<>(Assurance.class, "— Assurance —");
        cbAssurance.setPreferredFieldSize(350, 42);
        
        int row = 0;
        row = addFormRow(content, gc, row, "Nom *", tfNom);
        row = addFormRow(content, gc, row, "Prénom *", tfPrenom);
        row = addFormRow(content, gc, row, "Email", tfEmail);
        row = addFormRow(content, gc, row, "Téléphone *", tfTel);
        row = addFormRow(content, gc, row, "Adresse", tfAdresse);
        row = addFormRow(content, gc, row, "Date de Naissance", spDateNaissance);
        row = addFormRow(content, gc, row, "Sexe *", cbSexe);
        row = addFormRow(content, gc, row, "Assurance *", cbAssurance);
        
        // Remplir les champs si édition
        if (currentPatient != null) {
            tfNom.setText(currentPatient.getNom() != null ? currentPatient.getNom() : "");
            tfPrenom.setText(currentPatient.getPrenom() != null ? currentPatient.getPrenom() : "");
            tfEmail.setText(currentPatient.getEmail() != null ? currentPatient.getEmail() : "");
            tfTel.setText(currentPatient.getTelephone() != null ? currentPatient.getTelephone() : "");
            tfAdresse.setText(currentPatient.getAdresse() != null ? currentPatient.getAdresse() : "");
            if (currentPatient.getDateNaissance() != null) {
                java.util.Date date = java.sql.Date.valueOf(currentPatient.getDateNaissance());
                spDateNaissance.setValue(date);
            }
            cbSexe.setSelectedEnum(currentPatient.getSexe());
            cbAssurance.setSelectedEnum(currentPatient.getAssurance());
        }
        
        // Footer avec boutons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM));
        footer.setBackground(DesignSystem.BG_WHITE);
        
        btSave = createStyledButton("Enregistrer", DesignSystem.SUCCESS_GREEN, e -> onSave());
        btSave.setPreferredSize(new Dimension(120, 32));
        
        btCancel = createStyledButton("Annuler", DesignSystem.TEXT_SECONDARY, e -> dialogForm.dispose());
        btCancel.setPreferredSize(new Dimension(100, 32));
        
        footer.add(btSave);
        footer.add(btCancel);
        
        dialogForm.add(content, BorderLayout.CENTER);
        dialogForm.add(footer, BorderLayout.SOUTH);
        dialogForm.pack();
        dialogForm.setLocationRelativeTo(this);
        dialogForm.setVisible(true);
    }

    private int addFormRow(JPanel form, GridBagConstraints gc, int row, String label, JComponent field) {
        gc.gridy = row;
        gc.gridx = 0;
        gc.weightx = 0;
        
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Optima", Font.BOLD, 14));
        form.add(lbl, gc);
        
        gc.gridx = 1;
        gc.weightx = 1;
        form.add(field, gc);
        
        return row + 1;
    }

    private void onSave() {
        try {
            String nom = tfNom.getText().trim();
            String prenom = tfPrenom.getText().trim();
            String email = tfEmail.getText().trim();
            String tel = tfTel.getText().trim();
            String adresse = tfAdresse.getText().trim();
            
            if (nom.isEmpty() || prenom.isEmpty() || tel.isEmpty()) {
                Alert.warning(dialogForm, "Le nom, le prénom et le téléphone sont obligatoires.");
                return;
            }
            
            // Convertir la date de naissance
            java.util.Date dateValue = (java.util.Date) spDateNaissance.getValue();
            LocalDate dateNaissance = dateValue.toInstant()
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate();
            
            if (currentPatient == null) {
                // Création
                CreatePatientRequest request = CreatePatientRequest.builder()
                    .nom(nom)
                    .prenom(prenom)
                    .email(email.isEmpty() ? null : email)
                    .telephone(tel)
                    .adresse(adresse.isEmpty() ? null : adresse)
                    .dateNaissance(dateNaissance)
                    .sexe(cbSexe.getSelectedEnum())
                    .assurance(cbAssurance.getSelectedEnum())
                    .antecedentIds(new java.util.ArrayList<>())
                    .creePar(principal.login())
                    .build();
                
                controller.createPatient(request);
                Alert.success(this, "Patient créé avec succès.");
            } else {
                // Modification
                UpdatePatientRequest request = UpdatePatientRequest.builder()
                    .id(currentPatient.getId())
                    .nom(nom)
                    .prenom(prenom)
                    .email(email.isEmpty() ? null : email)
                    .telephone(tel)
                    .adresse(adresse.isEmpty() ? null : adresse)
                    .dateNaissance(dateNaissance)
                    .sexe(cbSexe.getSelectedEnum())
                    .assurance(cbAssurance.getSelectedEnum())
                    .antecedentIds(new java.util.ArrayList<>())
                    .modifiePar(principal.login())
                    .build();
                
                controller.updatePatient(request);
                Alert.success(this, "Patient modifié avec succès.");
            }
            
            dialogForm.dispose();
            loadPatients();
        } catch (Exception e) {
            Alert.error(dialogForm, "Erreur: " + e.getMessage());
        }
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
        btn.setMaximumSize(new Dimension(150, 32));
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
    
    private JButton createDossierButton(Long patientId) {
        JButton btn = new JButton("Dossier");
        btn.setFont(new Font("Optima", Font.PLAIN, 11));
        btn.setForeground(Color.WHITE);
        btn.setBackground(DesignSystem.PRIMARY_BLUE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DesignSystem.PRIMARY_BLUE.darker(), 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> onOpenDossier(patientId));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(DesignSystem.PRIMARY_BLUE.darker());
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(DesignSystem.PRIMARY_BLUE);
            }
        });
        
        return btn;
    }
    
    private void onOpenDossier(Long patientId) {
        try {
            // Get the DashboardUI parent
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window instanceof DashboardUI) {
                DashboardUI dashboard = (DashboardUI) window;
                // Navigate to DOSSIERS_MEDICAUX
                dashboard.navigateTo(ApplicationPages.DOSSIERS_MEDICAUX);
                
                // Wait a bit for the page to load, then load the patient
                SwingUtilities.invokeLater(() -> {
                    try {
                        Thread.sleep(100); // Small delay to ensure page is loaded
                        SwingUtilities.invokeLater(() -> {
                            // Find the DossiersPanel in the component hierarchy
                            DossiersPanel dossiersPanel = findDossiersPanel(dashboard);
                            if (dossiersPanel != null) {
                                dossiersPanel.loadPatientById(patientId);
                            }
                        });
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors de l'ouverture du dossier: " + e.getMessage());
        }
    }
    
    private DossiersPanel findDossiersPanel(Container parent) {
        for (Component comp : parent.getComponents()) {
            if (comp instanceof DossiersPanel) {
                return (DossiersPanel) comp;
            }
            if (comp instanceof Container) {
                DossiersPanel found = findDossiersPanel((Container) comp);
                if (found != null) return found;
            }
        }
        return null;
    }
    
    // Button renderer for table
    private class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            if (value instanceof JButton) {
                return (JButton) value;
            }
            return this;
        }
    }
    
    // Button editor for table
    private class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private Long patientId;
        private boolean isPushed;
        
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            if (value instanceof JButton) {
                button = (JButton) value;
                patientId = (Long) tableModel.getValueAt(row, 0);
            }
            isPushed = true;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                onOpenDossier(patientId);
            }
            isPushed = false;
            return button;
        }
        
        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }
}
