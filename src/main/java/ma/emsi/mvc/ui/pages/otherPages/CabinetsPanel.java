package ma.emsi.mvc.ui.pages.otherPages;

import ma.emsi.config.ApplicationContext;
import ma.emsi.entities.modules.cabinet.CabinetMedical;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.ui.palette.alert.Alert;
import ma.emsi.mvc.ui.palette.fields.CustomTextField;
import ma.emsi.service.cabinetService.api.CabinetService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CabinetsPanel extends JPanel {

    private final UserPrincipal principal;
    private final CabinetService cabinetService;
    
    private JTable tableCabinets;
    private DefaultTableModel tableModel;
    private JButton btNew, btEdit, btDelete, btRefresh;
    private CabinetMedical currentCabinet;

    // Palette de couleurs moderne
    private static final Color PRIMARY_BLUE = new Color(1, 135, 144); // #018790
    private static final Color SUCCESS_GREEN = new Color(46, 204, 113);
    private static final Color ERROR_RED = new Color(231, 76, 60);
    private static final Color BG_LIGHT = new Color(244, 244, 244); // #F4F4F4
    private static final Color TEXT_PRIMARY = new Color(33, 37, 41);
    private static final Color TEXT_SECONDARY = new Color(108, 117, 125);

    public CabinetsPanel(UserPrincipal principal) {
        this.principal = principal;
        this.cabinetService = ApplicationContext.getBean(CabinetService.class);
        
        setLayout(new BorderLayout(20, 20));
        setBackground(BG_LIGHT);
        setBorder(new EmptyBorder(28, 28, 28, 28));
        
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableWithControls(), BorderLayout.CENTER);
        
        loadCabinets();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        
        JLabel title = new JLabel("Gestion des Cabinets");
        title.setFont(new Font("Optima", Font.BOLD, 32));
        title.setForeground(TEXT_PRIMARY);
        
        header.add(title, BorderLayout.WEST);
        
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
        
        btNew = createStyledButton("Nouveau", SUCCESS_GREEN, e -> onNew());
        btEdit = createStyledButton("Modifier", PRIMARY_BLUE, e -> onEdit());
        btDelete = createStyledButton("Supprimer", ERROR_RED, e -> onDelete());
        btRefresh = createStyledButton("Actualiser", TEXT_SECONDARY, e -> loadCabinets());
        
        actionPanel.add(btNew);
        actionPanel.add(btEdit);
        actionPanel.add(btDelete);
        actionPanel.add(btRefresh);
        
        topBar.add(actionPanel, BorderLayout.EAST);
        
        // Table
        String[] columns = {"ID", "Nom", "Email", "Téléphone", "Adresse", "CIN"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableCabinets = new JTable(tableModel);
        tableCabinets.setFont(new Font("Optima", Font.PLAIN, 14));
        tableCabinets.setRowHeight(40);
        tableCabinets.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableCabinets.setSelectionBackground(new Color(PRIMARY_BLUE.getRed(), PRIMARY_BLUE.getGreen(), PRIMARY_BLUE.getBlue(), 30));
        tableCabinets.setGridColor(new Color(230, 230, 230));
        tableCabinets.getTableHeader().setFont(new Font("Optima", Font.BOLD, 15));
        tableCabinets.getTableHeader().setBackground(PRIMARY_BLUE);
        tableCabinets.getTableHeader().setForeground(Color.WHITE);
        tableCabinets.getTableHeader().setPreferredSize(new Dimension(tableCabinets.getTableHeader().getWidth(), 38));
        
        JScrollPane scrollPane = new JScrollPane(tableCabinets);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        
        container.add(topBar, BorderLayout.NORTH);
        container.add(scrollPane, BorderLayout.CENTER);
        
        return container;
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
        btn.setMaximumSize(new Dimension(110, 32));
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

    private void loadCabinets() {
        try {
            List<CabinetMedical> cabinets = cabinetService.findAllCabinets();
            tableModel.setRowCount(0);
            
            for (CabinetMedical c : cabinets) {
                tableModel.addRow(new Object[]{
                    c.getId(),
                    c.getNom() != null ? c.getNom() : "—",
                    c.getEmail() != null ? c.getEmail() : "—",
                    c.getTel1() != null ? c.getTel1() : "—",
                    c.getAdresse() != null ? c.getAdresse() : "—",
                    c.getCin() != null ? c.getCin() : "—"
                });
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement des cabinets: " + e.getMessage());
        }
    }

    private void onNew() {
        showCabinetDialog(null);
    }

    private void onEdit() {
        int row = tableCabinets.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner un cabinet à modifier.");
            return;
        }
        
        Long cabinetId = (Long) tableModel.getValueAt(row, 0);
        try {
            currentCabinet = cabinetService.loadCabinetComplete(cabinetId);
            
            if (currentCabinet != null) {
                showCabinetDialog(currentCabinet);
            } else {
                Alert.error(this, "Cabinet non trouvé.");
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur: " + e.getMessage());
        }
    }

    private void onDelete() {
        int row = tableCabinets.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner un cabinet à supprimer.");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Êtes-vous sûr de vouloir supprimer ce cabinet ?",
            "Confirmation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Long cabinetId = (Long) tableModel.getValueAt(row, 0);
                cabinetService.deleteCabinet(cabinetId);
                Alert.success(this, "Cabinet supprimé avec succès.");
                loadCabinets();
            } catch (Exception e) {
                Alert.error(this, "Erreur lors de la suppression: " + e.getMessage());
            }
        }
    }

    private void showCabinetDialog(CabinetMedical cabinet) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), 
            cabinet == null ? "Nouveau Cabinet" : "Modifier Cabinet", 
            Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(24, 24, 24, 24));
        
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(10, 10, 10, 10);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        
        CustomTextField tfNom = new CustomTextField("Nom du cabinet");
        CustomTextField tfEmail = new CustomTextField("Email");
        CustomTextField tfTel1 = new CustomTextField("Téléphone 1");
        CustomTextField tfTel2 = new CustomTextField("Téléphone 2");
        CustomTextField tfAdresse = new CustomTextField("Adresse");
        CustomTextField tfCin = new CustomTextField("CIN");
        CustomTextField tfSiteWeb = new CustomTextField("Site web");
        CustomTextField tfInstagram = new CustomTextField("Instagram");
        CustomTextField tfFacebook = new CustomTextField("Facebook");
        JTextArea taDescription = new JTextArea(3, 30);
        taDescription.setFont(new Font("Optima", Font.PLAIN, 14));
        taDescription.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            new EmptyBorder(8, 8, 8, 8)
        ));
        
        if (cabinet != null) {
            tfNom.setText(cabinet.getNom());
            tfEmail.setText(cabinet.getEmail());
            tfTel1.setText(cabinet.getTel1());
            tfTel2.setText(cabinet.getTel2());
            tfAdresse.setText(cabinet.getAdresse());
            tfCin.setText(cabinet.getCin());
            tfSiteWeb.setText(cabinet.getSiteWeb());
            tfInstagram.setText(cabinet.getInstagram());
            tfFacebook.setText(cabinet.getFacebook());
            taDescription.setText(cabinet.getDescription());
        }
        
        int row = 0;
        row = addFormRow(content, gc, row, "Nom *", tfNom);
        row = addFormRow(content, gc, row, "Email *", tfEmail);
        row = addFormRow(content, gc, row, "Téléphone 1", tfTel1);
        row = addFormRow(content, gc, row, "Téléphone 2", tfTel2);
        row = addFormRow(content, gc, row, "Adresse", tfAdresse);
        row = addFormRow(content, gc, row, "CIN", tfCin);
        row = addFormRow(content, gc, row, "Site web", tfSiteWeb);
        row = addFormRow(content, gc, row, "Instagram", tfInstagram);
        row = addFormRow(content, gc, row, "Facebook", tfFacebook);
        row = addFormRow(content, gc, row, "Description", new JScrollPane(taDescription));
        
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        footer.setBackground(Color.WHITE);
        
        JButton btSave = createStyledButton("Enregistrer", SUCCESS_GREEN, null);
        btSave.setPreferredSize(new Dimension(120, 32));
        btSave.addActionListener(e -> {
            try {
                String nom = tfNom.getText().trim();
                String email = tfEmail.getText().trim();
                
                if (nom.isEmpty() || email.isEmpty()) {
                    Alert.warning(dialog, "Le nom et l'email sont obligatoires.");
                    return;
                }
                
                CabinetMedical toSave = cabinet != null ? cabinet : CabinetMedical.builder().build();
                toSave.setNom(nom);
                toSave.setEmail(email);
                toSave.setTel1(tfTel1.getText().trim());
                toSave.setTel2(tfTel2.getText().trim());
                toSave.setAdresse(tfAdresse.getText().trim());
                toSave.setCin(tfCin.getText().trim());
                toSave.setSiteWeb(tfSiteWeb.getText().trim());
                toSave.setInstagram(tfInstagram.getText().trim());
                toSave.setFacebook(tfFacebook.getText().trim());
                toSave.setDescription(taDescription.getText().trim());
                
                cabinetService.saveCabinet(toSave);
                Alert.success(this, "Cabinet enregistré avec succès.");
                dialog.dispose();
                loadCabinets();
            } catch (Exception ex) {
                Alert.error(dialog, "Erreur: " + ex.getMessage());
            }
        });
        
        JButton btCancel = createStyledButton("Annuler", TEXT_SECONDARY, ev -> dialog.dispose());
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
        lbl.setForeground(TEXT_PRIMARY);
        form.add(lbl, gc);
        
        gc.gridx = 1;
        gc.weightx = 1;
        form.add(field, gc);
        
        return row + 1;
    }
}
