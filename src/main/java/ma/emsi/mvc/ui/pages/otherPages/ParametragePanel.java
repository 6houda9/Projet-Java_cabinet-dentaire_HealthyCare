package ma.emsi.mvc.ui.pages.otherPages;

import ma.emsi.config.ApplicationContext;
import ma.emsi.entities.modules.cabinet.CabinetMedical;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.ui.palette.alert.Alert;
import ma.emsi.mvc.ui.palette.fields.CustomTextField;
import ma.emsi.service.cabinetService.api.CabinetService;
import ma.emsi.service.profileService.api.ProfileService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class ParametragePanel extends JPanel {

    private final UserPrincipal principal;
    private final CabinetService cabinetService;
    private final ProfileService profileService;
    
    private CabinetMedical currentCabinet;
    private CustomTextField tfNom, tfEmail, tfTel1, tfTel2, tfAdresse, tfCin;
    private CustomTextField tfSiteWeb, tfInstagram, tfFacebook;
    private JTextArea taDescription;
    private JButton btSave;

    // Palette de couleurs moderne
    private static final Color PRIMARY_BLUE = new Color(1, 135, 144); // #018790
    private static final Color SUCCESS_GREEN = new Color(46, 204, 113);
    private static final Color BG_LIGHT = new Color(244, 244, 244); // #F4F4F4
    private static final Color TEXT_PRIMARY = new Color(33, 37, 41);
    private static final Color TEXT_SECONDARY = new Color(108, 117, 125);

    public ParametragePanel(UserPrincipal principal) {
        this.principal = principal;
        this.cabinetService = ApplicationContext.getBean(CabinetService.class);
        this.profileService = ApplicationContext.getBean(ProfileService.class);
        
        setLayout(new BorderLayout(20, 20));
        setBackground(BG_LIGHT);
        setBorder(new EmptyBorder(28, 28, 28, 28));
        
        add(buildHeader(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        
        // Charger le cabinet de manière asynchrone pour éviter de bloquer l'UI
        SwingUtilities.invokeLater(this::loadCabinet);
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        
        JLabel title = new JLabel("Paramétrage du Cabinet");
        title.setFont(new Font("Optima", Font.BOLD, 32));
        title.setForeground(TEXT_PRIMARY);
        
        header.add(title, BorderLayout.WEST);
        
        return header;
    }

    private JComponent buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                new EmptyBorder(24, 24, 24, 24)
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(12, 12, 12, 12);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;

        tfNom = new CustomTextField("Nom du cabinet");
        tfEmail = new CustomTextField("Email");
        tfTel1 = new CustomTextField("Téléphone 1");
        tfTel2 = new CustomTextField("Téléphone 2");
        tfAdresse = new CustomTextField("Adresse");
        tfCin = new CustomTextField("CIN");
        tfSiteWeb = new CustomTextField("Site web");
        tfInstagram = new CustomTextField("Instagram");
        tfFacebook = new CustomTextField("Facebook");
        taDescription = new JTextArea(4, 30);
        taDescription.setFont(new Font("Optima", Font.PLAIN, 14));
        taDescription.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            new EmptyBorder(8, 8, 8, 8)
        ));
        taDescription.setLineWrap(true);
        taDescription.setWrapStyleWord(true);

        int row = 0;
        row = addFormRow(form, gc, row, "Nom *", tfNom);
        row = addFormRow(form, gc, row, "Email *", tfEmail);
        row = addFormRow(form, gc, row, "Téléphone 1", tfTel1);
        row = addFormRow(form, gc, row, "Téléphone 2", tfTel2);
        row = addFormRow(form, gc, row, "Adresse", tfAdresse);
        row = addFormRow(form, gc, row, "CIN", tfCin);
        row = addFormRow(form, gc, row, "Site web", tfSiteWeb);
        row = addFormRow(form, gc, row, "Instagram", tfInstagram);
        row = addFormRow(form, gc, row, "Facebook", tfFacebook);
        row = addFormRow(form, gc, row, "Description", new JScrollPane(taDescription));

        return form;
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

    private JComponent buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(8, 0, 0, 0));
        
        btSave = createStyledButton("💾 Enregistrer", SUCCESS_GREEN, e -> onSave());
        btSave.setPreferredSize(new Dimension(180, 45));
        
        footer.add(btSave);
        
        return footer;
    }

    private JButton createStyledButton(String text, Color bgColor, java.awt.event.ActionListener listener) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Optima", Font.BOLD, 15));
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

    private void loadCabinet() {
        try {
            // Récupérer le cabinet de l'utilisateur connecté
            var profileData = profileService.loadByUserId(principal.id());
            if (profileData != null && profileData.cabinetId() != null) {
                currentCabinet = cabinetService.loadCabinetComplete(profileData.cabinetId());
                
                if (currentCabinet != null) {
                    tfNom.setText(currentCabinet.getNom());
                    tfEmail.setText(currentCabinet.getEmail());
                    tfTel1.setText(currentCabinet.getTel1());
                    tfTel2.setText(currentCabinet.getTel2());
                    tfAdresse.setText(currentCabinet.getAdresse());
                    tfCin.setText(currentCabinet.getCin());
                    tfSiteWeb.setText(currentCabinet.getSiteWeb());
                    tfInstagram.setText(currentCabinet.getInstagram());
                    tfFacebook.setText(currentCabinet.getFacebook());
                    taDescription.setText(currentCabinet.getDescription());
                } else {
                    showNoCabinetDialog();
                }
            } else {
                showNoCabinetDialog();
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors du chargement du cabinet: " + e.getMessage());
        }
    }

    private void showNoCabinetDialog() {
        SwingUtilities.invokeLater(() -> {
            int choice = JOptionPane.showOptionDialog(
                this,
                "Aucun cabinet n'est associé à votre compte.\n\nQue souhaitez-vous faire ?",
                "Cabinet non associé",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                new String[]{"Sélectionner un cabinet existant", "Créer un nouveau cabinet", "Annuler"},
                "Sélectionner un cabinet existant"
            );
            
            if (choice == 0) {
                // Sélectionner un cabinet existant
                selectExistingCabinet();
            } else if (choice == 1) {
                // Créer un nouveau cabinet
                createNewCabinet();
            }
        });
    }

    private void selectExistingCabinet() {
        try {
            List<CabinetMedical> cabinets = cabinetService.findAllCabinets();
            if (cabinets.isEmpty()) {
                Alert.warning(this, "Aucun cabinet disponible. Veuillez créer un nouveau cabinet.");
                createNewCabinet();
                return;
            }
            
            String[] options = cabinets.stream()
                .map(c -> c.getId() + " - " + (c.getNom() != null ? c.getNom() : "Sans nom"))
                .toArray(String[]::new);
            
            String selected = (String) JOptionPane.showInputDialog(
                this,
                "Sélectionnez un cabinet :",
                "Sélection de cabinet",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
            );
            
            if (selected != null) {
                Long cabinetId = Long.parseLong(selected.split(" - ")[0]);
                
                // Associer le cabinet à l'utilisateur
                var staffRepoFactory = ApplicationContext.getRepoFactory(ma.emsi.repository.api.StaffRepo.class);
                ma.emsi.service.common.Transaction.initTransaction(cnx -> {
                    var staffRepo = staffRepoFactory.create(cnx);
                    staffRepo.assignToCabinet(principal.id(), cabinetId);
                    return null;
                });
                
                Alert.success(this, "Cabinet associé avec succès.");
                loadCabinet(); // Recharger pour afficher le cabinet
            }
        } catch (Exception e) {
            Alert.error(this, "Erreur lors de la sélection du cabinet: " + e.getMessage());
        }
    }

    private void createNewCabinet() {
        try {
            // Créer un nouveau cabinet vide
            CabinetMedical newCabinet = CabinetMedical.builder()
                .nom("Nouveau Cabinet")
                .email("")
                .build();
            
            newCabinet = cabinetService.saveCabinet(newCabinet);
            
            // Associer le cabinet à l'utilisateur
            final Long cabinetId = newCabinet.getId();
            var staffRepoFactory = ApplicationContext.getRepoFactory(ma.emsi.repository.api.StaffRepo.class);
            ma.emsi.service.common.Transaction.initTransaction(cnx -> {
                var staffRepo = staffRepoFactory.create(cnx);
                staffRepo.assignToCabinet(principal.id(), cabinetId);
                return null;
            });
            
            Alert.success(this, "Nouveau cabinet créé et associé avec succès.");
            loadCabinet(); // Recharger pour afficher le cabinet
        } catch (Exception e) {
            Alert.error(this, "Erreur lors de la création du cabinet: " + e.getMessage());
        }
    }

    private void onSave() {
        if (currentCabinet == null) {
            Alert.warning(this, "Aucun cabinet à modifier.");
            return;
        }
        
        try {
            String nom = tfNom.getText().trim();
            String email = tfEmail.getText().trim();
            
            if (nom.isEmpty() || email.isEmpty()) {
                Alert.warning(this, "Le nom et l'email sont obligatoires.");
                return;
            }
            
            currentCabinet.setNom(nom);
            currentCabinet.setEmail(email);
            currentCabinet.setTel1(tfTel1.getText().trim());
            currentCabinet.setTel2(tfTel2.getText().trim());
            currentCabinet.setAdresse(tfAdresse.getText().trim());
            currentCabinet.setCin(tfCin.getText().trim());
            currentCabinet.setSiteWeb(tfSiteWeb.getText().trim());
            currentCabinet.setInstagram(tfInstagram.getText().trim());
            currentCabinet.setFacebook(tfFacebook.getText().trim());
            currentCabinet.setDescription(taDescription.getText().trim());
            
            cabinetService.saveCabinet(currentCabinet);
            Alert.success(this, "Paramètres du cabinet enregistrés avec succès.");
        } catch (Exception e) {
            Alert.error(this, "Erreur lors de l'enregistrement: " + e.getMessage());
        }
    }
}
