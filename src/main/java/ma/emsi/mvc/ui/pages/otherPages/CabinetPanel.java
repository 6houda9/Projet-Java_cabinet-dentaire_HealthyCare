package ma.emsi.mvc.ui.pages.otherPages;

import ma.emsi.config.ApplicationContext;
import ma.emsi.entities.modules.cabinet.CabinetMedical;
import ma.emsi.entities.modules.cabinet.Charges;
import ma.emsi.entities.modules.cabinet.Revenues;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.ui.palette.alert.Alert;
import ma.emsi.mvc.ui.palette.components.ModernTable;
import ma.emsi.mvc.ui.palette.design.DesignSystem;
import ma.emsi.service.cabinetService.api.CabinetService;
import ma.emsi.service.profileService.api.ProfileService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CabinetPanel extends JPanel {

    private final UserPrincipal principal;
    private final CabinetService cabinetService;
    private final ProfileService profileService;
    
    private CabinetMedical currentCabinet;
    private JLabel lblNom, lblEmail, lblAdresse, lblTel1, lblTel2;
    private ModernTable tableCharges, tableRevenues;
    private DefaultTableModel modelCharges, modelRevenues;

    public CabinetPanel(UserPrincipal principal) {
        System.out.println("=== CabinetPanel: NOUVELLE INSTANCE CREE ===");
        this.principal = principal;
        this.cabinetService = ApplicationContext.getBean(CabinetService.class);
        this.profileService = ApplicationContext.getBean(ProfileService.class);
        
        setLayout(new BorderLayout(20, 20));
        setBackground(DesignSystem.BG_LIGHT);
        setBorder(new EmptyBorder(28, 28, 28, 28));
        setOpaque(true);
        
        JComponent header = buildHeader();
        JComponent body = buildBody();
        
        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        
        // Forcer la validation du layout
        revalidate();
        repaint();
        
        // Charger le cabinet de manière asynchrone pour éviter de bloquer l'UI
        SwingUtilities.invokeLater(this::loadCabinet);
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        
        JLabel title = new JLabel("Informations du Cabinet");
        title.setFont(DesignSystem.FONT_TITLE_LARGE);
        title.setForeground(DesignSystem.TEXT_PRIMARY);
        
        JButton btRefresh = createStyledButton("🔄 Actualiser", DesignSystem.TEXT_SECONDARY, e -> loadCabinet());
        btRefresh.setPreferredSize(new Dimension(140, 40));
        
        header.add(title, BorderLayout.WEST);
        header.add(btRefresh, BorderLayout.EAST);
        
        return header;
    }

    private JButton createStyledButton(String text, Color bgColor, java.awt.event.ActionListener listener) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Optima", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(listener);
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor.darker());
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor);
            }
        });
        
        return btn;
    }


    private JComponent buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        
        // Panel supérieur avec infos
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);
        
        // Informations du cabinet
        JPanel infoPanel = buildInfoPanel();
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        topPanel.add(infoPanel);
        
        body.add(topPanel, BorderLayout.NORTH);
        
        // Tables des charges et revenus - Deux tables côte à côte
        JPanel tablesContainer = new JPanel(new GridLayout(1, 2, 20, 0));
        tablesContainer.setOpaque(false);
        
        // Section Charges
        JPanel chargesSection = buildChargesSection();
        tablesContainer.add(chargesSection);
        
        // Section Revenus
        JPanel revenuesSection = buildRevenuesSection();
        tablesContainer.add(revenuesSection);
        
        body.add(tablesContainer, BorderLayout.CENTER);
        
        return body;
    }
    
    private JPanel buildChargesSection() {
        JPanel section = new JPanel(new BorderLayout(0, 12));
        section.setOpaque(false);
        
        // Header
        JLabel lblCharges = new JLabel("Charges");
        lblCharges.setFont(DesignSystem.FONT_TITLE_SMALL);
        lblCharges.setForeground(DesignSystem.TEXT_PRIMARY);
        lblCharges.setBorder(new EmptyBorder(0, 0, 8, 0));
        
        section.add(lblCharges, BorderLayout.NORTH);
        section.add(buildChargesPanel(), BorderLayout.CENTER);
        
        return section;
    }
    
    private JPanel buildRevenuesSection() {
        JPanel section = new JPanel(new BorderLayout(0, 12));
        section.setOpaque(false);
        
        // Header
        JLabel lblRevenues = new JLabel("Revenus");
        lblRevenues.setFont(DesignSystem.FONT_TITLE_SMALL);
        lblRevenues.setForeground(DesignSystem.TEXT_PRIMARY);
        lblRevenues.setBorder(new EmptyBorder(0, 0, 8, 0));
        
        section.add(lblRevenues, BorderLayout.NORTH);
        section.add(buildRevenuesPanel(), BorderLayout.CENTER);
        
        return section;
    }

    private JPanel buildInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(true);
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT, 1),
                "Informations Générales",
                0, 0,
                DesignSystem.FONT_BOLD,
                DesignSystem.TEXT_PRIMARY
            ),
            new EmptyBorder(10, 15, 15, 15)
        ));
        
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 10, 8, 10);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        gc.anchor = GridBagConstraints.WEST;
        
        lblNom = new JLabel("—");
        lblEmail = new JLabel("—");
        lblAdresse = new JLabel("—");
        lblTel1 = new JLabel("—");
        lblTel2 = new JLabel("—");
        
        int row = 0;
        row = addInfoRow(panel, gc, row, "Nom", lblNom);
        row = addInfoRow(panel, gc, row, "Email", lblEmail);
        row = addInfoRow(panel, gc, row, "Adresse", lblAdresse);
        row = addInfoRow(panel, gc, row, "Téléphone 1", lblTel1);
        row = addInfoRow(panel, gc, row, "Téléphone 2", lblTel2);
        
        return panel;
    }


    private JPanel buildChargesPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setOpaque(true);
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        String[] columns = {"ID", "Titre", "Description", "Montant", "Date"};
        modelCharges = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableCharges = new ModernTable(modelCharges);
        // Personnaliser l'en-tête pour les charges (rouge)
        tableCharges.getTableHeader().setBackground(DesignSystem.ERROR_RED);
        tableCharges.getTableHeader().setForeground(Color.WHITE);
        tableCharges.getTableHeader().setFont(DesignSystem.FONT_BOLD);
        tableCharges.getTableHeader().setPreferredSize(new Dimension(tableCharges.getTableHeader().getWidth(), 38));
        tableCharges.setSelectionBackground(DesignSystem.withAlpha(DesignSystem.ERROR_RED, 0.2f));
        tableCharges.setVisible(true);
        tableCharges.setShowGrid(true);
        tableCharges.setGridColor(new Color(220, 220, 220));
        tableCharges.setFillsViewportHeight(true);
        tableCharges.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tableCharges.setRowHeight(45);
        tableCharges.setOpaque(true);
        tableCharges.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(tableCharges);
        scrollPane.setBorder(BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT, 2));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setViewportBorder(null);
        scrollPane.setOpaque(true);
        scrollPane.getViewport().setOpaque(true);
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildRevenuesPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setOpaque(true);
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        String[] columns = {"ID", "Titre", "Description", "Montant", "Date"};
        modelRevenues = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableRevenues = new ModernTable(modelRevenues);
        // Personnaliser l'en-tête pour les revenus (vert)
        tableRevenues.getTableHeader().setBackground(DesignSystem.SUCCESS_GREEN);
        tableRevenues.getTableHeader().setForeground(Color.WHITE);
        tableRevenues.getTableHeader().setFont(DesignSystem.FONT_BOLD);
        tableRevenues.getTableHeader().setPreferredSize(new Dimension(tableRevenues.getTableHeader().getWidth(), 38));
        tableRevenues.setSelectionBackground(DesignSystem.withAlpha(DesignSystem.SUCCESS_GREEN, 0.2f));
        tableRevenues.setVisible(true);
        tableRevenues.setShowGrid(true);
        tableRevenues.setGridColor(new Color(220, 220, 220));
        tableRevenues.setFillsViewportHeight(true);
        tableRevenues.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tableRevenues.setRowHeight(45);
        tableRevenues.setOpaque(true);
        tableRevenues.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(tableRevenues);
        scrollPane.setBorder(BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT, 2));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setViewportBorder(null);
        scrollPane.setOpaque(true);
        scrollPane.getViewport().setOpaque(true);
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void loadCabinet() {
        try {
            // Récupérer le cabinetId depuis le profil
            var profile = profileService.loadByUserId(principal.id());
            if (profile == null || profile.cabinetId() == null) {
                Alert.warning(this, "Aucun cabinet associé à votre compte.");
                return;
            }
            
            // Charger le cabinet complet
            currentCabinet = cabinetService.loadCabinetComplete(profile.cabinetId());
            if (currentCabinet == null) {
                Alert.warning(this, "Cabinet introuvable.");
                return;
            }
            
            // Mettre à jour les informations
            lblNom.setText(currentCabinet.getNom() != null ? currentCabinet.getNom() : "—");
            lblEmail.setText(currentCabinet.getEmail() != null ? currentCabinet.getEmail() : "—");
            lblAdresse.setText(currentCabinet.getAdresse() != null ? currentCabinet.getAdresse() : "—");
            lblTel1.setText(currentCabinet.getTel1() != null ? currentCabinet.getTel1() : "—");
            lblTel2.setText(currentCabinet.getTel2() != null ? currentCabinet.getTel2() : "—");
            
            // Recharger toutes les charges et revenus depuis la base de données
            // Utiliser une période très large pour obtenir toutes les données
            LocalDateTime start = LocalDateTime.of(1970, 1, 1, 0, 0);
            LocalDateTime end = LocalDateTime.now().plusYears(100);
            
            List<Charges> allCharges = cabinetService.getChargesByPeriod(profile.cabinetId(), start, end);
            List<Revenues> allRevenues = cabinetService.getRevenuesByPeriod(profile.cabinetId(), start, end);
            
            // Mettre à jour currentCabinet avec les données rechargées
            if (currentCabinet != null) {
                currentCabinet.setCharges(allCharges);
                currentCabinet.setRevenues(allRevenues);
            }
            
            // Charger les charges
            loadCharges();
            
            // Charger les revenus
            loadRevenues();
            
        } catch (Exception e) {
            String errorMsg = "Erreur lors du chargement du cabinet";
            if (e.getCause() != null && e.getCause().getClass().getSimpleName().contains("CommunicationsException")) {
                errorMsg += ":\nLe serveur MySQL n'est pas accessible.\nVeuillez vérifier que MySQL est démarré.";
            } else {
                errorMsg += ": " + e.getMessage();
            }
            Alert.error(this, errorMsg);
            e.printStackTrace();
        }
    }

    private void loadCharges() {
        modelCharges.setRowCount(0);
        
        if (currentCabinet == null || currentCabinet.getCharges() == null || currentCabinet.getCharges().isEmpty()) {
            // Afficher un message si vide
            return;
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        for (Charges c : currentCabinet.getCharges()) {
            modelCharges.addRow(new Object[]{
                c.getId(),
                c.getTitre() != null ? c.getTitre() : "—",
                c.getDescription() != null ? c.getDescription() : "—",
                c.getMontant() != null ? String.format("%.2f MAD", c.getMontant()) : "0.00 MAD",
                c.getDate() != null ? c.getDate().format(formatter) : "—"
            });
        }
        
        // Forcer la mise à jour de l'affichage
        tableCharges.revalidate();
        tableCharges.repaint();
    }

    private void loadRevenues() {
        modelRevenues.setRowCount(0);
        
        if (currentCabinet == null || currentCabinet.getRevenues() == null || currentCabinet.getRevenues().isEmpty()) {
            // Afficher un message si vide
            return;
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        for (Revenues r : currentCabinet.getRevenues()) {
            modelRevenues.addRow(new Object[]{
                r.getId(),
                r.getTitre() != null ? r.getTitre() : "—",
                r.getDescription() != null ? r.getDescription() : "—",
                r.getMontant() != null ? String.format("%.2f MAD", r.getMontant()) : "0.00 MAD",
                r.getDate() != null ? r.getDate().format(formatter) : "—"
            });
        }
        
        // Forcer la mise à jour de l'affichage
        tableRevenues.revalidate();
        tableRevenues.repaint();
    }


    private int addInfoRow(JPanel panel, GridBagConstraints gc, int row, String label, JLabel value) {
        gc.gridy = row;
        gc.gridx = 0;
        gc.weightx = 0;
        
        JLabel lbl = new JLabel(label + ":");
        lbl.setFont(DesignSystem.FONT_BOLD);
        lbl.setForeground(DesignSystem.TEXT_PRIMARY);
        panel.add(lbl, gc);
        
        gc.gridx = 1;
        gc.weightx = 1;
        value.setFont(DesignSystem.FONT_PRIMARY);
        value.setForeground(DesignSystem.TEXT_SECONDARY);
        panel.add(value, gc);
        
        return row + 1;
    }
}
