package ma.emsi.mvc.ui.pages.otherPages;

import ma.emsi.config.ApplicationContext;
import ma.emsi.entities.modules.enums.StatutRDV;
import ma.emsi.entities.modules.users.Medecin;
import ma.emsi.mvc.controllers.otherModules.api.PatientsController;
import ma.emsi.mvc.controllers.otherModules.api.RendezVousController;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.agendaDtos.CreateRDVRequest;
import ma.emsi.mvc.dto.agendaDtos.RDVDTO;
import ma.emsi.mvc.dto.patientDtos.PatientDTO;
import ma.emsi.mvc.ui.palette.alert.Alert;
import ma.emsi.mvc.ui.palette.combos.CustomEnumComboBox;
import ma.emsi.mvc.ui.palette.components.ModernTable;
import ma.emsi.mvc.ui.palette.design.DesignSystem;
import ma.emsi.mvc.ui.palette.fields.CustomTextField;
import ma.emsi.repository.api.MedecinRepo;
import ma.emsi.repository.api.StaffRepo;
import ma.emsi.service.common.Transaction;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Panel pour la gestion des rendez-vous (vue liste pour secrétaire).
 * Différent de AgendaPanel qui affiche l'agenda mensuel du médecin.
 */
public class RendezVousPanel extends JPanel {

    private final RendezVousController controller;
    private final UserPrincipal principal;
    private final PatientsController patientsController;
    
    private JTable tableRDV;
    private DefaultTableModel tableModel;
    private JButton btNew, btRefresh, btAnnuler;

    private CustomTextField tfSearch;
    
    // Helper classes for dropdown options
    private static class PatientOption {
        final Long id;
        final String label;
        PatientOption(Long id, String label) {
            this.id = id;
            this.label = label;
        }
        @Override
        public String toString() { return label; }
    }
    
    private static class MedecinOption {
        final Long id;
        final String label;
        MedecinOption(Long id, String label) {
            this.id = id;
            this.label = label;
        }
        @Override
        public String toString() { return label; }
    }

