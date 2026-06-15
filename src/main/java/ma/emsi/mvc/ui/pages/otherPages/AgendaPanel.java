package ma.emsi.mvc.ui.pages.otherPages;

import ma.emsi.config.ApplicationContext;
import ma.emsi.entities.modules.enums.RoleType;
import ma.emsi.entities.modules.enums.StatutRDV;
import ma.emsi.entities.modules.users.Medecin;
import ma.emsi.mvc.controllers.otherModules.api.AgendaController;
import ma.emsi.mvc.controllers.otherModules.api.PatientsController;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.agendaDtos.CreateRDVRequest;
import ma.emsi.mvc.dto.agendaDtos.RDVDTO;
import ma.emsi.mvc.dto.patientDtos.PatientDTO;
import ma.emsi.mvc.ui.palette.alert.Alert;
import ma.emsi.mvc.ui.palette.combos.CustomEnumComboBox;
import ma.emsi.mvc.ui.palette.components.ModernButton;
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
import java.util.Objects;

public class AgendaPanel extends JPanel {

    private final AgendaController controller;
    private final UserPrincipal principal;

    private final boolean isSecretaire;
    private Long selectedMedecinId;
    private JLabel lblMedecin;
    private JComboBox<MedecinOption> cbMedecin;
    
    private JTable tableRDV;
    private DefaultTableModel tableModel;
    private JButton btNew, btRefresh, btAnnuler;
    private JComboBox<PatientOption> cbPatient;
    private java.util.List<RDVDTO> currentRDVs = new java.util.ArrayList<>();
    
    // Helper class for patient dropdown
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

    private final PatientsController patientsController;
    
    public AgendaPanel(UserPrincipal principal) {
        this.principal = principal;
        this.controller = ApplicationContext.getBean(AgendaController.class);
        this.patientsController = ApplicationContext.getBean(PatientsController.class);
        this.isSecretaire = principal != null && principal.rolePrincipal() == RoleType.SECRETAIRE;
        
        setLayout(new BorderLayout(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        setBackground(DesignSystem.BG_LIGHT);
        setBorder(new EmptyBorder(DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL));
        
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableWithControls(), BorderLayout.CENTER);
        
        initSelectedMedecinAndLoad();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        
        JLabel title = new JLabel("Agenda Mensuel");
        title.setFont(DesignSystem.FONT_TITLE_LARGE);
        title.setForeground(DesignSystem.TEXT_PRIMARY);
        
        // Afficher le médecin (sélectionnable pour secrétaire)
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, DesignSystem.SPACING_SM, 0));
        right.setOpaque(false);

        lblMedecin = new JLabel();
        lblMedecin.setFont(DesignSystem.FONT_SUBTITLE);
        lblMedecin.setForeground(DesignSystem.TEXT_SECONDARY);

