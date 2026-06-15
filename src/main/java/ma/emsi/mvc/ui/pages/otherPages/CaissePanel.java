package ma.emsi.mvc.ui.pages.otherPages;

import ma.emsi.config.ApplicationContext;
import ma.emsi.mvc.controllers.otherModules.api.CaisseController;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.dossierMedicalDtos.FactureDTO;
import ma.emsi.mvc.ui.palette.alert.Alert;
import ma.emsi.mvc.ui.palette.components.ModernButton;
import ma.emsi.mvc.ui.palette.components.ModernTable;
import ma.emsi.mvc.ui.palette.design.DesignSystem;
import ma.emsi.mvc.ui.palette.fields.CustomTextField;
import ma.emsi.mvc.ui.palette.fields.NumericField;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CaissePanel extends JPanel {

    private final CaisseController controller;
    private final UserPrincipal principal;
    
    private JTable tableFactures;
    private DefaultTableModel tableModel;
    private JButton btRefresh, btPayer;

    public CaissePanel(UserPrincipal principal) {
        this.principal = principal;
        this.controller = ApplicationContext.getBean(CaisseController.class);
        
        setLayout(new BorderLayout(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        setBackground(DesignSystem.BG_LIGHT);
        setBorder(new EmptyBorder(DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL));
        
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableWithControls(), BorderLayout.CENTER);
        
        loadFacturesEnAttente();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        
        JLabel title = new JLabel("Gestion de la Caisse");
        title.setFont(DesignSystem.FONT_TITLE_LARGE);
        title.setForeground(DesignSystem.TEXT_PRIMARY);
        
        header.add(title, BorderLayout.WEST);
        
        return header;
    }


    private JComponent buildTableWithControls() {
        JPanel container = new JPanel(new BorderLayout(0, 12));
        container.setOpaque(false);
        
        // Top bar: Action buttons (right) - no search for this panel
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(0, 0, 0, 0));
        
        // Action buttons on right
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionPanel.setOpaque(false);
        
        btPayer = createStyledButton("Enregistrer Paiement", DesignSystem.SUCCESS_GREEN, e -> onPayer());
        btRefresh = createStyledButton("Actualiser", DesignSystem.TEXT_SECONDARY, e -> loadFacturesEnAttente());
        
        actionPanel.add(btPayer);
        actionPanel.add(btRefresh);
        
        topBar.add(actionPanel, BorderLayout.EAST);
        
        // Table
        String[] columns = {"ID", "Date", "Total Facture", "Total Payé", "Reste", "Statut"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableFactures = new ModernTable(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(tableFactures);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        
        container.add(topBar, BorderLayout.NORTH);
        container.add(scrollPane, BorderLayout.CENTER);
        
        return container;
    }


    private void loadFacturesEnAttente() {
        try {
            List<FactureDTO> factures = controller.getFacturesEnAttente();
            tableModel.setRowCount(0);
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            
            for (FactureDTO f : factures) {
                tableModel.addRow(new Object[]{
                    f.id(),
                    f.dateFacture() != null ? f.dateFacture().format(formatter) : "—",
                    f.totaleFacture() != null ? String.format("%.2f MAD", f.totaleFacture()) : "0.00 MAD",
                    f.totalePaye() != null ? String.format("%.2f MAD", f.totalePaye()) : "0.00 MAD",
                    f.reste() != null ? String.format("%.2f MAD", f.reste()) : "0.00 MAD",
                    f.statut() != null ? f.statut().name() : "—"
                });
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement des factures: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void onPayer() {
        int row = tableFactures.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner une facture à payer.");
            return;
        }
        
        Long factureId = (Long) tableModel.getValueAt(row, 0);
        Double reste = Double.parseDouble(((String) tableModel.getValueAt(row, 4)).replace(" MAD", "").trim());
        
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Enregistrer Paiement", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        
        NumericField tfMontant = new NumericField("Montant");
        tfMontant.setPreferredSize(new Dimension(350, 48));
        tfMontant.setText(String.valueOf(reste));
        
        JComboBox<String> cbModePaiement = new JComboBox<>(new String[]{"Espèces", "Chèque", "Carte"});
        cbModePaiement.setPreferredSize(new Dimension(350, 48));
        cbModePaiement.setFont(new Font("Optima", Font.PLAIN, 14));
        cbModePaiement.setBackground(Color.WHITE);
        cbModePaiement.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        cbModePaiement.setSelectedIndex(0); // Sélectionner "Espèces" par défaut
        
        int rowForm = 0;
        rowForm = addFormRow(content, gc, rowForm, "Montant", tfMontant);
        rowForm = addFormRow(content, gc, rowForm, "Mode de paiement", cbModePaiement);
        
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        footer.setBackground(Color.WHITE);
        
        JButton btSave = createStyledButton("Enregistrer", DesignSystem.SUCCESS_GREEN, null);
        btSave.setPreferredSize(new Dimension(120, 32));
        btSave.addActionListener(e -> {
            try {
                BigDecimal montant = new BigDecimal(tfMontant.getText().trim());
                String modePaiement = (String) cbModePaiement.getSelectedItem();
                
                if (modePaiement == null || modePaiement.isEmpty()) {
                    Alert.warning(dialog, "Le mode de paiement est obligatoire.");
                    return;
                }
                
                controller.enregistrerPaiement(factureId, montant, modePaiement, principal.login());
                
                // Fermer le dialogue d'abord
                dialog.dispose();
                
                // Rafraîchir la liste des factures de manière thread-safe
                SwingUtilities.invokeLater(() -> {
                    loadFacturesEnAttente();
                    Alert.success(this, "Paiement enregistré avec succès.");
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
}