    public RendezVousPanel(UserPrincipal principal) {
        this.principal = principal;
        this.controller = ApplicationContext.getBean(RendezVousController.class);
        this.patientsController = ApplicationContext.getBean(PatientsController.class);
        
        setLayout(new BorderLayout(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        setBackground(DesignSystem.BG_LIGHT);
        setBorder(new EmptyBorder(DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL));
        
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableWithControls(), BorderLayout.CENTER);
        
        loadAllRDV();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        
        JLabel title = new JLabel("Gestion des Rendez-vous");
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
        
        tfSearch = new CustomTextField("Rechercher par patient ou médecin...");
        tfSearch.setPreferredSize(new Dimension(300, 42));
        
        JButton btSearch = createStyledButton("Rechercher", DesignSystem.PRIMARY_BLUE, e -> onSearch());
        btSearch.setPreferredSize(new Dimension(120, 32));
        
        searchPanel.add(tfSearch);
        searchPanel.add(btSearch);
        
        // Action buttons on right
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionPanel.setOpaque(false);
        
        btNew = createStyledButton("Nouveau RDV", DesignSystem.SUCCESS_GREEN, e -> onNew());
        btAnnuler = createStyledButton("Annuler RDV", DesignSystem.ERROR_RED, e -> onAnnuler());
        btRefresh = createStyledButton("Actualiser", DesignSystem.TEXT_SECONDARY, e -> loadAllRDV());
        
        actionPanel.add(btNew);
        actionPanel.add(btAnnuler);
        actionPanel.add(btRefresh);
        
        topBar.add(searchPanel, BorderLayout.WEST);
        topBar.add(actionPanel, BorderLayout.EAST);
        
        // Table
        String[] columns = {"ID", "Patient", "Médecin", "Date", "Heure", "Motif", "Statut"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableRDV = new ModernTable(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(tableRDV);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        scrollPane.setBackground(DesignSystem.BG_WHITE);
        
        container.add(topBar, BorderLayout.NORTH);
        container.add(scrollPane, BorderLayout.CENTER);
        
        return container;
    }

    private void onSearch() {
        String keyword = tfSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadAllRDV();
            return;
        }
        
        // Reload and filter - for now just reload all
        // In a real implementation, you'd filter on the backend
        loadAllRDV();
    }

    private void loadAllRDV() {
        try {
            List<RDVDTO> rdvs = controller.getAllRDV();
            tableModel.setRowCount(0);
            
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
            
            for (RDVDTO r : rdvs) {
                String patientName = (r.getPatientNom() != null ? r.getPatientNom() : "") + 
                                    " " + (r.getPatientPrenom() != null ? r.getPatientPrenom() : "");
                String medecinName = r.getMedecinNom() != null ? r.getMedecinNom() : "—";
                tableModel.addRow(new Object[]{
                    r.getId(),
                    patientName.trim(),
                    medecinName,
                    r.getDate() != null ? r.getDate().format(dateFormatter) : "—",
                    r.getHeure() != null ? r.getHeure().format(timeFormatter) : "—",
                    r.getMotif() != null ? r.getMotif() : "—",
                    r.getStatut() != null ? r.getStatut().name() : "—"
                });
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement des RDV: " + e.getMessage());
        }
    }

    private void onNew() {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Nouveau RDV", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(DesignSystem.BG_WHITE);
        content.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(DesignSystem.SPACING_SM, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        
        // Load patients for dropdown
        JComboBox<PatientOption> cbPatient = new JComboBox<>();
        cbPatient.setPreferredSize(new Dimension(350, 42));
        cbPatient.setFont(DesignSystem.FONT_PRIMARY);
        try {
            List<PatientDTO> patients = patientsController.findAllPatients(0, 1000);
            for (PatientDTO p : patients) {
                String label = (p.getNom() != null ? p.getNom() : "") + " " + 
                              (p.getPrenom() != null ? p.getPrenom() : "") + 
                              " (ID: " + p.getId() + ")";
                cbPatient.addItem(new PatientOption(p.getId(), label.trim()));
            }
        } catch (Exception ex) {
            Alert.error(dialog, "Erreur lors du chargement des patients: " + ex.getMessage());
        }
        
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
        
        CustomTextField tfMotif = new CustomTextField("Motif du rendez-vous");
        tfMotif.setPreferredSize(new Dimension(350, 42));
        
        // Date : initialiser à aujourd'hui
        JSpinner spDate = new JSpinner(new SpinnerDateModel());
        spDate.setValue(new java.util.Date());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spDate, "dd/MM/yyyy");
        spDate.setEditor(dateEditor);
        spDate.setPreferredSize(new Dimension(350, 42));
        
        // Heure : initialiser à 09:00
        JSpinner spHeure = new JSpinner(new SpinnerDateModel());
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.HOUR_OF_DAY, 9);
        cal.set(java.util.Calendar.MINUTE, 0);
        spHeure.setValue(cal.getTime());
        JSpinner.DateEditor heureEditor = new JSpinner.DateEditor(spHeure, "HH:mm");
        spHeure.setEditor(heureEditor);
        spHeure.setPreferredSize(new Dimension(350, 42));
        
        int row = 0;
        row = addFormRow(content, gc, row, "Patient *", cbPatient);
        row = addFormRow(content, gc, row, "Médecin *", cbMedecin);
        row = addFormRow(content, gc, row, "Date *", spDate);
        row = addFormRow(content, gc, row, "Heure *", spHeure);
        row = addFormRow(content, gc, row, "Motif", tfMotif);
        
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM));
        footer.setBackground(DesignSystem.BG_WHITE);
        
        JButton btSave = createStyledButton("Enregistrer", DesignSystem.SUCCESS_GREEN, null);
        btSave.setPreferredSize(new Dimension(120, 32));
        btSave.addActionListener(e -> {
            try {
                PatientOption selectedPatient = (PatientOption) cbPatient.getSelectedItem();
                MedecinOption selectedMedecin = (MedecinOption) cbMedecin.getSelectedItem();
                
                if (selectedPatient == null || selectedMedecin == null) {
                    Alert.warning(dialog, "Veuillez sélectionner un patient et un médecin.");
                    return;
                }
                
                Long patientId = selectedPatient.id;
                Long medecinId = selectedMedecin.id;
                
                // Convertir la date depuis le spinner
                java.util.Date dateValue = (java.util.Date) spDate.getValue();
                LocalDate date = dateValue.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();
                
                // Convertir l'heure depuis le spinner
                java.util.Date heureValue = (java.util.Date) spHeure.getValue();
                LocalTime heure = heureValue.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalTime();
                
                CreateRDVRequest request = CreateRDVRequest.builder()
                    .medecinId(medecinId)
                    .patientId(patientId)
                    .date(date)
                    .heure(heure)
                    .motif(tfMotif.getText().trim())
                    .creePar(principal.login())
                    .build();
                
                controller.planifierRDV(request);
                Alert.success(this, "RDV planifié avec succès.");
                dialog.dispose();
                loadAllRDV();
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
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void onAnnuler() {
        int row = tableRDV.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner un RDV à annuler.");
            return;
        }
        
        Long rdvId = (Long) tableModel.getValueAt(row, 0);
        String raison = JOptionPane.showInputDialog(this, "Raison de l'annulation:");
        if (raison != null && !raison.trim().isEmpty()) {
            try {
                controller.annulerRDV(rdvId, raison);
                Alert.success(this, "RDV annulé avec succès.");
                loadAllRDV();
            } catch (Exception e) {
                Alert.error(this, "Erreur: " + e.getMessage());
            }
        }
    }

    private int addFormRow(JPanel form, GridBagConstraints gc, int row, String label, JComponent field) {
        gc.gridy = row;
        gc.gridx = 0;
        gc.weightx = 0;
        
        JLabel lbl = new JLabel(label);
        lbl.setFont(DesignSystem.FONT_BOLD);
        lbl.setForeground(DesignSystem.TEXT_PRIMARY);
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
}

