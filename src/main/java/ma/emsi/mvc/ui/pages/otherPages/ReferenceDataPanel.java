package ma.emsi.mvc.ui.pages.otherPages;

import ma.emsi.config.ApplicationContext;
import ma.emsi.entities.modules.dossierMedical.Acte;
import ma.emsi.entities.modules.dossierMedical.Medicament;
import ma.emsi.entities.modules.enums.*;
import ma.emsi.entities.modules.patient.Antecedent;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.ui.palette.alert.Alert;
import ma.emsi.mvc.ui.palette.combos.CustomEnumComboBox;
import ma.emsi.mvc.ui.palette.components.ModernButton;
import ma.emsi.mvc.ui.palette.components.ModernTable;
import ma.emsi.mvc.ui.palette.design.DesignSystem;
import ma.emsi.mvc.ui.palette.fields.CustomTextField;
import ma.emsi.mvc.ui.palette.fields.NumericField;
import ma.emsi.repository.api.ActeRepo;
import ma.emsi.repository.api.AntecedentRepo;
import ma.emsi.repository.api.MedicamentRepo;
import ma.emsi.service.common.Transaction;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class ReferenceDataPanel extends JPanel {

    private final UserPrincipal principal;
    private JTabbedPane tabbedPane;

    public ReferenceDataPanel(UserPrincipal principal) {
        this.principal = principal;
        
        setLayout(new BorderLayout(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        setBackground(DesignSystem.BG_LIGHT);
        setBorder(new EmptyBorder(DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL));
        
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(DesignSystem.SPACING_MD, 0));
        header.setOpaque(false);
        
        JLabel title = new JLabel("Données Référentielles");
        title.setFont(DesignSystem.FONT_TITLE_LARGE);
        title.setForeground(DesignSystem.TEXT_PRIMARY);
        
        header.add(title, BorderLayout.WEST);
        return header;
    }

    private JComponent buildTabs() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(DesignSystem.FONT_BOLD);
        tabbedPane.setBackground(DesignSystem.BG_WHITE);
        
        // Onglet Assurances (enum, pas de CRUD)
        tabbedPane.addTab("🏥 Assurances", buildAssurancesPanel());
        
        // Onglet Actes
        tabbedPane.addTab("📋 Actes", buildActesPanel());
        
        // Onglet Médicaments
        tabbedPane.addTab("💊 Médicaments", buildMedicamentsPanel());
        
        // Onglet Antécédents
        tabbedPane.addTab("📝 Antécédents", buildAntecedentsPanel());
        
        return tabbedPane;
    }

    // ========== ONGLET ASSURANCES ==========
    
    private JPanel buildAssurancesPanel() {
        JPanel panel = new JPanel(new BorderLayout(DesignSystem.SPACING_MD, DesignSystem.SPACING_MD));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        JLabel info = new JLabel("<html><div style='text-align: center; padding: 20px;'>" +
                "<h3>Types d'Assurances Disponibles</h3>" +
                "<p>Les assurances sont définies comme des énumérations dans le système.</p>" +
                "<p><b>Types disponibles :</b></p>" +
                "<ul style='text-align: left; display: inline-block;'>" +
                "<li>CNOPS</li>" +
                "<li>CNSS</li>" +
                "<li>Autre</li>" +
                "<li>Aucune</li>" +
                "</ul></div></html>", JLabel.CENTER);
        info.setFont(DesignSystem.FONT_SUBTITLE);
        info.setForeground(DesignSystem.TEXT_SECONDARY);
        
        panel.add(info, BorderLayout.CENTER);
        return panel;
    }

    // ========== ONGLET ACTES ==========
    
    private JPanel buildActesPanel() {
        JPanel panel = new JPanel(new BorderLayout(DesignSystem.SPACING_MD, DesignSystem.SPACING_MD));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        String[] columns = {"ID", "Libellé", "Catégorie", "Prix Base (MAD)", "Date Création"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new ModernTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT));
        
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, DesignSystem.SPACING_SM, 0));
        toolbar.setOpaque(false);
        
        ModernButton btNew = new ModernButton("➕ Nouveau", DesignSystem.SUCCESS_GREEN);
        btNew.addActionListener(e -> showActeForm(null, model, table));
        ModernButton btEdit = new ModernButton("✏️ Modifier", DesignSystem.PRIMARY_BLUE);
        btEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                Alert.warning(this, "Veuillez sélectionner un acte.");
                return;
            }
            Long id = (Long) model.getValueAt(row, 0);
            loadAndEditActe(id, model, table);
        });
        ModernButton btDelete = new ModernButton("🗑️ Supprimer", DesignSystem.ERROR_RED);
        btDelete.addActionListener(e -> deleteActe(table, model));
        ModernButton btRefresh = new ModernButton("🔄 Actualiser", DesignSystem.TEXT_SECONDARY);
        btRefresh.addActionListener(e -> loadActes(model));
        
        toolbar.add(btNew);
        toolbar.add(btEdit);
        toolbar.add(btDelete);
        toolbar.add(btRefresh);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(toolbar, BorderLayout.SOUTH);
        
        loadActes(model);
        return panel;
    }

    private void loadActes(DefaultTableModel model) {
        try {
            List<Acte> actes = Transaction.initTransaction((c) -> {
                ActeRepo repo = ApplicationContext.getRepoFactory(ActeRepo.class).create(c);
                return repo.findAll();
            });
            
            model.setRowCount(0);
            for (Acte acte : actes) {
                model.addRow(new Object[]{
                    acte.getId(),
                    acte.getLibelle(),
                    acte.getCategorie() != null ? acte.getCategorie() : "—",
                    acte.getPrixBase() != null ? String.format("%.2f", acte.getPrixBase()) : "—",
                    acte.getDateCreation() != null ? acte.getDateCreation().toString() : "—"
                });
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement: " + e.getMessage());
        }
    }

    private void showActeForm(Acte acte, DefaultTableModel model, JTable table) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), 
            acte == null ? "Nouvel Acte" : "Modifier Acte", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(DesignSystem.BG_WHITE);
        content.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(DesignSystem.SPACING_SM, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        
        CustomTextField tfLibelle = new CustomTextField("Libellé");
        tfLibelle.setPreferredSize(new Dimension(350, 42));
        CustomTextField tfCategorie = new CustomTextField("Catégorie");
        tfCategorie.setPreferredSize(new Dimension(350, 42));
        NumericField tfPrixBase = new NumericField("Prix Base");
        tfPrixBase.setPreferredSize(new Dimension(350, 48));
        
        int row = 0;
        row = addFormRow(content, gc, row, "Libellé *", tfLibelle);
        row = addFormRow(content, gc, row, "Catégorie", tfCategorie);
        row = addFormRow(content, gc, row, "Prix Base", tfPrixBase);
        
        if (acte != null) {
            tfLibelle.setText(acte.getLibelle() != null ? acte.getLibelle() : "");
            tfCategorie.setText(acte.getCategorie() != null ? acte.getCategorie() : "");
            if (acte.getPrixBase() != null) {
                tfPrixBase.setText(String.valueOf(acte.getPrixBase()));
            }
        }
        
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM));
        footer.setBackground(DesignSystem.BG_WHITE);
        
        ModernButton btSave = new ModernButton("💾 Enregistrer", DesignSystem.SUCCESS_GREEN);
        btSave.setPreferredSize(new Dimension(160, 45));
        btSave.addActionListener(e -> {
            try {
                String libelle = tfLibelle.getText().trim();
                if (libelle.isEmpty()) {
                    Alert.warning(dialog, "Le libellé est obligatoire.");
                    return;
                }
                
                Acte newActe = new Acte();
                newActe.setLibelle(libelle);
                newActe.setCategorie(tfCategorie.getText().trim().isEmpty() ? null : tfCategorie.getText().trim());
                try {
                    String prixStr = tfPrixBase.getText().trim();
                    newActe.setPrixBase(prixStr.isEmpty() ? null : Double.parseDouble(prixStr));
                } catch (NumberFormatException ex) {
                    newActe.setPrixBase(null);
                }
                newActe.setDateCreation(LocalDate.now());
                newActe.setCreePar(principal.login());
                newActe.setModifiePar(principal.login());
                
                Transaction.initTransaction((c) -> {
                    ActeRepo repo = ApplicationContext.getRepoFactory(ActeRepo.class).create(c);
                    if (acte == null) {
                        repo.create(newActe);
                    } else {
                        newActe.setId(acte.getId());
                        newActe.setDateCreation(acte.getDateCreation());
                        repo.update(newActe);
                    }
                    return null;
                });
                
                Alert.success(this, acte == null ? "Acte créé avec succès." : "Acte modifié avec succès.");
                dialog.dispose();
                loadActes(model);
            } catch (Exception ex) {
                Alert.error(dialog, "Erreur: " + ex.getMessage());
            }
        });
        
        ModernButton btCancel = new ModernButton("✕ Annuler", DesignSystem.TEXT_SECONDARY);
        btCancel.setPreferredSize(new Dimension(140, 45));
        btCancel.addActionListener(ev -> dialog.dispose());
        
        footer.add(btSave);
        footer.add(btCancel);
        
        dialog.add(content, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setSize(450, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void loadAndEditActe(Long id, DefaultTableModel model, JTable table) {
        try {
            Acte acte = Transaction.initTransaction((c) -> {
                ActeRepo repo = ApplicationContext.getRepoFactory(ActeRepo.class).create(c);
                return repo.findById(id);
            });
            if (acte != null) {
                showActeForm(acte, model, table);
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur: " + e.getMessage());
        }
    }

    private void deleteActe(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner un acte.");
            return;
        }
        if (!Alert.confirm(this, "Êtes-vous sûr de vouloir supprimer cet acte ?")) {
            return;
        }
        Long id = (Long) model.getValueAt(row, 0);
        try {
            Transaction.initTransaction((c) -> {
                ActeRepo repo = ApplicationContext.getRepoFactory(ActeRepo.class).create(c);
                repo.deleteById(id);
                return null;
            });
            Alert.success(this, "Acte supprimé avec succès.");
            loadActes(model);
        } catch (Exception e) {
            Alert.error(this, "Erreur: " + e.getMessage());
        }
    }

    // ========== ONGLET MÉDICAMENTS ==========
    
    private JPanel buildMedicamentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(DesignSystem.SPACING_MD, DesignSystem.SPACING_MD));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        String[] columns = {"ID", "Nom", "Laboratoire", "Forme", "Prix Unitaire", "Remboursable"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new ModernTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT));
        
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, DesignSystem.SPACING_SM, 0));
        toolbar.setOpaque(false);
        
        ModernButton btNew = new ModernButton("➕ Nouveau", DesignSystem.SUCCESS_GREEN);
        btNew.addActionListener(e -> showMedicamentForm(null, model));
        ModernButton btEdit = new ModernButton("✏️ Modifier", DesignSystem.PRIMARY_BLUE);
        btEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                Alert.warning(this, "Veuillez sélectionner un médicament.");
                return;
            }
            Long id = (Long) model.getValueAt(row, 0);
            loadAndEditMedicament(id, model);
        });
        ModernButton btDelete = new ModernButton("🗑️ Supprimer", DesignSystem.ERROR_RED);
        btDelete.addActionListener(e -> deleteMedicament(table, model));
        ModernButton btRefresh = new ModernButton("🔄 Actualiser", DesignSystem.TEXT_SECONDARY);
        btRefresh.addActionListener(e -> loadMedicaments(model));
        
        toolbar.add(btNew);
        toolbar.add(btEdit);
        toolbar.add(btDelete);
        toolbar.add(btRefresh);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(toolbar, BorderLayout.SOUTH);
        
        loadMedicaments(model);
        return panel;
    }

    private void loadMedicaments(DefaultTableModel model) {
        try {
            List<Medicament> medicaments = Transaction.initTransaction((c) -> {
                MedicamentRepo repo = ApplicationContext.getRepoFactory(MedicamentRepo.class).create(c);
                return repo.findAll();
            });
            
            model.setRowCount(0);
            for (Medicament med : medicaments) {
                model.addRow(new Object[]{
                    med.getId(),
                    med.getNom(),
                    med.getLaboratoire() != null ? med.getLaboratoire() : "—",
                    med.getForme() != null ? med.getForme().name() : "—",
                    med.getPrixUnitaire() != null ? String.format("%.2f", med.getPrixUnitaire()) : "—",
                    med.isRemboursable() ? "Oui" : "Non"
                });
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement: " + e.getMessage());
        }
    }

    private void showMedicamentForm(Medicament medicament, DefaultTableModel model) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), 
            medicament == null ? "Nouveau Médicament" : "Modifier Médicament", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(DesignSystem.BG_WHITE);
        content.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(DesignSystem.SPACING_SM, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        
        CustomTextField tfNom = new CustomTextField("Nom");
        tfNom.setPreferredSize(new Dimension(350, 42));
        CustomTextField tfLaboratoire = new CustomTextField("Laboratoire");
        tfLaboratoire.setPreferredSize(new Dimension(350, 42));
        CustomTextField tfType = new CustomTextField("Type");
        tfType.setPreferredSize(new Dimension(350, 42));
        CustomEnumComboBox<FormeMedicament> cbForme = new CustomEnumComboBox<>(FormeMedicament.class, "Forme");
        cbForme.setPreferredSize(new Dimension(350, 42));
        NumericField tfPrix = new NumericField("Prix Unitaire");
        tfPrix.setPreferredSize(new Dimension(350, 48));
        JCheckBox cbRemboursable = new JCheckBox("Remboursable");
        cbRemboursable.setFont(DesignSystem.FONT_PRIMARY);
        JTextArea taDescription = new JTextArea(3, 30);
        taDescription.setFont(DesignSystem.FONT_PRIMARY);
        taDescription.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT),
            new EmptyBorder(8, 8, 8, 8)
        ));
        
        int row = 0;
        row = addFormRow(content, gc, row, "Nom *", tfNom);
        row = addFormRow(content, gc, row, "Laboratoire", tfLaboratoire);
        row = addFormRow(content, gc, row, "Type", tfType);
        row = addFormRow(content, gc, row, "Forme *", cbForme);
        row = addFormRow(content, gc, row, "Prix Unitaire", tfPrix);
        
        gc.gridy = row;
        gc.gridx = 0;
        gc.gridwidth = 2;
        content.add(cbRemboursable, gc);
        row++;
        
        gc.gridy = row;
        gc.gridwidth = 2;
        JLabel lblDesc = new JLabel("Description:");
        lblDesc.setFont(DesignSystem.FONT_BOLD);
        lblDesc.setForeground(DesignSystem.TEXT_PRIMARY);
        content.add(lblDesc, gc);
        row++;
        
        gc.gridy = row;
        content.add(new JScrollPane(taDescription), gc);
        
        if (medicament != null) {
            tfNom.setText(medicament.getNom() != null ? medicament.getNom() : "");
            tfLaboratoire.setText(medicament.getLaboratoire() != null ? medicament.getLaboratoire() : "");
            tfType.setText(medicament.getType() != null ? medicament.getType() : "");
            cbForme.setSelectedEnum(medicament.getForme());
            if (medicament.getPrixUnitaire() != null) {
                tfPrix.setText(String.valueOf(medicament.getPrixUnitaire()));
            }
            cbRemboursable.setSelected(medicament.isRemboursable());
            taDescription.setText(medicament.getDescription() != null ? medicament.getDescription() : "");
        }
        
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM));
        footer.setBackground(DesignSystem.BG_WHITE);
        
        ModernButton btSave = new ModernButton("💾 Enregistrer", DesignSystem.SUCCESS_GREEN);
        btSave.setPreferredSize(new Dimension(160, 45));
        btSave.addActionListener(e -> {
            try {
                String nom = tfNom.getText().trim();
                if (nom.isEmpty()) {
                    Alert.warning(dialog, "Le nom est obligatoire.");
                    return;
                }
                if (cbForme.getSelectedEnum() == null) {
                    Alert.warning(dialog, "La forme est obligatoire.");
                    return;
                }
                
                Medicament newMed = new Medicament();
                newMed.setNom(nom);
                newMed.setLaboratoire(tfLaboratoire.getText().trim().isEmpty() ? null : tfLaboratoire.getText().trim());
                newMed.setType(tfType.getText().trim().isEmpty() ? null : tfType.getText().trim());
                newMed.setForme(cbForme.getSelectedEnum());
                try {
                    String prixStr = tfPrix.getText().trim();
                    newMed.setPrixUnitaire(prixStr.isEmpty() ? null : Double.parseDouble(prixStr));
                } catch (NumberFormatException ex) {
                    newMed.setPrixUnitaire(null);
                }
                newMed.setRemboursable(cbRemboursable.isSelected());
                newMed.setDescription(taDescription.getText().trim().isEmpty() ? null : taDescription.getText().trim());
                newMed.setDateCreation(LocalDate.now());
                newMed.setCreePar(principal.login());
                newMed.setModifiePar(principal.login());
                
                Transaction.initTransaction((c) -> {
                    MedicamentRepo repo = ApplicationContext.getRepoFactory(MedicamentRepo.class).create(c);
                    if (medicament == null) {
                        repo.create(newMed);
                    } else {
                        newMed.setId(medicament.getId());
                        newMed.setDateCreation(medicament.getDateCreation());
                        repo.update(newMed);
                    }
                    return null;
                });
                
                Alert.success(this, medicament == null ? "Médicament créé avec succès." : "Médicament modifié avec succès.");
                dialog.dispose();
                loadMedicaments(model);
            } catch (Exception ex) {
                Alert.error(dialog, "Erreur: " + ex.getMessage());
            }
        });
        
        ModernButton btCancel = new ModernButton("✕ Annuler", DesignSystem.TEXT_SECONDARY);
        btCancel.setPreferredSize(new Dimension(140, 45));
        btCancel.addActionListener(ev -> dialog.dispose());
        
        footer.add(btSave);
        footer.add(btCancel);
        
        dialog.add(content, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setSize(500, 550);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void loadAndEditMedicament(Long id, DefaultTableModel model) {
        try {
            Medicament med = Transaction.initTransaction((c) -> {
                MedicamentRepo repo = ApplicationContext.getRepoFactory(MedicamentRepo.class).create(c);
                return repo.findById(id);
            });
            if (med != null) {
                showMedicamentForm(med, model);
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur: " + e.getMessage());
        }
    }

    private void deleteMedicament(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner un médicament.");
            return;
        }
        if (!Alert.confirm(this, "Êtes-vous sûr de vouloir supprimer ce médicament ?")) {
            return;
        }
        Long id = (Long) model.getValueAt(row, 0);
        try {
            Transaction.initTransaction((c) -> {
                MedicamentRepo repo = ApplicationContext.getRepoFactory(MedicamentRepo.class).create(c);
                repo.deleteById(id);
                return null;
            });
            Alert.success(this, "Médicament supprimé avec succès.");
            loadMedicaments(model);
        } catch (Exception e) {
            Alert.error(this, "Erreur: " + e.getMessage());
        }
    }

    // ========== ONGLET ANTÉCÉDENTS ==========
    
    private JPanel buildAntecedentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(DesignSystem.SPACING_MD, DesignSystem.SPACING_MD));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        String[] columns = {"ID", "Nom", "Catégorie", "Niveau Risque", "Date Création"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new ModernTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT));
        
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, DesignSystem.SPACING_SM, 0));
        toolbar.setOpaque(false);
        
        ModernButton btNew = new ModernButton("➕ Nouveau", DesignSystem.SUCCESS_GREEN);
        btNew.addActionListener(e -> showAntecedentForm(null, model));
        ModernButton btEdit = new ModernButton("✏️ Modifier", DesignSystem.PRIMARY_BLUE);
        btEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                Alert.warning(this, "Veuillez sélectionner un antécédent.");
                return;
            }
            Long id = (Long) model.getValueAt(row, 0);
            loadAndEditAntecedent(id, model);
        });
        ModernButton btDelete = new ModernButton("🗑️ Supprimer", DesignSystem.ERROR_RED);
        btDelete.addActionListener(e -> deleteAntecedent(table, model));
        ModernButton btRefresh = new ModernButton("🔄 Actualiser", DesignSystem.TEXT_SECONDARY);
        btRefresh.addActionListener(e -> loadAntecedents(model));
        
        toolbar.add(btNew);
        toolbar.add(btEdit);
        toolbar.add(btDelete);
        toolbar.add(btRefresh);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(toolbar, BorderLayout.SOUTH);
        
        loadAntecedents(model);
        return panel;
    }

    private void loadAntecedents(DefaultTableModel model) {
        try {
            List<Antecedent> antecedents = Transaction.initTransaction((c) -> {
                AntecedentRepo repo = ApplicationContext.getRepoFactory(AntecedentRepo.class).create(c);
                return repo.findAll();
            });
            
            model.setRowCount(0);
            for (Antecedent ant : antecedents) {
                model.addRow(new Object[]{
                    ant.getId(),
                    ant.getNom(),
                    ant.getCategorie() != null ? ant.getCategorie().name() : "—",
                    ant.getNiveauRisque() != null ? ant.getNiveauRisque().name() : "—",
                    ant.getDateCreation() != null ? ant.getDateCreation().toString() : "—"
                });
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement: " + e.getMessage());
        }
    }

    private void showAntecedentForm(Antecedent antecedent, DefaultTableModel model) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), 
            antecedent == null ? "Nouvel Antécédent" : "Modifier Antécédent", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(DesignSystem.BG_WHITE);
        content.setBorder(new EmptyBorder(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(DesignSystem.SPACING_SM, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        
        CustomTextField tfNom = new CustomTextField("Nom");
        tfNom.setPreferredSize(new Dimension(350, 42));
        CustomEnumComboBox<CategorieAntecedent> cbCategorie = new CustomEnumComboBox<>(CategorieAntecedent.class, "Catégorie");
        cbCategorie.setPreferredSize(new Dimension(350, 42));
        CustomEnumComboBox<NiveauRisque> cbNiveauRisque = new CustomEnumComboBox<>(NiveauRisque.class, "Niveau Risque");
        cbNiveauRisque.setPreferredSize(new Dimension(350, 42));
        
        int row = 0;
        row = addFormRow(content, gc, row, "Nom *", tfNom);
        row = addFormRow(content, gc, row, "Catégorie *", cbCategorie);
        row = addFormRow(content, gc, row, "Niveau Risque *", cbNiveauRisque);
        
        if (antecedent != null) {
            tfNom.setText(antecedent.getNom() != null ? antecedent.getNom() : "");
            cbCategorie.setSelectedEnum(antecedent.getCategorie());
            cbNiveauRisque.setSelectedEnum(antecedent.getNiveauRisque());
        }
        
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, DesignSystem.SPACING_SM, DesignSystem.SPACING_SM));
        footer.setBackground(DesignSystem.BG_WHITE);
        
        ModernButton btSave = new ModernButton("💾 Enregistrer", DesignSystem.SUCCESS_GREEN);
        btSave.setPreferredSize(new Dimension(160, 45));
        btSave.addActionListener(e -> {
            try {
                String nom = tfNom.getText().trim();
                if (nom.isEmpty()) {
                    Alert.warning(dialog, "Le nom est obligatoire.");
                    return;
                }
                if (cbCategorie.getSelectedEnum() == null) {
                    Alert.warning(dialog, "La catégorie est obligatoire.");
                    return;
                }
                if (cbNiveauRisque.getSelectedEnum() == null) {
                    Alert.warning(dialog, "Le niveau de risque est obligatoire.");
                    return;
                }
                
                Antecedent newAnt = new Antecedent();
                newAnt.setNom(nom);
                newAnt.setCategorie(cbCategorie.getSelectedEnum());
                newAnt.setNiveauRisque(cbNiveauRisque.getSelectedEnum());
                newAnt.setDateCreation(LocalDate.now());
                newAnt.setCreePar(principal.login());
                newAnt.setModifiePar(principal.login());
                
                Transaction.initTransaction((c) -> {
                    AntecedentRepo repo = ApplicationContext.getRepoFactory(AntecedentRepo.class).create(c);
                    if (antecedent == null) {
                        repo.create(newAnt);
                    } else {
                        newAnt.setId(antecedent.getId());
                        newAnt.setDateCreation(antecedent.getDateCreation());
                        repo.update(newAnt);
                    }
                    return null;
                });
                
                Alert.success(this, antecedent == null ? "Antécédent créé avec succès." : "Antécédent modifié avec succès.");
                dialog.dispose();
                loadAntecedents(model);
            } catch (Exception ex) {
                Alert.error(dialog, "Erreur: " + ex.getMessage());
            }
        });
        
        ModernButton btCancel = new ModernButton("✕ Annuler", DesignSystem.TEXT_SECONDARY);
        btCancel.setPreferredSize(new Dimension(140, 45));
        btCancel.addActionListener(ev -> dialog.dispose());
        
        footer.add(btSave);
        footer.add(btCancel);
        
        dialog.add(content, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setSize(450, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void loadAndEditAntecedent(Long id, DefaultTableModel model) {
        try {
            Antecedent ant = Transaction.initTransaction((c) -> {
                AntecedentRepo repo = ApplicationContext.getRepoFactory(AntecedentRepo.class).create(c);
                return repo.findById(id);
            });
            if (ant != null) {
                showAntecedentForm(ant, model);
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur: " + e.getMessage());
        }
    }

    private void deleteAntecedent(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row < 0) {
            Alert.warning(this, "Veuillez sélectionner un antécédent.");
            return;
        }
        if (!Alert.confirm(this, "Êtes-vous sûr de vouloir supprimer cet antécédent ?")) {
            return;
        }
        Long id = (Long) model.getValueAt(row, 0);
        try {
            Transaction.initTransaction((c) -> {
                AntecedentRepo repo = ApplicationContext.getRepoFactory(AntecedentRepo.class).create(c);
                repo.deleteById(id);
                return null;
            });
            Alert.success(this, "Antécédent supprimé avec succès.");
            loadAntecedents(model);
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

