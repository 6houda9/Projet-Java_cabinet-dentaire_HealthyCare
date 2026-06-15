package ma.emsi.mvc.ui.pages.otherPages;

import ma.emsi.config.ApplicationContext;
import ma.emsi.entities.modules.enums.Privileges;
import ma.emsi.entities.modules.enums.RoleType;
import ma.emsi.entities.modules.users.Role;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.ui.palette.alert.Alert;
import ma.emsi.mvc.ui.palette.combos.CustomEnumComboBox;
import ma.emsi.mvc.ui.palette.components.ModernTable;
import ma.emsi.mvc.ui.palette.design.DesignSystem;
import ma.emsi.mvc.ui.palette.fields.CustomTextField;
import ma.emsi.repository.api.RoleRepo;
import ma.emsi.service.common.Transaction;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RolesPanel extends JPanel {

    private final UserPrincipal principal;
    
    private JTable tableRoles;
    private DefaultTableModel tableModel;
    private JButton btNew, btEdit, btDelete, btRefresh, btManagePrivileges;
    private Role currentRole;

    public RolesPanel(UserPrincipal principal) {
        this.principal = principal;
        
        setLayout(new BorderLayout(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        setBackground(DesignSystem.BG_LIGHT);
        setBorder(new EmptyBorder(DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL));
        
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTableWithControls(), BorderLayout.CENTER);
        
        loadRoles();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(DesignSystem.SPACING_MD, 0));
        header.setOpaque(false);
        
        JLabel title = new JLabel("Gestion des Rôles");
        title.setFont(DesignSystem.FONT_TITLE_LARGE);
        title.setForeground(DesignSystem.TEXT_PRIMARY);
        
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
        
        btNew = createStyledButton("Nouveau", DesignSystem.SUCCESS_GREEN, e -> onNew());
        btEdit = createStyledButton("Modifier", DesignSystem.PRIMARY_BLUE, e -> onEdit());
        btDelete = createStyledButton("Supprimer", DesignSystem.ERROR_RED, e -> onDelete());
        btManagePrivileges = createStyledButton("Gérer Privilèges", DesignSystem.PRIMARY_BLUE_LIGHT, e -> onManagePrivileges());
        btRefresh = createStyledButton("Actualiser", DesignSystem.TEXT_SECONDARY, e -> loadRoles());
        
        actionPanel.add(btNew);
        actionPanel.add(btEdit);
        actionPanel.add(btDelete);
        actionPanel.add(btManagePrivileges);
        actionPanel.add(btRefresh);
        
        topBar.add(actionPanel, BorderLayout.EAST);
        
        // Table
        String[] columns = {"ID", "Libellé", "Type", "Privilèges", "Date Création"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableRoles = new ModernTable(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(tableRoles);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        scrollPane.setBackground(DesignSystem.BG_WHITE);
        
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

    private void loadRoles() {
        try {
            List<Role> roles = Transaction.initTransaction((c) -> {
                RoleRepo repo = ApplicationContext.getRepoFactory(RoleRepo.class).create(c);
                List<Role> allRoles = repo.findAll();
                // Charger les privilèges pour chaque rôle
                for (Role role : allRoles) {
                    List<String> privileges = repo.getPrivileges(role.getId());
                    role.setPrivileges(privileges);
                }
                return allRoles;
            });
            
            tableModel.setRowCount(0);
            for (Role role : roles) {
                String privilegesStr = role.getPrivileges() != null && !role.getPrivileges().isEmpty() 
                    ? String.join(", ", role.getPrivileges()) 
                    : "Aucun";
                tableModel.addRow(new Object[]{
                    role.getId(),
                    role.getLibelle(),
                    role.getType() != null ? role.getType().name() : "—",
                    privilegesStr,
                    role.getDateCreation() != null ? role.getDateCreation().toString() : "—"
                });
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement des rôles: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void onNew() {
        showFormDialog("Nouveau Rôle", null);
    }

    private void onEdit() {
        int row = tableRoles.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner un rôle à modifier.");
            return;
        }
        
        Long roleId = (Long) tableModel.getValueAt(row, 0);
        try {
            currentRole = Transaction.initTransaction((c) -> {
                RoleRepo repo = ApplicationContext.getRepoFactory(RoleRepo.class).create(c);
                Role role = repo.findById(roleId);
                if (role != null) {
                    role.setPrivileges(repo.getPrivileges(role.getId()));
                }
                return role;
            });
            
            if (currentRole == null) {
                Alert.error(this, "Rôle non trouvé.");
                return;
            }
            showFormDialog("Modifier Rôle", currentRole);
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement: " + e.getMessage());
        }
    }

    private void onDelete() {
        int row = tableRoles.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner un rôle à supprimer.");
            return;
        }
        
        if (!Alert.confirm(this, "Êtes-vous sûr de vouloir supprimer ce rôle ?")) {
            return;
        }
        
        Long roleId = (Long) tableModel.getValueAt(row, 0);
        try {
            Transaction.initTransaction((c) -> {
                RoleRepo repo = ApplicationContext.getRepoFactory(RoleRepo.class).create(c);
                repo.deleteById(roleId);
                return null;
            });
            Alert.success(this, "Rôle supprimé avec succès.");
            loadRoles();
        } catch (Exception e) {
            Alert.error(this, "Erreur lors de la suppression: " + e.getMessage());
        }
    }

    private void onManagePrivileges() {
        int row = tableRoles.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner un rôle pour gérer ses privilèges.");
            return;
        }
        
        Long roleId = (Long) tableModel.getValueAt(row, 0);
        showPrivilegesDialog(roleId);
    }

    private void showFormDialog(String title, Role role) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT));
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(DesignSystem.BG_WHITE);
        content.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(DesignSystem.SPACING_SM, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        
        CustomTextField tfLibelle = new CustomTextField("Libellé du rôle");
        tfLibelle.setPreferredSize(new Dimension(350, 42));
        
        CustomEnumComboBox<RoleType> cbType = new CustomEnumComboBox<>(RoleType.class, "Type de rôle");
        cbType.setPreferredSize(new Dimension(350, 42));
        
        int row = 0;
        row = addFormRow(content, gc, row, "Libellé *", tfLibelle);
        row = addFormRow(content, gc, row, "Type *", cbType);
        
        if (role != null) {
            tfLibelle.setText(role.getLibelle() != null ? role.getLibelle() : "");
            cbType.setSelectedEnum(role.getType());
        }
        
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM));
        footer.setBackground(DesignSystem.BG_WHITE);
        
        JButton btSave = createStyledButton("Enregistrer", DesignSystem.SUCCESS_GREEN, null);
        btSave.setPreferredSize(new Dimension(120, 32));
        btSave.addActionListener(e -> {
            try {
                String libelle = tfLibelle.getText().trim();
                RoleType type = cbType.getSelectedEnum();
                
                if (libelle.isEmpty()) {
                    Alert.warning(dialog, "Le libellé est obligatoire.");
                    return;
                }
                if (type == null) {
                    Alert.warning(dialog, "Le type est obligatoire.");
                    return;
                }
                
                Role newRole = new Role();
                newRole.setLibelle(libelle);
                newRole.setType(type);
                newRole.setDateCreation(LocalDate.now());
                newRole.setCreePar(principal.login());
                newRole.setModifiePar(principal.login());
                
                Transaction.initTransaction((c) -> {
                    RoleRepo repo = ApplicationContext.getRepoFactory(RoleRepo.class).create(c);
                    if (role == null) {
                        repo.create(newRole);
                    } else {
                        newRole.setId(role.getId());
                        newRole.setDateCreation(role.getDateCreation());
                        repo.update(newRole);
                    }
                    return null;
                });
                
                Alert.success(this, role == null ? "Rôle créé avec succès." : "Rôle modifié avec succès.");
                dialog.dispose();
                loadRoles();
            } catch (Exception ex) {
                Alert.error(dialog, "Erreur: " + ex.getMessage());
            }
        });
        
        JButton btCancel = createStyledButton("Annuler", DesignSystem.TEXT_SECONDARY, null);
        btCancel.setPreferredSize(new Dimension(100, 32));
        btCancel.addActionListener(ev -> dialog.dispose());
        
        footer.add(btSave);
        footer.add(btCancel);
        
        dialog.add(content, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setSize(450, 250);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showPrivilegesDialog(Long roleId) {
        try {
            Role role = Transaction.initTransaction((c) -> {
                RoleRepo repo = ApplicationContext.getRepoFactory(RoleRepo.class).create(c);
                Role r = repo.findById(roleId);
                if (r != null) {
                    r.setPrivileges(repo.getPrivileges(r.getId()));
                }
                return r;
            });
            
            if (role == null) {
                Alert.error(this, "Rôle non trouvé.");
                return;
            }
            
            JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), 
                "Gérer les Privilèges - " + role.getLibelle(), Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setLayout(new BorderLayout());
            dialog.setSize(600, 500);
            dialog.setLocationRelativeTo(this);
            
            JPanel content = new JPanel(new BorderLayout());
            content.setBackground(DesignSystem.BG_WHITE);
            content.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
            
            // Liste de tous les privilèges disponibles depuis Privileges.java
            List<String> allPrivileges = new ArrayList<>();
            java.lang.reflect.Field[] fields = Privileges.class.getDeclaredFields();
            for (java.lang.reflect.Field field : fields) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) && 
                    java.lang.reflect.Modifier.isFinal(field.getModifiers()) &&
                    field.getType() == String.class) {
                    try {
                        String privilege = (String) field.get(null);
                        if (privilege != null && !privilege.isEmpty()) {
                            allPrivileges.add(privilege);
                        }
                    } catch (IllegalAccessException e) {
                        // Ignore
                    }
                }
            }
            
            // Liste des privilèges actuels du rôle
            List<String> currentPrivileges = role.getPrivileges() != null ? 
                new ArrayList<>(role.getPrivileges()) : new ArrayList<>();
            
            // Créer une liste avec cases à cocher
            JPanel privilegesPanel = new JPanel();
            privilegesPanel.setLayout(new BoxLayout(privilegesPanel, BoxLayout.Y_AXIS));
            privilegesPanel.setBackground(DesignSystem.BG_WHITE);
            
            java.util.Map<String, JCheckBox> checkBoxes = new java.util.HashMap<>();
            for (String privilege : allPrivileges) {
                JCheckBox cb = new JCheckBox(privilege);
                cb.setSelected(currentPrivileges.contains(privilege));
                cb.setFont(DesignSystem.FONT_PRIMARY);
                cb.setBackground(DesignSystem.BG_WHITE);
                checkBoxes.put(privilege, cb);
                privilegesPanel.add(cb);
            }
            
            JScrollPane scrollPane = new JScrollPane(privilegesPanel);
            content.add(scrollPane, BorderLayout.CENTER);
            
            JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM));
            footer.setBackground(DesignSystem.BG_WHITE);
            
            JButton btSave = createStyledButton("Enregistrer", DesignSystem.SUCCESS_GREEN, null);
            btSave.setPreferredSize(new Dimension(120, 32));
            btSave.addActionListener(e -> {
                try {
                    List<String> selectedPrivileges = new ArrayList<>();
                    for (java.util.Map.Entry<String, JCheckBox> entry : checkBoxes.entrySet()) {
                        if (entry.getValue().isSelected()) {
                            selectedPrivileges.add(entry.getKey());
                        }
                    }
                    
                    Transaction.initTransaction((c) -> {
                        RoleRepo repo = ApplicationContext.getRepoFactory(RoleRepo.class).create(c);
                        // Supprimer tous les privilèges existants
                        List<String> existing = repo.getPrivileges(roleId);
                        for (String priv : existing) {
                            repo.removePrivilege(roleId, priv);
                        }
                        // Ajouter les nouveaux privilèges sélectionnés
                        for (String priv : selectedPrivileges) {
                            repo.addPrivilege(roleId, priv);
                        }
                        return null;
                    });
                    
                    Alert.success(this, "Privilèges mis à jour avec succès.");
                    dialog.dispose();
                    loadRoles();
                } catch (Exception ex) {
                    Alert.error(dialog, "Erreur: " + ex.getMessage());
                }
            });
            
            JButton btCancel = createStyledButton("Annuler", DesignSystem.TEXT_SECONDARY, null);
            btCancel.setPreferredSize(new Dimension(100, 32));
            btCancel.addActionListener(ev -> dialog.dispose());
            
            footer.add(btSave);
            footer.add(btCancel);
            
            dialog.add(content, BorderLayout.CENTER);
            dialog.add(footer, BorderLayout.SOUTH);
            dialog.setVisible(true);
        } catch (Exception e) {
            Alert.error(this, "Erreur: " + e.getMessage());
        }
    }

    private int addFormRow(JPanel form, GridBagConstraints gc, int row, String label, JComponent field) {
        gc.gridy = row;
        gc.gridx = 0;
        gc.gridwidth = 1;
        gc.weightx = 0;
        
        JLabel l = new JLabel(label);
        l.setFont(DesignSystem.FONT_BOLD);
        l.setForeground(DesignSystem.TEXT_PRIMARY);
        form.add(l, gc);
        
        gc.gridx = 1;
        gc.weightx = 1;
        form.add(field, gc);
        
        return row + 1;
    }
}

