package ma.emsi.mvc.ui.pages.otherPages;

import ma.emsi.config.ApplicationContext;
import ma.emsi.mvc.controllers.otherModules.api.FacturesController;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.dossierMedicalDtos.FactureDTO;
import ma.emsi.mvc.ui.palette.alert.Alert;
import ma.emsi.mvc.ui.palette.components.ModernButton;
import ma.emsi.mvc.ui.palette.components.ModernTable;
import ma.emsi.mvc.ui.palette.design.DesignSystem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Panel pour la consultation des factures (vue liste pour secrétaire).
 * Différent de CaissePanel qui gère les encaissements et paiements.
 */
public class FacturesPanel extends JPanel {

    private final FacturesController controller;
    private final UserPrincipal principal;
    
    private JTable tableFactures;
    private DefaultTableModel tableModel;

    public FacturesPanel(UserPrincipal principal) {
        this.principal = principal;
        this.controller = ApplicationContext.getBean(FacturesController.class);
        
        setLayout(new BorderLayout(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        setBackground(DesignSystem.BG_LIGHT);
        setBorder(new EmptyBorder(DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL));
        
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableWithControls(), BorderLayout.CENTER);
        
        loadAllFactures();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        
        JLabel title = new JLabel("Gestion des Factures");
        title.setFont(DesignSystem.FONT_TITLE_LARGE);
        title.setForeground(DesignSystem.TEXT_PRIMARY);
        
        header.add(title, BorderLayout.WEST);
        return header;
    }

    private JComponent buildTableWithControls() {
        JPanel container = new JPanel(new BorderLayout(0, 12));
        container.setOpaque(false);
        
        // Table
        String[] columns = {"ID", "Date", "Patient", "Total Facture", "Total Payé", "Reste", "Statut"};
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
        
        container.add(scrollPane, BorderLayout.CENTER);
        
        return container;
    }

    private void loadAllFactures() {
        try {
            List<FactureDTO> factures = controller.getAllFactures();
            tableModel.setRowCount(0);
            
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            
            for (FactureDTO f : factures) {
                BigDecimal totalFacture = f.totaleFacture() != null ? BigDecimal.valueOf(f.totaleFacture()) : BigDecimal.ZERO;
                BigDecimal totalPaye = f.totalePaye() != null ? BigDecimal.valueOf(f.totalePaye()) : BigDecimal.ZERO;
                BigDecimal reste = totalFacture.subtract(totalPaye);
                
                String statut = reste.compareTo(BigDecimal.ZERO) == 0 ? "Payée" : "En attente";
                
                tableModel.addRow(new Object[]{
                    f.id(),
                    f.dateFacture() != null ? f.dateFacture().format(dateFormatter) : "—",
                    f.patientNom() != null ? f.patientNom() : "—",
                    String.format("%.2f MAD", totalFacture),
                    String.format("%.2f MAD", totalPaye),
                    String.format("%.2f MAD", reste),
                    statut
                });
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement des factures: " + e.getMessage());
        }
    }

    private void onViewDetails() {
        int row = tableFactures.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner une facture.");
            return;
        }
        
        Long factureId = (Long) tableModel.getValueAt(row, 0);
        try {
            FactureDTO facture = controller.getFactureById(factureId);
            if (facture != null) {
                showFactureDetails(facture);
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur: " + e.getMessage());
        }
    }

    private void showFactureDetails(FactureDTO facture) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Détails de la Facture", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(DesignSystem.BG_WHITE);
        content.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(DesignSystem.SPACING_SM, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        
        int row = 0;
        row = addDetailRow(content, gc, row, "ID Facture:", String.valueOf(facture.id()));
        row = addDetailRow(content, gc, row, "Date:", facture.dateFacture() != null ? 
            facture.dateFacture().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "—");
        row = addDetailRow(content, gc, row, "Patient:", facture.patientNom() != null ? facture.patientNom() : "—");
        row = addDetailRow(content, gc, row, "Total Facture:", 
            facture.totaleFacture() != null ? String.format("%.2f MAD", facture.totaleFacture()) : "—");
        row = addDetailRow(content, gc, row, "Total Payé:", 
            facture.totalePaye() != null ? String.format("%.2f MAD", facture.totalePaye()) : "—");
        BigDecimal reste = (facture.totaleFacture() != null ? BigDecimal.valueOf(facture.totaleFacture()) : BigDecimal.ZERO)
            .subtract(facture.totalePaye() != null ? BigDecimal.valueOf(facture.totalePaye()) : BigDecimal.ZERO);
        row = addDetailRow(content, gc, row, "Reste à payer:", String.format("%.2f MAD", reste));
        
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM));
        footer.setBackground(DesignSystem.BG_WHITE);
        
        ModernButton btClose = new ModernButton("✕ Fermer", DesignSystem.TEXT_SECONDARY);
        btClose.setPreferredSize(new Dimension(140, 45));
        btClose.addActionListener(ev -> dialog.dispose());
        
        footer.add(btClose);
        
        dialog.add(content, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setSize(450, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private int addDetailRow(JPanel form, GridBagConstraints gc, int row, String label, String value) {
        gc.gridy = row;
        gc.gridx = 0;
        gc.weightx = 0;
        
        JLabel lbl = new JLabel(label);
        lbl.setFont(DesignSystem.FONT_BOLD);
        lbl.setForeground(DesignSystem.TEXT_PRIMARY);
        form.add(lbl, gc);
        
        gc.gridx = 1;
        gc.weightx = 1;
        JLabel val = new JLabel(value);
        val.setFont(DesignSystem.FONT_PRIMARY);
        val.setForeground(DesignSystem.TEXT_SECONDARY);
        form.add(val, gc);
        
        return row + 1;
    }
}

