package ma.emsi.mvc.ui.pages.otherPages;

import ma.emsi.config.ApplicationContext;
import ma.emsi.entities.modules.dossierMedical.Consultation;
import ma.emsi.entities.modules.dossierMedical.DossierMedical;
import ma.emsi.entities.modules.enums.RoleType;
import ma.emsi.entities.modules.enums.StatutConsultation;
import ma.emsi.entities.modules.users.Medecin;
import ma.emsi.mvc.controllers.otherModules.api.DossiersController;
import ma.emsi.mvc.controllers.otherModules.api.PatientsController;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.patientDtos.PatientDTO;
import ma.emsi.mvc.dto.dossierMedicalDtos.AddInterventionRequest;
import ma.emsi.mvc.dto.dossierMedicalDtos.CreateConsultationRequest;
import ma.emsi.repository.api.MedecinRepo;
import ma.emsi.mvc.ui.palette.alert.Alert;
import ma.emsi.mvc.ui.palette.combos.CustomEnumComboBox;
import ma.emsi.mvc.ui.palette.components.ModernButton;
import ma.emsi.mvc.ui.palette.components.ModernTable;
import ma.emsi.mvc.ui.palette.design.DesignSystem;
import ma.emsi.mvc.ui.palette.fields.CustomTextField;
import ma.emsi.mvc.ui.palette.fields.NumericField;
import ma.emsi.service.dossierMedicalService.api.ConsultationService;
import ma.emsi.service.dossierMedicalService.api.DossierMedicalService;
import ma.emsi.service.dossierMedicalService.api.FactureService;
import ma.emsi.service.dossierMedicalService.api.OrdonnanceService;
import ma.emsi.service.dossierMedicalService.api.SituationFinanciereService;
import ma.emsi.config.SessionFactory;
import ma.emsi.repository.impl.CertificatRepoImpl;
import ma.emsi.service.common.Transaction;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DossiersPanel extends JPanel {

    private final DossiersController controller;
    private final PatientsController patientsController;
    private final UserPrincipal principal;
    
    // Services
    private final DossierMedicalService dossierService;
    private final ConsultationService consultationService;
    private final SituationFinanciereService situationFinanciereService;
    private final FactureService factureService;
    private final OrdonnanceService ordonnanceService;
    
    // Onglets
    private JTabbedPane tabbedPane;
    private JPanel panelConsultations, panelOrdonnances, panelCertificats, panelFinancier;
    
    // Tables
    private JTable tableConsultations, tableOrdonnances, tableCertificats, tableFactures, tableInterventions;
    private DefaultTableModel modelConsultations, modelOrdonnances, modelCertificats, modelFactures, modelInterventions;
    
    // Sélection patient
    private JComboBox<PatientOption> cbPatient;
    private JButton btLoadDossier;
    private DossierMedical currentDossier;
    private JLabel lblPatientInfo;
    
    // Label pour le total
    private JLabel lblTotal;

    public DossiersPanel(UserPrincipal principal) {
        this.principal = principal;
        this.controller = ApplicationContext.getBean(DossiersController.class);
        this.patientsController = ApplicationContext.getBean(PatientsController.class);
        this.dossierService = ApplicationContext.getBean(DossierMedicalService.class);
        this.consultationService = ApplicationContext.getBean(ConsultationService.class);
        this.situationFinanciereService = ApplicationContext.getBean(SituationFinanciereService.class);
        this.factureService = ApplicationContext.getBean(FactureService.class);
        this.ordonnanceService = ApplicationContext.getBean(OrdonnanceService.class);
        
        setLayout(new BorderLayout(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        setBackground(DesignSystem.BG_LIGHT);
        setBorder(new EmptyBorder(DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL));
        
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
        
        loadPatientsIntoComboBox();
    }
    
    /**
     * Charge le dossier médical d'un patient par son ID
     * Cette méthode peut être appelée depuis d'autres panels pour ouvrir directement un dossier
     */
    public void loadPatientById(Long patientId) {
        if (patientId == null) return;
        
        // Sélectionner le patient dans le combo box
        for (int i = 0; i < cbPatient.getItemCount(); i++) {
            PatientOption option = cbPatient.getItemAt(i);
            if (option != null && option.id.equals(patientId)) {
                cbPatient.setSelectedIndex(i);
                break;
            }
        }
        
        // Charger le dossier
        onLoadDossier();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        
        JLabel title = new JLabel("Dossiers Médicaux");
        title.setFont(DesignSystem.FONT_TITLE_LARGE);
        title.setForeground(DesignSystem.TEXT_PRIMARY);
        
        // Sélection patient
        JPanel patientPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        patientPanel.setOpaque(false);
        
        JLabel lblPatient = new JLabel("Patient:");
        lblPatient.setFont(new Font("Optima", Font.BOLD, 14));
        lblPatient.setForeground(DesignSystem.TEXT_SECONDARY);
        
        cbPatient = new JComboBox<>();
        cbPatient.setPreferredSize(new Dimension(300, 40));
        cbPatient.setFont(new Font("Optima", Font.PLAIN, 14));
        cbPatient.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof PatientOption) {
                    setText(((PatientOption) value).label);
                }
                return this;
            }
        });
        
        btLoadDossier = createStyledButton("Charger Dossier", DesignSystem.PRIMARY_BLUE, e -> onLoadDossier());
        btLoadDossier.setPreferredSize(new Dimension(140, 32));
        
        lblPatientInfo = new JLabel("—");
        lblPatientInfo.setFont(new Font("Optima", Font.PLAIN, 14));
        lblPatientInfo.setForeground(DesignSystem.TEXT_SECONDARY);
        
        patientPanel.add(lblPatient);
        patientPanel.add(cbPatient);
        patientPanel.add(btLoadDossier);
        patientPanel.add(Box.createHorizontalStrut(20));
        patientPanel.add(lblPatientInfo);
        
        header.add(title, BorderLayout.WEST);
        header.add(patientPanel, BorderLayout.EAST);
        
        return header;
    }


    private JComponent buildTabs() {
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(DesignSystem.FONT_BOLD);
        tabbedPane.setBackground(DesignSystem.BG_WHITE);
        tabbedPane.setOpaque(true);
        
        // Set background for tab area and content area
        UIManager.put("TabbedPane.background", DesignSystem.BG_WHITE);
        UIManager.put("TabbedPane.tabAreaBackground", DesignSystem.BG_LIGHT);
        UIManager.put("TabbedPane.contentAreaColor", DesignSystem.BG_WHITE);
        
        panelConsultations = buildConsultationsPanel();
        panelOrdonnances = buildOrdonnancesPanel();
        panelCertificats = buildCertificatsPanel();
        panelFinancier = buildFinancierPanel();
        
        // Set background for each panel
        panelConsultations.setBackground(DesignSystem.BG_WHITE);
        panelOrdonnances.setBackground(DesignSystem.BG_WHITE);
        panelCertificats.setBackground(DesignSystem.BG_WHITE);
        panelFinancier.setBackground(DesignSystem.BG_WHITE);
        
        tabbedPane.addTab("Consultations", panelConsultations);
        tabbedPane.addTab("Ordonnances", panelOrdonnances);
        tabbedPane.addTab("Certificats", panelCertificats);
        tabbedPane.addTab("Financier", panelFinancier);
        
        // Create custom tab components with modern design
        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            JLabel tabLabel = createTabLabel(tabbedPane.getTitleAt(i), i == 0);
            tabbedPane.setTabComponentAt(i, tabLabel);
        }
        
        // Update tab appearance when selection changes
        tabbedPane.addChangeListener(e -> updateTabAppearance());
        
        return tabbedPane;
    }
    
    private JLabel createTabLabel(String text, boolean isSelected) {
        JLabel label = new JLabel(text);
        label.setFont(DesignSystem.FONT_BOLD);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        if (isSelected) {
            label.setBackground(DesignSystem.PRIMARY_BLUE);
            label.setForeground(DesignSystem.TEXT_WHITE);
        } else {
            label.setBackground(DesignSystem.BG_LIGHT);
            label.setForeground(DesignSystem.TEXT_SECONDARY);
        }
        
        return label;
    }
    
    private void updateTabAppearance() {
        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            Component tabComp = tabbedPane.getTabComponentAt(i);
            if (tabComp instanceof JLabel) {
                JLabel label = (JLabel) tabComp;
                if (i == tabbedPane.getSelectedIndex()) {
                    label.setBackground(DesignSystem.PRIMARY_BLUE);
                    label.setForeground(DesignSystem.TEXT_WHITE);
                } else {
                    label.setBackground(DesignSystem.BG_LIGHT);
                    label.setForeground(DesignSystem.TEXT_SECONDARY);
                }
            }
        }
    }

    // ========== ONGLET CONSULTATIONS ==========
    
    private JPanel buildConsultationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(DesignSystem.SPACING_MD, DesignSystem.SPACING_MD));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        // Container principal avec deux sections séparées
        JPanel mainContainer = new JPanel(new BorderLayout(0, DesignSystem.SPACING_LG));
        mainContainer.setOpaque(false);
        
        // ========== SECTION CONSULTATIONS ==========
        JPanel consultationsSection = new JPanel(new BorderLayout(0, 12));
        consultationsSection.setOpaque(false);
        
        // Titre et boutons pour Consultations
        JPanel consultationsHeader = new JPanel(new BorderLayout(12, 0));
        consultationsHeader.setOpaque(false);
        
        JLabel lblConsultations = new JLabel("Consultations");
        lblConsultations.setFont(DesignSystem.FONT_TITLE_SMALL);
        lblConsultations.setForeground(DesignSystem.TEXT_PRIMARY);
        
        JPanel consultationsActionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        consultationsActionPanel.setOpaque(false);
        
        JButton btNewConsultation = createStyledButton("Nouvelle Consultation", DesignSystem.SUCCESS_GREEN, e -> onNewConsultation());
        JButton btRefreshConsultations = createStyledButton("Actualiser", DesignSystem.TEXT_SECONDARY, e -> loadConsultations());
        
        consultationsActionPanel.add(btNewConsultation);
        consultationsActionPanel.add(btRefreshConsultations);
        
        consultationsHeader.add(lblConsultations, BorderLayout.WEST);
        consultationsHeader.add(consultationsActionPanel, BorderLayout.EAST);
        
        // Table Consultations
        String[] columns = {"ID", "Date", "Médecin", "Statut", "Observations", "Interventions", "Action"};
        modelConsultations = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == columns.length - 1; // Action column is editable for button
            }
            
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == columns.length - 1) {
                    return JButton.class;
                }
                return Object.class;
            }
        };
        
        tableConsultations = new ModernTable(modelConsultations);
        tableConsultations.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableConsultations.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadInterventionsForSelectedConsultation();
            }
        });
        
        // Configure button column
        TableColumn buttonColumn = tableConsultations.getColumn("Action");
        buttonColumn.setCellRenderer(new InterventionButtonRenderer());
        buttonColumn.setCellEditor(new InterventionButtonEditor(new JCheckBox()));
        
        JScrollPane scrollPaneConsultations = new JScrollPane(tableConsultations);
        scrollPaneConsultations.setBorder(BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT));
        scrollPaneConsultations.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPaneConsultations.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPaneConsultations.setPreferredSize(new Dimension(Integer.MAX_VALUE, 350));
        scrollPaneConsultations.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));
        
        consultationsSection.add(consultationsHeader, BorderLayout.NORTH);
        consultationsSection.add(scrollPaneConsultations, BorderLayout.CENTER);
        
        // ========== SECTION INTERVENTIONS ==========
        JPanel interventionsSection = new JPanel(new BorderLayout(0, 12));
        interventionsSection.setOpaque(false);
        
        // Titre pour Interventions
        JLabel lblInterventions = new JLabel("Interventions");
        lblInterventions.setFont(DesignSystem.FONT_TITLE_SMALL);
        lblInterventions.setForeground(DesignSystem.TEXT_PRIMARY);
        lblInterventions.setBorder(new EmptyBorder(0, 0, 8, 0));
        
        // Table Interventions
        String[] interventionColumns = {"ID", "Acte", "Prix Patient (MAD)", "Numéro Dent", "Date Création"};
        modelInterventions = new DefaultTableModel(interventionColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableInterventions = new ModernTable(modelInterventions);
        
        JScrollPane scrollPaneInterventions = new JScrollPane(tableInterventions);
        scrollPaneInterventions.setBorder(BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT));
        scrollPaneInterventions.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPaneInterventions.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPaneInterventions.setPreferredSize(new Dimension(Integer.MAX_VALUE, 300));
        scrollPaneInterventions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        
        interventionsSection.add(lblInterventions, BorderLayout.NORTH);
        interventionsSection.add(scrollPaneInterventions, BorderLayout.CENTER);
        
        // ========== ASSEMBLAGE ==========
        // Utiliser BoxLayout vertical pour empiler les deux sections fixées
        JPanel verticalContainer = new JPanel();
        verticalContainer.setLayout(new BoxLayout(verticalContainer, BoxLayout.Y_AXIS));
        verticalContainer.setOpaque(false);
        verticalContainer.add(consultationsSection);
        verticalContainer.add(Box.createVerticalStrut(DesignSystem.SPACING_LG));
        verticalContainer.add(interventionsSection);
        
        mainContainer.add(verticalContainer, BorderLayout.CENTER);
        panel.add(mainContainer, BorderLayout.CENTER);
        
        return panel;
    }

    // ========== ONGLET ORDONNANCES ==========
    
    private JPanel buildOrdonnancesPanel() {
        JPanel panel = new JPanel(new BorderLayout(DesignSystem.SPACING_MD, DesignSystem.SPACING_MD));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        JPanel container = new JPanel(new BorderLayout(0, 12));
        container.setOpaque(false);
        
        // Top bar: Action buttons (right)
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);
        
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionPanel.setOpaque(false);
        
        JButton btNew = createStyledButton("Nouvelle Ordonnance", DesignSystem.SUCCESS_GREEN, e -> onNewOrdonnance());
        JButton btRefresh = createStyledButton("Actualiser", DesignSystem.TEXT_SECONDARY, e -> loadOrdonnances());
        
        actionPanel.add(btNew);
        actionPanel.add(btRefresh);
        
        topBar.add(actionPanel, BorderLayout.EAST);
        
        String[] columns = {"ID", "Date", "Médecin", "Prescriptions"};
        modelOrdonnances = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableOrdonnances = new ModernTable(modelOrdonnances);
        
        JScrollPane scrollPane = new JScrollPane(tableOrdonnances);
        scrollPane.setBorder(BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT));
        
        container.add(topBar, BorderLayout.NORTH);
        container.add(scrollPane, BorderLayout.CENTER);
        
        panel.add(container, BorderLayout.CENTER);
        
        return panel;
    }

    // ========== ONGLET CERTIFICATS ==========
    
    private JPanel buildCertificatsPanel() {
        JPanel panel = new JPanel(new BorderLayout(DesignSystem.SPACING_MD, DesignSystem.SPACING_MD));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        JPanel container = new JPanel(new BorderLayout(0, 12));
        container.setOpaque(false);
        
        // Top bar: Action buttons (right)
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);
        
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionPanel.setOpaque(false);
        
        JButton btNew = createStyledButton("Nouveau Certificat", DesignSystem.SUCCESS_GREEN, e -> onNewCertificat());
        JButton btRefresh = createStyledButton("Actualiser", DesignSystem.TEXT_SECONDARY, e -> loadCertificats());
        
        actionPanel.add(btNew);
        actionPanel.add(btRefresh);
        
        topBar.add(actionPanel, BorderLayout.EAST);
        
        String[] columns = {"ID", "Date", "Type", "Médecin"};
        modelCertificats = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableCertificats = new ModernTable(modelCertificats);
        
        JScrollPane scrollPane = new JScrollPane(tableCertificats);
        scrollPane.setBorder(BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT));
        
        container.add(topBar, BorderLayout.NORTH);
        container.add(scrollPane, BorderLayout.CENTER);
        
        panel.add(container, BorderLayout.CENTER);
        
        return panel;
    }

    // ========== ONGLET FINANCIER ==========
    
    private JPanel buildFinancierPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        
        // Total uniquement
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        totalPanel.setOpaque(false);
        totalPanel.setBorder(new EmptyBorder(0, 0, 16, 0));
        
        JLabel lblTitle = new JLabel("Total: ");
        lblTitle.setFont(DesignSystem.FONT_TITLE_MEDIUM);
        lblTitle.setForeground(DesignSystem.TEXT_PRIMARY);
        
        lblTotal = new JLabel("0.00 MAD");
        lblTotal.setFont(DesignSystem.FONT_TITLE_MEDIUM);
        lblTotal.setForeground(DesignSystem.PRIMARY_BLUE);
        
        totalPanel.add(lblTitle);
        totalPanel.add(lblTotal);
        
        // Table des factures
        String[] columns = {"ID", "Date", "Total", "Payé", "Reste", "Statut"};
        modelFactures = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableFactures = new ModernTable(modelFactures);
        
        JScrollPane scrollPane = new JScrollPane(tableFactures);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        
        JPanel container = new JPanel(new BorderLayout(0, 12));
        container.setOpaque(false);
        
        // Top bar: Action buttons (right)
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);
        
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionPanel.setOpaque(false);
        
        JButton btGenerate = createStyledButton("Générer Facture", DesignSystem.SUCCESS_GREEN, e -> onGenerateFacture());
        JButton btRefresh = createStyledButton("Actualiser", DesignSystem.TEXT_SECONDARY, e -> loadFinancier());
        
        actionPanel.add(btGenerate);
        actionPanel.add(btRefresh);
        
        topBar.add(actionPanel, BorderLayout.EAST);
        
        container.add(topBar, BorderLayout.NORTH);
        container.add(scrollPane, BorderLayout.CENTER);
        
        panel.add(totalPanel, BorderLayout.NORTH);
        panel.add(container, BorderLayout.CENTER);
        
        return panel;
    }


    // ========== ACTIONS ==========
    
    /**
     * Convertit une valeur en Long (gère Double, Integer, Long, Number)
     */
    private Long convertToLong(Object value) {
        if (value == null) {
            return null;
        }
        try {
            if (value instanceof Long) {
                return (Long) value;
            } else if (value instanceof Double) {
                return ((Double) value).longValue();
            } else if (value instanceof Integer) {
                return ((Integer) value).longValue();
            } else if (value instanceof Number) {
                return ((Number) value).longValue();
            } else {
                // Essayer de convertir via String
                String str = value.toString();
                try {
                    return Long.parseLong(str);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Impossible de convertir en Long: " + value + " (type: " + value.getClass().getName() + ")");
                }
            }
        } catch (ClassCastException e) {
            // Gestion explicite de ClassCastException
            throw new IllegalArgumentException("Erreur de conversion: " + value + " (type: " + value.getClass().getName() + ") vers Long. " + e.getMessage(), e);
        }
    }
    
    private void loadPatientsIntoComboBox() {
        try {
            List<PatientDTO> patients = patientsController.findAllPatients(0, 1000);
            cbPatient.removeAllItems();
            
            for (PatientDTO p : patients) {
                String label = p.getNom() + " " + p.getPrenom() + " (ID: " + p.getId() + ")";
                cbPatient.addItem(new PatientOption(p.getId(), label));
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement des patients: " + e.getMessage());
        }
    }

    private void onLoadDossier() {
        try {
            PatientOption selected = (PatientOption) cbPatient.getSelectedItem();
            if (selected == null) {
                Alert.warning(this, "Veuillez sélectionner un patient.");
                return;
            }
            
            Long patientId = selected.id;
            
            currentDossier = controller.loadDossierByPatientId(patientId);
            if (currentDossier == null) {
                Alert.error(this, "Dossier médical non trouvé pour ce patient.");
                return;
            }
            
            if (currentDossier.getPatient() != null) {
                String patientName = currentDossier.getPatient().getNom() + " " + 
                                    currentDossier.getPatient().getPrenom();
                lblPatientInfo.setText("Patient: " + patientName);
            } else {
                lblPatientInfo.setText("Dossier ID: " + currentDossier.getId());
            }
            
            // Charger les données dans tous les onglets
            loadConsultations();
            loadOrdonnances();
            loadCertificats();
            loadFinancier();
            
            Alert.success(this, "Dossier chargé avec succès.");
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement: " + e.getMessage());
        }
    }

    private void loadConsultations() {
        if (currentDossier == null) return;
        
        try {
            List<Consultation> consultations = consultationService.findByDossierId(currentDossier.getId());
            modelConsultations.setRowCount(0);
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            for (Consultation c : consultations) {
                String medecinName = c.getMedecin() != null ? 
                    (c.getMedecin().getNom() + " " + c.getMedecin().getPrenom()) : "—";
                
                // Charger le nombre d'interventions depuis la base de données
                int interventionsCount = 0;
                try {
                    List<ma.emsi.entities.modules.dossierMedical.InterventionMedecin> interventions = 
                        ma.emsi.service.common.Transaction.initTransaction(cnx -> {
                            ma.emsi.repository.api.InterventionMedecinRepo repo = 
                                ma.emsi.config.ApplicationContext.getRepoFactory(ma.emsi.repository.api.InterventionMedecinRepo.class).create(cnx);
                            return repo.findByConsultationId(c.getId());
                        });
                    interventionsCount = interventions != null ? interventions.size() : 0;
                } catch (Exception ex) {
                    // Ignorer l'erreur et continuer avec 0
                    interventionsCount = 0;
                }
                
                JButton btnAddIntervention = createInterventionButton(c.getId());
                modelConsultations.addRow(new Object[]{
                    c.getId(),
                    c.getDateConsultation() != null ? c.getDateConsultation().format(formatter) : "—",
                    medecinName,
                    c.getStatut() != null ? c.getStatut().name() : "—",
                    c.getObservationMedecin() != null ? 
                        (c.getObservationMedecin().length() > 50 ? 
                         c.getObservationMedecin().substring(0, 50) + "..." : 
                         c.getObservationMedecin()) : "—",
                    interventionsCount,
                    btnAddIntervention
                });
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement des consultations: " + e.getMessage());
        }
    }
    
    private void loadInterventionsForSelectedConsultation() {
        if (modelInterventions == null) return;
        
        int row = tableConsultations.getSelectedRow();
        if (row < 0) {
            modelInterventions.setRowCount(0);
            return;
        }
        
        try {
            Long consultationId = convertToLong(modelConsultations.getValueAt(row, 0));
            
            List<ma.emsi.entities.modules.dossierMedical.InterventionMedecin> interventions = 
                ma.emsi.service.common.Transaction.initTransaction(cnx -> {
                    ma.emsi.repository.api.InterventionMedecinRepo repo = 
                        ma.emsi.config.ApplicationContext.getRepoFactory(ma.emsi.repository.api.InterventionMedecinRepo.class).create(cnx);
                    return repo.findByConsultationId(consultationId);
                });
            
            modelInterventions.setRowCount(0);
            
            for (ma.emsi.entities.modules.dossierMedical.InterventionMedecin intervention : interventions) {
                // Charger l'acte pour afficher son libellé
                String acteLibelle = "—";
                if (intervention.getActeId() != null) {
                    try {
                        ma.emsi.entities.modules.dossierMedical.Acte acte = 
                            ma.emsi.service.common.Transaction.initTransaction(cnx -> {
                                ma.emsi.repository.api.ActeRepo acteRepo = 
                                    ma.emsi.config.ApplicationContext.getRepoFactory(ma.emsi.repository.api.ActeRepo.class).create(cnx);
                                return acteRepo.findById(intervention.getActeId());
                            });
                        if (acte != null) {
                            acteLibelle = acte.getLibelle() != null ? acte.getLibelle() : "Acte ID: " + intervention.getActeId();
                        }
                    } catch (Exception ex) {
                        acteLibelle = "Acte ID: " + intervention.getActeId();
                    }
                }
                
                modelInterventions.addRow(new Object[]{
                    intervention.getId(),
                    acteLibelle,
                    intervention.getPrixPatient() != null ? String.format("%.2f", intervention.getPrixPatient()) : "—",
                    intervention.getNumDent() != null ? intervention.getNumDent() : "—",
                    intervention.getDateCreation() != null ? intervention.getDateCreation().toString() : "—"
                });
            }
        } catch (Exception e) {
            // Ignorer silencieusement les erreurs
        }
    }

    private void loadOrdonnances() {
        if (currentDossier == null) return;
        
        try {
            List<ma.emsi.entities.modules.dossierMedical.Ordonnance> ordonnances = 
                ordonnanceService.findByDossierId(currentDossier.getId());
            modelOrdonnances.setRowCount(0);
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            for (ma.emsi.entities.modules.dossierMedical.Ordonnance o : ordonnances) {
                String medecinName = o.getMedecin() != null ? 
                    (o.getMedecin().getNom() + " " + o.getMedecin().getPrenom()) : "—";
                int prescriptionsCount = o.getPrescriptions() != null ? o.getPrescriptions().size() : 0;
                
                modelOrdonnances.addRow(new Object[]{
                    o.getId(),
                    o.getDate() != null ? o.getDate().format(formatter) : "—",
                    medecinName,
                    prescriptionsCount
                });
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement des ordonnances: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadCertificats() {
        if (currentDossier == null) return;
        
        try {
            List<ma.emsi.entities.modules.dossierMedical.Certificat> certificats = 
                Transaction.initTransaction(cnx -> {
                    CertificatRepoImpl repo = new CertificatRepoImpl();
                    repo.setConnection(cnx);
                    return repo.findByDossierId(currentDossier.getId());
                });
            
            modelCertificats.setRowCount(0);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            
            for (ma.emsi.entities.modules.dossierMedical.Certificat c : certificats) {
                String medecinName = c.getMedecin() != null ? 
                    (c.getMedecin().getNom() + " " + c.getMedecin().getPrenom()) : "—";
                
                modelCertificats.addRow(new Object[]{
                    c.getId(),
                    c.getDateDebut() != null ? c.getDateDebut().format(formatter) : "—",
                    c.getDuree() != null ? c.getDuree() + " jours" : "—",
                    medecinName
                });
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement des certificats: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadFinancier() {
        if (currentDossier == null) return;
        
        try {
            // Charger situation financière depuis la base de données
            ma.emsi.entities.modules.dossierMedical.SituationFinanciere situation = 
                situationFinanciereService.findByDossierId(currentDossier.getId());
            
            if (situation != null) {
                // Mettre à jour currentDossier avec la situation financière chargée
                currentDossier.setSituationFinanciere(situation);
                
                // Mettre à jour le total
                double totalActes = situation.getTotaleDesActes() != null ? situation.getTotaleDesActes() : 0.0;
                
                if (lblTotal != null) lblTotal.setText(String.format("%.2f MAD", totalActes));
                
                // Charger factures depuis la base de données
                List<ma.emsi.entities.modules.dossierMedical.Facture> factures = 
                    factureService.findBySituationId(situation.getId());
                
                modelFactures.setRowCount(0);
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                
                for (ma.emsi.entities.modules.dossierMedical.Facture f : factures) {
                    modelFactures.addRow(new Object[]{
                        f.getId(),
                        f.getDateFacture() != null ? f.getDateFacture().format(formatter) : "—",
                        f.getTotaleFacture() != null ? String.format("%.2f MAD", f.getTotaleFacture()) : "0.00 MAD",
                        f.getTotalePaye() != null ? String.format("%.2f MAD", f.getTotalePaye()) : "0.00 MAD",
                        f.getReste() != null ? String.format("%.2f MAD", f.getReste()) : "0.00 MAD",
                        f.getStatut() != null ? f.getStatut().name() : "—"
                    });
                }
            } else {
                // Aucune situation financière trouvée, réinitialiser le total
                if (lblTotal != null) lblTotal.setText("0.00 MAD");
                modelFactures.setRowCount(0);
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement des données financières: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void onNewConsultation() {
        if (currentDossier == null) {
            Alert.warning(this, "Veuillez d'abord charger un dossier médical.");
            return;
        }
        
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Nouvelle Consultation", 
            Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        
        // Load medecins for dropdown
        JComboBox<MedecinOption> cbMedecin = new JComboBox<>();
        cbMedecin.setPreferredSize(new Dimension(350, 42));
        cbMedecin.setFont(DesignSystem.FONT_PRIMARY);
        try {
            List<Medecin> medecins = Transaction.initTransaction(c -> {
                MedecinRepo medecinRepo = ApplicationContext.getRepoFactory(MedecinRepo.class).create(c);
                return medecinRepo.findAllOrderByNom();
            });
            for (Medecin m : medecins) {
                String label = "Dr " + (m.getNom() != null ? m.getNom() : "") + " " + 
                              (m.getPrenom() != null ? m.getPrenom() : "") + 
                              " (ID: " + m.getId() + ")";
                cbMedecin.addItem(new MedecinOption(m.getId(), label.trim()));
            }
        } catch (Exception ex) {
            Alert.error(dialog, "Erreur lors du chargement des médecins: " + ex.getMessage());
        }
        
        JSpinner spDate = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spDate, "dd/MM/yyyy");
        spDate.setEditor(dateEditor);
        spDate.setValue(java.util.Calendar.getInstance().getTime());
        
        CustomEnumComboBox<StatutConsultation> cbStatut = 
            new CustomEnumComboBox<>(StatutConsultation.class, "— Statut —");
        cbStatut.setPreferredFieldSize(350, 42);
        
        CustomTextField tfObservations = new CustomTextField("Observations");
        tfObservations.setPreferredSize(new Dimension(350, 100));
        
        int row = 0;
        row = addFormRow(content, gc, row, "Médecin *", cbMedecin);
        row = addFormRow(content, gc, row, "Date", spDate);
        row = addFormRow(content, gc, row, "Statut", cbStatut);
        row = addFormRow(content, gc, row, "Observations", tfObservations);
        
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        footer.setBackground(Color.WHITE);
        
        JButton btSave = createStyledButton("Enregistrer", DesignSystem.SUCCESS_GREEN, null);
        btSave.setPreferredSize(new Dimension(120, 32));
        btSave.addActionListener(e -> {
            try {
                // Convertir la date depuis le spinner
                java.util.Date dateValue = (java.util.Date) spDate.getValue();
                LocalDate date = dateValue.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();
                
                MedecinOption selectedMedecin = (MedecinOption) cbMedecin.getSelectedItem();
                if (selectedMedecin == null) {
                    Alert.warning(dialog, "Veuillez sélectionner un médecin.");
                    return;
                }
                
                CreateConsultationRequest request = new CreateConsultationRequest(
                    currentDossier.getId(),
                    selectedMedecin.id,
                    date,
                    cbStatut.getSelectedEnum(),
                    tfObservations.getText().trim()
                );
                
                controller.onCreateConsultation(request);
                Alert.success(this, "Consultation créée avec succès.");
                dialog.dispose();
                loadConsultations();
            } catch (Exception ex) {
                Alert.error(dialog, "Erreur: " + ex.getMessage());
            }
        });
        
        JButton btCancel = createStyledButton("Annuler", DesignSystem.TEXT_SECONDARY, ev -> dialog.dispose());
        btCancel.setPreferredSize(new Dimension(100, 32));
        
        footer.add(btSave);
        footer.add(btCancel);
        
        dialog.add(content, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void onAddIntervention() {
        int row = tableConsultations.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner une consultation.");
            return;
        }
        
        Long consultationId = convertToLong(modelConsultations.getValueAt(row, 0));
        onAddIntervention(consultationId);
    }
    
    private void onAddIntervention(Long consultationId) {
        if (consultationId == null) {
            Alert.warning(this, "ID de consultation invalide.");
            return;
        }
        
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Ajouter Intervention", 
            Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        
        // Charger tous les actes disponibles
        java.util.List<ma.emsi.entities.modules.dossierMedical.Acte> actes = new java.util.ArrayList<>();
        try (java.sql.Connection cnx = SessionFactory.getInstance().getConnection()) {
            ma.emsi.repository.api.ActeRepo acteRepo = ma.emsi.config.ApplicationContext.getRepoFactory(ma.emsi.repository.api.ActeRepo.class).create(cnx);
            actes = acteRepo.findAll();
        } catch (Exception ex) {
            Alert.error(this, "Erreur lors du chargement des actes: " + ex.getMessage());
            return;
        }
        
        if (actes.isEmpty()) {
            Alert.warning(this, "Aucun acte disponible dans la base de données. Veuillez créer des actes d'abord.");
            return;
        }
        
        // Créer un ComboBox avec les actes (affichage: "ID - Libellé")
        JComboBox<ma.emsi.entities.modules.dossierMedical.Acte> comboActe = new JComboBox<>();
        comboActe.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    javax.swing.JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ma.emsi.entities.modules.dossierMedical.Acte) {
                    ma.emsi.entities.modules.dossierMedical.Acte acte = (ma.emsi.entities.modules.dossierMedical.Acte) value;
                    String display = String.format("%d - %s", acte.getId(), 
                        acte.getLibelle() != null ? acte.getLibelle() : "Sans libellé");
                    if (acte.getCategorie() != null && !acte.getCategorie().isEmpty()) {
                        display += " (" + acte.getCategorie() + ")";
                    }
                    setText(display);
                }
                return this;
            }
        });
        
        for (ma.emsi.entities.modules.dossierMedical.Acte acte : actes) {
            comboActe.addItem(acte);
        }
        comboActe.setPreferredSize(new Dimension(350, 42));
        
        NumericField tfPrix = new NumericField("Prix");
        tfPrix.setPreferredSize(new Dimension(350, 48));
        JSpinner spNumDent = new JSpinner(new SpinnerNumberModel(1, 1, 32, 1));
        
        // Pré-remplir le prix avec le prix de base de l'acte sélectionné
        comboActe.addActionListener(e -> {
            ma.emsi.entities.modules.dossierMedical.Acte selectedActe = (ma.emsi.entities.modules.dossierMedical.Acte) comboActe.getSelectedItem();
            if (selectedActe != null && selectedActe.getPrixBase() != null) {
                tfPrix.setText(String.valueOf(selectedActe.getPrixBase()));
            }
        });
        
        int rowForm = 0;
        rowForm = addFormRow(content, gc, rowForm, "Acte", comboActe);
        rowForm = addFormRow(content, gc, rowForm, "Prix Patient", tfPrix);
        rowForm = addFormRow(content, gc, rowForm, "Numéro Dent", spNumDent);
        
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        footer.setBackground(Color.WHITE);
        
        JButton btSave = createStyledButton("Enregistrer", DesignSystem.SUCCESS_GREEN, null);
        btSave.setPreferredSize(new Dimension(120, 32));
        btSave.addActionListener(e -> {
            try {
                ma.emsi.entities.modules.dossierMedical.Acte selectedActe = (ma.emsi.entities.modules.dossierMedical.Acte) comboActe.getSelectedItem();
                if (selectedActe == null) {
                    Alert.warning(dialog, "Veuillez sélectionner un acte.");
                    return;
                }
                
                String prixText = tfPrix.getText().trim();
                if (prixText.isEmpty()) {
                    Alert.warning(dialog, "Veuillez saisir un prix.");
                    return;
                }
                
                AddInterventionRequest request = new AddInterventionRequest(
                    consultationId,
                    selectedActe.getId(),
                    Double.parseDouble(prixText),
                    (Integer) spNumDent.getValue()
                );
                
                controller.onAddIntervention(request);
                Alert.success(this, "Intervention ajoutée avec succès.");
                dialog.dispose();
                loadConsultations();
                loadInterventionsForSelectedConsultation();
            } catch (NumberFormatException ex) {
                Alert.error(dialog, "Prix invalide. Veuillez saisir un nombre valide.");
            } catch (Exception ex) {
                Alert.error(dialog, "Erreur: " + ex.getMessage());
            }
        });
        
        JButton btCancel = createStyledButton("Annuler", DesignSystem.TEXT_SECONDARY, ev -> dialog.dispose());
        btCancel.setPreferredSize(new Dimension(100, 32));
        
        footer.add(btSave);
        footer.add(btCancel);
        
        dialog.add(content, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void onNewOrdonnance() {
        System.out.println("=== onNewOrdonnance() appelé ===");
        System.out.flush();
        
        if (currentDossier == null) {
            System.out.println("ERREUR: currentDossier est null");
            Alert.warning(this, "Veuillez charger un dossier médical d'abord.");
            return;
        }
        
        System.out.println("currentDossier.getId() = " + currentDossier.getId());
        System.out.println("ordonnanceService = " + ordonnanceService);
        
        if (ordonnanceService == null) {
            System.out.println("ERREUR: ordonnanceService est null!");
            Alert.error(this, "Erreur: Service d'ordonnance non initialisé. Veuillez redémarrer l'application.");
            return;
        }

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Nouvelle Ordonnance", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;

        JSpinner spDate = new JSpinner(new SpinnerDateModel());
        spDate.setValue(new java.util.Date());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spDate, "dd/MM/yyyy");
        spDate.setEditor(dateEditor);
        spDate.setPreferredSize(new Dimension(350, 42));

        int row = 0;
        row = addFormRow(content, gc, row, "Date", spDate);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        footer.setBackground(Color.WHITE);

        JButton btSave = createStyledButton("Enregistrer", DesignSystem.SUCCESS_GREEN, null);
        btSave.setPreferredSize(new Dimension(120, 32));
        btSave.addActionListener(e -> {
            try {
                // Vérifier que le dossier est chargé
                if (currentDossier == null || currentDossier.getId() == null) {
                    System.out.println("ERREUR: Aucun dossier médical chargé");
                    Alert.error(dialog, "Aucun dossier médical chargé.");
                    return;
                }
                
                System.out.println("Dossier ID: " + currentDossier.getId());
                
                // Vérifier que l'utilisateur connecté est un médecin ou utiliser un médecin par défaut
                Long medecinId = principal.id();
                
                // Si l'utilisateur n'est pas un médecin, essayer de trouver un médecin par défaut
                if (principal.rolePrincipal() != RoleType.MEDECIN) {
                    // Chercher le premier médecin disponible
                    try {
                        List<Medecin> medecins = Transaction.initTransaction(cnx -> {
                            MedecinRepo medecinRepo = ApplicationContext.getRepoFactory(MedecinRepo.class).create(cnx);
                            return medecinRepo.findAll();
                        });
                        if (!medecins.isEmpty()) {
                            medecinId = medecins.get(0).getId();
                        } else {
                            Alert.error(dialog, "Aucun médecin trouvé dans le système. Veuillez contacter l'administrateur.");
                            return;
                        }
                    } catch (Exception ex2) {
                        Alert.error(dialog, "Impossible de trouver un médecin: " + ex2.getMessage());
                        return;
                    }
                }
                
                java.util.Date dateValue = (java.util.Date) spDate.getValue();
                System.out.println("Date value: " + dateValue);
                LocalDate date = dateValue.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();
                System.out.println("LocalDate: " + date);

                ma.emsi.entities.modules.dossierMedical.Ordonnance ordonnance = new ma.emsi.entities.modules.dossierMedical.Ordonnance();
                ordonnance.setDate(date);
                System.out.println("Ordonnance créée avec date: " + ordonnance.getDate());

                System.out.println("Appel de ordonnanceService.createOrdonnance...");
                System.out.println("  - dossierId: " + currentDossier.getId());
                System.out.println("  - medecinId: " + medecinId);
                
                ordonnanceService.createOrdonnance(
                    currentDossier.getId(),
                    medecinId,
                    ordonnance
                );
                
                System.out.println("Ordonnance créée avec succès! ID: " + ordonnance.getId());

                // Fermer le dialogue d'abord
                dialog.dispose();
                
                // Rafraîchir la liste des ordonnances
                SwingUtilities.invokeLater(() -> {
                    loadOrdonnances();
                    Alert.success(this, "Ordonnance créée avec succès.");
                });
            } catch (Exception ex) {
                System.out.println("=== EXCEPTION LORS DE LA CRÉATION D'ORDONNANCE ===");
                ex.printStackTrace(); // Pour le débogage
                String errorMsg = ex.getMessage();
                if (errorMsg == null || errorMsg.isEmpty()) {
                    errorMsg = ex.getClass().getSimpleName() + ": " + ex.toString();
                }
                System.out.println("Message d'erreur: " + errorMsg);
                Alert.error(dialog, "Erreur lors de la création de l'ordonnance: " + errorMsg);
            }
        });

        JButton btCancel = createStyledButton("Annuler", DesignSystem.TEXT_SECONDARY, ev -> dialog.dispose());
        btCancel.setPreferredSize(new Dimension(100, 32));

        footer.add(btSave);
        footer.add(btCancel);

        dialog.add(content, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void onNewCertificat() {
        if (currentDossier == null) {
            Alert.warning(this, "Veuillez charger un dossier médical d'abord.");
            return;
        }

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Nouveau Certificat", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;

        JSpinner spDateDebut = new JSpinner(new SpinnerDateModel());
        spDateDebut.setValue(new java.util.Date());
        JSpinner.DateEditor dateDebutEditor = new JSpinner.DateEditor(spDateDebut, "dd/MM/yyyy");
        spDateDebut.setEditor(dateDebutEditor);
        spDateDebut.setPreferredSize(new Dimension(350, 42));

        JSpinner spDuree = new JSpinner(new SpinnerNumberModel(1, 1, 365, 1));
        spDuree.setPreferredSize(new Dimension(350, 42));

        CustomTextField tfNote = new CustomTextField("Note du médecin");
        tfNote.setPreferredSize(new Dimension(350, 42));

        int row = 0;
        row = addFormRow(content, gc, row, "Date Début", spDateDebut);
        row = addFormRow(content, gc, row, "Durée (jours)", spDuree);
        row = addFormRow(content, gc, row, "Note", tfNote);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        footer.setBackground(Color.WHITE);

        JButton btSave = createStyledButton("Enregistrer", DesignSystem.SUCCESS_GREEN, null);
        btSave.setPreferredSize(new Dimension(120, 32));
        btSave.addActionListener(e -> {
            try {
                java.util.Date dateDebutValue = (java.util.Date) spDateDebut.getValue();
                LocalDate dateDebut = dateDebutValue.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();

                Integer duree = (Integer) spDuree.getValue();
                LocalDate dateFin = dateDebut.plusDays(duree);

                // Déterminer le medecin_id : si l'utilisateur est médecin, utiliser son ID, sinon chercher un médecin par défaut
                Long medecinId = principal.id();
                if (principal.rolePrincipal() != RoleType.MEDECIN) {
                    // Si l'utilisateur n'est pas un médecin, chercher un médecin par défaut
                    try {
                        List<Medecin> medecins = Transaction.initTransaction(cnx -> {
                            MedecinRepo medecinRepo = ApplicationContext.getRepoFactory(MedecinRepo.class).create(cnx);
                            return medecinRepo.findAll();
                        });
                        if (!medecins.isEmpty()) {
                            medecinId = medecins.get(0).getId();
                        } else {
                            Alert.error(dialog, "Aucun médecin trouvé dans le système. Veuillez contacter l'administrateur.");
                            return;
                        }
                    } catch (Exception ex2) {
                        Alert.error(dialog, "Impossible de trouver un médecin: " + ex2.getMessage());
                        return;
                    }
                }

                ma.emsi.entities.modules.dossierMedical.Certificat certificat = new ma.emsi.entities.modules.dossierMedical.Certificat();
                certificat.setDateDebut(dateDebut);
                certificat.setDateFin(dateFin);
                certificat.setDuree(duree);
                certificat.setNoteMedecin(tfNote.getText().trim());
                certificat.setDossierMedical(currentDossier);
                certificat.setMedecin(new ma.emsi.entities.modules.users.Medecin());
                certificat.getMedecin().setId(medecinId);
                certificat.setCreePar(principal.login());
                certificat.setModifiePar(principal.login());

                try (java.sql.Connection cnx = SessionFactory.getInstance().getConnection()) {
                    CertificatRepoImpl repo = new CertificatRepoImpl();
                    repo.setConnection(cnx);
                    repo.create(certificat);
                }

                // Fermer le dialogue d'abord
                dialog.dispose();
                
                // Rafraîchir la liste des certificats
                SwingUtilities.invokeLater(() -> {
                    loadCertificats();
                    Alert.success(this, "Certificat créé avec succès.");
                });
            } catch (Exception ex) {
                Alert.error(dialog, "Erreur: " + ex.getMessage());
            }
        });

        JButton btCancel = createStyledButton("Annuler", DesignSystem.TEXT_SECONDARY, ev -> dialog.dispose());
        btCancel.setPreferredSize(new Dimension(100, 32));

        footer.add(btSave);
        footer.add(btCancel);

        dialog.add(content, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void onGenerateFacture() {
        if (currentDossier == null) {
            Alert.warning(this, "Veuillez charger un dossier médical d'abord.");
            return;
        }

        int row = tableConsultations.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner une consultation pour générer la facture.");
            return;
        }

        Long consultationId = convertToLong(modelConsultations.getValueAt(row, 0));
        
        if (!Alert.confirm(this, "Voulez-vous générer une facture pour cette consultation ?")) {
            return;
        }

        try {
            factureService.generateFromConsultation(consultationId);
            
            // Rafraîchir la liste des factures
            SwingUtilities.invokeLater(() -> {
                loadFinancier();
                Alert.success(this, "Facture générée avec succès.");
            });
        } catch (Exception e) {
            Alert.error(this, "Erreur lors de la génération de la facture: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private JButton createButton(String text, java.awt.event.ActionListener listener) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Optima", Font.BOLD, 14));
        btn.addActionListener(listener);
        return btn;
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

    private JButton createInterventionButton(Long consultationId) {
        JButton btn = new JButton("Ajouter");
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
        btn.addActionListener(e -> onAddIntervention(consultationId));
        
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
    
    // Button renderer for interventions table
    private class InterventionButtonRenderer extends JButton implements TableCellRenderer {
        public InterventionButtonRenderer() {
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
    
    // Button editor for interventions table
    private class InterventionButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private Long consultationId;
        private boolean isPushed;
        
        public InterventionButtonEditor(JCheckBox checkBox) {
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
                consultationId = convertToLong(table.getValueAt(row, 0));
            }
            isPushed = true;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                onAddIntervention(consultationId);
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

    private static final class PatientOption {
        final Long id;
        final String label;
        
        PatientOption(Long id, String label) {
            this.id = id;
            this.label = label;
        }
        
        @Override
        public String toString() {
            return label;
        }
    }
    
    // Helper class for medecin dropdown
    private static class MedecinOption {
        final Long id;
        final String label;
        MedecinOption(Long id, String label) {
            this.id = id;
            this.label = label;
        }
        @Override
        public String toString() {
            return label;
        }
    }
}