        if (isSecretaire) {
            cbMedecin = new JComboBox<>();
            cbMedecin.setPreferredSize(new Dimension(240, 32));
            cbMedecin.setFont(DesignSystem.FONT_PRIMARY);
            cbMedecin.addActionListener(e -> {
                MedecinOption opt = (MedecinOption) cbMedecin.getSelectedItem();
                if (opt != null && opt.id != null && !Objects.equals(selectedMedecinId, opt.id)) {
                    selectedMedecinId = opt.id;
                    lblMedecin.setText("👨‍⚕️ Médecin: " + opt.label);
                    loadRDVAVenir();
                }
            });

            right.add(lblMedecin);
            right.add(cbMedecin);
        } else {
            // Pour médecin: afficher le médecin connecté
            lblMedecin.setText("👨‍⚕️ Médecin: " + (principal != null ? principal.nom() : "—"));
            right.add(lblMedecin);
        }
        
        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        
        return header;
    }

    private JComponent buildTableWithControls() {
        JPanel container = new JPanel(new BorderLayout(0, 12));
        container.setOpaque(false);
        
        // Top bar: Action buttons (right)
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(0, 0, 0, 0));
        
        // Action buttons on right
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionPanel.setOpaque(false);
        
        btNew = createStyledButton("Nouveau RDV", DesignSystem.SUCCESS_GREEN, e -> onNew());
        btAnnuler = createStyledButton("Annuler RDV", DesignSystem.ERROR_RED, e -> onAnnuler());
        btRefresh = createStyledButton("Actualiser", DesignSystem.TEXT_SECONDARY, e -> loadRDVAVenir());
        
        actionPanel.add(btNew);
        actionPanel.add(btAnnuler);
        actionPanel.add(btRefresh);
        
        topBar.add(actionPanel, BorderLayout.EAST);
        
        // Table
        String[] columns = {"ID Patient", "Patient", "Date", "Heure", "Motif", "Statut"};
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

    private void loadRDVAVenir() {
        try {
            Long medecinId = resolveMedecinIdForAgenda();
            if (medecinId == null) {
                Alert.warning(this, "Impossible de récupérer l'ID du médecin.");
                return;
            }
            
            // Les statuts seront mis à jour automatiquement dans le service
            List<RDVDTO> rdvs = controller.getRDVAVenir(medecinId);
            currentRDVs.clear();
            currentRDVs.addAll(rdvs);
            tableModel.setRowCount(0);
            
            if (rdvs.isEmpty()) {
                // Afficher un message si aucun RDV
                System.out.println("Aucun RDV trouvé pour le médecin ID: " + medecinId);
                return;
            }
            
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
            
            for (RDVDTO r : rdvs) {
                String patientName = (r.getPatientNom() != null ? r.getPatientNom() : "") + 
                                    " " + (r.getPatientPrenom() != null ? r.getPatientPrenom() : "");
                tableModel.addRow(new Object[]{
                    r.getPatientId() != null ? r.getPatientId() : "—",
                    patientName.trim(),
                    r.getDate() != null ? r.getDate().format(dateFormatter) : "—",
                    r.getHeure() != null ? r.getHeure().format(timeFormatter) : "—",
                    r.getMotif() != null ? r.getMotif() : "—",
                    r.getStatut() != null ? r.getStatut().name() : "—"
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            Alert.error(this, "Erreur lors du chargement des RDV: " + e.getMessage());
        }
    }

    private void onNew() {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Nouveau RDV", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        
        // Load patients for dropdown
        cbPatient = new JComboBox<>();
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
        row = addFormRow(content, gc, row, "Date", spDate);
        row = addFormRow(content, gc, row, "Heure", spHeure);
        row = addFormRow(content, gc, row, "Motif", tfMotif);
        
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        footer.setBackground(DesignSystem.BG_WHITE);
        footer.setBorder(new EmptyBorder(DesignSystem.SPACING_MD, 0, 0, 0));
        
        JButton btSave = createStyledButton("Enregistrer", DesignSystem.SUCCESS_GREEN, null);
        btSave.setPreferredSize(new Dimension(120, 32));
        btSave.addActionListener(e -> {
            try {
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
                
                // Utiliser l'ID du médecin (sélectionné pour secrétaire / connecté pour médecin)
                Long medecinId = resolveMedecinIdForAgenda();
                if (medecinId == null) {
                    Alert.warning(dialog, "Impossible de récupérer l'ID du médecin.");
                    return;
                }
                
                // Get selected patient
                PatientOption selectedPatient = (PatientOption) cbPatient.getSelectedItem();
                if (selectedPatient == null) {
                    Alert.warning(dialog, "Veuillez sélectionner un patient.");
                    return;
                }
                Long patientId = selectedPatient.id;
                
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
                loadRDVAVenir();
            } catch (Exception ex) {
                Alert.error(dialog, "Erreur: " + ex.getMessage());
            }
        });
        
        JButton btCancel = createStyledButton("Annuler", DesignSystem.TEXT_SECONDARY, e -> dialog.dispose());
        btCancel.setPreferredSize(new Dimension(100, 32));
        
        footer.add(btSave);
        footer.add(btCancel);
        
        dialog.add(content, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void onAnnuler() {
        int row = tableRDV.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner un RDV à annuler.");
            return;
        }
        
        if (row >= currentRDVs.size()) {
            Alert.error(this, "Erreur: RDV non trouvé.");
            return;
        }
        
        Long rdvId = currentRDVs.get(row).getId();
        String raison = JOptionPane.showInputDialog(this, "Raison de l'annulation:");
        if (raison != null && !raison.trim().isEmpty()) {
            try {
                controller.annulerRDV(rdvId, raison);
                Alert.success(this, "RDV annulé avec succès.");
                loadRDVAVenir();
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
        lbl.setFont(new Font("Optima", Font.BOLD, 14));
        form.add(lbl, gc);
        
        gc.gridx = 1;
        gc.weightx = 1;
        form.add(field, gc);
        
        return row + 1;
    }

    private void initSelectedMedecinAndLoad() {
        if (!isSecretaire) {
            // médecin: id = principal.id
            selectedMedecinId = principal != null ? principal.id() : null;
            loadRDVAVenir();
            return;
        }

        try {
            List<Medecin> medecins = Transaction.initTransaction(c -> {
                StaffRepo staffRepo = ApplicationContext.getRepoFactory(StaffRepo.class).create(c);
                MedecinRepo medecinRepo = ApplicationContext.getRepoFactory(MedecinRepo.class).create(c);

                var staff = staffRepo.findById(principal.id());
                Long cabinetId = staff != null ? staff.getCabinetId() : null;

                List<Medecin> all = medecinRepo.findAllOrderByNom();
                if (cabinetId == null) return all;

                return all.stream()
                    .filter(m -> Objects.equals(m.getCabinetId(), cabinetId))
                    .toList();
            });

            cbMedecin.removeAllItems();
            if (medecins == null || medecins.isEmpty()) {
                lblMedecin.setText("👨‍⚕️ Médecin: —");
                selectedMedecinId = null;
                return;
            }

            for (Medecin m : medecins) {
                String label = "Dr " + safeFullName(m);
                cbMedecin.addItem(new MedecinOption(m.getId(), label));
            }

            // sélectionner le premier par défaut (dans seed.sql c’est Dr Wafae)
            cbMedecin.setSelectedIndex(0);
            MedecinOption opt = (MedecinOption) cbMedecin.getSelectedItem();
            selectedMedecinId = opt != null ? opt.id : null;
            lblMedecin.setText("👨‍⚕️ Médecin: " + (opt != null ? opt.label : "—"));

            loadRDVAVenir();
        } catch (Exception e) {
            Alert.error(this, "Erreur chargement médecins: " + e.getMessage());
            lblMedecin.setText("👨‍⚕️ Médecin: —");
        }
    }

    private Long resolveMedecinIdForAgenda() {
        if (isSecretaire) return selectedMedecinId;
        return principal != null ? principal.id() : null;
    }

    private String safeFullName(Medecin m) {
        if (m == null) return "—";
        String nom = m.getNom() != null ? m.getNom() : "";
        String prenom = m.getPrenom() != null ? m.getPrenom() : "";
        String full = (prenom + " " + nom).trim();
        return full.isEmpty() ? "—" : full;
    }

    private static final class MedecinOption {
        final Long id;
        final String label;
        MedecinOption(Long id, String label) {
            this.id = id;
            this.label = label;
        }
        @Override
        public String toString() {
            return label != null ? label : "—";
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
