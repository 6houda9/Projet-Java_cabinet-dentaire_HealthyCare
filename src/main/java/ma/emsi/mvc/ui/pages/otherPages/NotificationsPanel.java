package ma.emsi.mvc.ui.pages.otherPages;

import ma.emsi.config.ApplicationContext;
import ma.emsi.entities.modules.users.Notification;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.ui.palette.alert.Alert;
import ma.emsi.mvc.ui.palette.components.ModernTable;
import ma.emsi.mvc.ui.palette.design.DesignSystem;
import ma.emsi.service.notificationService.api.NotificationService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class NotificationsPanel extends JPanel {

    private final UserPrincipal principal;
    private final NotificationService notificationService;
    
    private ModernTable tableNotifications;
    private DefaultTableModel tableModel;
    private List<Notification> notifications;

    public NotificationsPanel(UserPrincipal principal) {
        System.out.println("=== NotificationsPanel: NOUVELLE INSTANCE CREE ===");
        this.principal = principal;
        this.notificationService = ApplicationContext.getBean(NotificationService.class);
        
        setLayout(new BorderLayout(20, 20));
        setBackground(DesignSystem.BG_LIGHT);
        setBorder(new EmptyBorder(28, 28, 28, 28));
        setOpaque(true);
        
        JComponent header = buildHeader();
        JComponent table = buildTable();
        
        add(header, BorderLayout.NORTH);
        add(table, BorderLayout.CENTER);
        
        // Forcer la validation du layout
        revalidate();
        repaint();
        
        // Charger les notifications de manière asynchrone pour éviter de bloquer l'UI
        SwingUtilities.invokeLater(this::loadNotifications);
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        
        JLabel title = new JLabel("Notifications");
        title.setFont(DesignSystem.FONT_TITLE_LARGE);
        title.setForeground(DesignSystem.TEXT_PRIMARY);
        
        header.add(title, BorderLayout.WEST);
        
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

    private JComponent buildTable() {
        JPanel container = new JPanel(new BorderLayout(0, 12));
        container.setOpaque(false);
        
        // Top bar with buttons on the right
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(0, 0, 8, 0));
        
        // Action buttons on right
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionPanel.setOpaque(false);
        
        JButton btRefresh = createStyledButton("🔄 Actualiser", DesignSystem.TEXT_SECONDARY, e -> loadNotifications());
        JButton btMarkRead = createStyledButton("✓ Marquer comme lu", DesignSystem.PRIMARY_BLUE, e -> markSelectedAsRead());
        
        actionPanel.add(btRefresh);
        actionPanel.add(btMarkRead);
        
        topBar.add(actionPanel, BorderLayout.EAST);
        
        // Table
        String[] columns = {"Date", "Type", "Titre", "Message", "Statut"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableNotifications = new ModernTable(tableModel);
        
        // Colorer les lignes non lues
        tableNotifications.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (notifications != null && row < notifications.size()) {
                    Notification notif = notifications.get(row);
                    if (notif.getLu() == null || !notif.getLu()) {
                        c.setBackground(new Color(240, 248, 255)); // Bleu clair pour non lu
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                } else {
                    c.setBackground(Color.WHITE);
                }
                
                if (isSelected) {
                    c.setBackground(DesignSystem.withAlpha(DesignSystem.PRIMARY_BLUE, 0.2f));
                }
                
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(tableNotifications);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setViewportBorder(null);
        scrollPane.setOpaque(true);
        scrollPane.getViewport().setOpaque(true);
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        // Forcer la visibilité de la table
        tableNotifications.setVisible(true);
        tableNotifications.setShowGrid(true);
        tableNotifications.setFillsViewportHeight(true);
        tableNotifications.setOpaque(true);
        tableNotifications.setBackground(Color.WHITE);
        
        container.add(topBar, BorderLayout.NORTH);
        container.add(scrollPane, BorderLayout.CENTER);
        
        return container;
    }


    private void loadNotifications() {
        try {
            notifications = notificationService.findByUtilisateurId(principal.id());
            
            // Mettre à jour le tableau
            tableModel.setRowCount(0);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            
            for (Notification notif : notifications) {
                String dateStr = "—";
                if (notif.getDateCreation() != null) {
                    dateStr = notif.getDateCreation().atStartOfDay().format(formatter);
                } else if (notif.getDateDerniereModification() != null) {
                    dateStr = notif.getDateDerniereModification().format(formatter);
                }
                
                tableModel.addRow(new Object[]{
                    dateStr,
                    notif.getType() != null ? notif.getType() : "—",
                    notif.getTitre() != null ? notif.getTitre() : "—",
                    notif.getMessage() != null ? notif.getMessage() : "—",
                    (notif.getLu() != null && notif.getLu()) ? "Lu" : "Non lu"
                });
            }
            
            // Forcer la mise à jour de l'affichage
            tableNotifications.revalidate();
            tableNotifications.repaint();
            
            // S'assurer que la table est visible
            if (tableNotifications.getParent() != null) {
                tableNotifications.getParent().revalidate();
                tableNotifications.getParent().repaint();
            }
        } catch (Exception e) {
            String errorMsg = "Erreur lors du chargement des notifications";
            if (e.getCause() != null && e.getCause().getClass().getSimpleName().contains("CommunicationsException")) {
                errorMsg += ":\nLe serveur MySQL n'est pas accessible.\nVeuillez vérifier que MySQL est démarré.";
            } else {
                errorMsg += ": " + e.getMessage();
            }
            Alert.error(this, errorMsg);
            e.printStackTrace();
        }
    }

    private void markSelectedAsRead() {
        int row = tableNotifications.getSelectedRow();
        if (row < 0 || (notifications != null && row >= notifications.size())) {
            Alert.warning(this, "Veuillez sélectionner une notification.");
            return;
        }
        
        try {
            Notification notif = notifications.get(row);
            notificationService.marquerCommeLue(notif.getId());
            tableModel.setValueAt("Lu", row, 4);
            tableNotifications.repaint();
            loadNotifications(); // Recharger pour mettre à jour l'affichage
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du marquage de la notification: " + e.getMessage());
        }
    }

}
