




package ma.emsi.mvc.ui.frames;


import java.awt.event.KeyEvent;
import ma.emsi.mvc.controllers.authentificationModule.api.LoginController;
import ma.emsi.mvc.ui.palette.fields.CustomPasswordField;
import ma.emsi.mvc.ui.palette.fields.CustomTextField;
import ma.emsi.mvc.ui.palette.utils.ImageTools;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Map;

public class LoginUI extends JFrame {

    private final LoginController controller;

    private JTextField txt_lg;
    private JPasswordField txt_pass;

    private JLabel lbl_err_login, lbl_err_pass, lbl_err_global;

    // Bouton Login (référence nécessaire pour KeyBinding)
    private JButton btLogin, btCancel;

    public LoginUI(LoginController controller) {
        this.controller = controller;

        // Full screen
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setResizable(true);
        setUndecorated(true);

        // Construction UI
        setContentPane(buildRoot());

        // KeyBinding ENTER = Login (bonne pratique Swing)
        installKeyBindings();

        setVisible(false);
    }

   // Actions ———————————————————————————————————————————————————————————————————
    private void loginAction(ActionEvent e) {
        clearErrors();
        String login    = txt_lg.getText();
        String pass     = new String(txt_pass.getPassword());
        controller.onLoginRequested( login , pass );
    }

    private void cancelAction(ActionEvent e) {
        controller.onCancelRequested();
    }
    // ——————————————————————————————————————————————————————————————————————————



    // API Controller -> View
    public void showFieldErrors(Map<String, String> errors) {
        if (errors == null || errors.isEmpty()) return;

        lbl_err_login.setText(errors.getOrDefault("login", " "));
        lbl_err_pass.setText(errors.getOrDefault("password", " "));
        lbl_err_global.setText(errors.getOrDefault("_global", " "));

        txt_lg.setBorder(errors.containsKey("login")
                ? BorderFactory.createLineBorder(new Color(222, 112, 112), 2)
                : BorderFactory.createEmptyBorder(5, 10, 5, 10));

        txt_pass.setBorder(errors.containsKey("password")
                ? BorderFactory.createLineBorder(new Color(222, 112, 112), 2)
                : BorderFactory.createEmptyBorder(5, 10, 5, 10));
    }

    public void clearErrors() {
        // Vider les Labels d'erreurs
        lbl_err_login   .setText("");
        lbl_err_pass    .setText("");
        lbl_err_global  .setText("");


        // réinitialiser les bords des textFields
        txt_lg      .setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        txt_pass    .setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
    }

    // UI Builders ——————————————————————————————————————————————————————————————————————————
    // UI Header Builder  ———————————————————————————————————————————————————————————————————
    private JPanel buildHeader() {
        JLabel lblTitle = new JLabel("Connexion");
        lblTitle.setFont(new Font("Optima", Font.BOLD, 28));
        lblTitle.setForeground(new Color(0, 84, 97)); // #005461

        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        header.setOpaque(false);
        header.add(lblTitle);

        return header;
    }
    // UI Form Builder  —————————————————————————————————————————————————————————————————————
    private JPanel buildCenterForm() {
        // Login field
        txt_lg = new CustomTextField("Nom d'utilisateur");
        txt_lg.setFont(new Font("Optima", Font.PLAIN, 14));
        txt_lg.setMaximumSize(new Dimension(400, 45));
        txt_lg.setPreferredSize(new Dimension(400, 45));
        txt_lg.setText("");

        // Error label for login
        lbl_err_login = new JLabel("");
        lbl_err_login.setFont(new Font("Optima", Font.PLAIN, 12));
        lbl_err_login.setForeground(new Color(231, 76, 60));
        lbl_err_login.setBorder(new EmptyBorder(4, 0, 0, 0));

        // Password field
        txt_pass = new CustomPasswordField("Mot de passe");
        txt_pass.setFont(new Font("Optima", Font.PLAIN, 14));
        txt_pass.setMaximumSize(new Dimension(400, 45));
        txt_pass.setPreferredSize(new Dimension(400, 45));
        txt_pass.setText("");

        // Error label for password
        lbl_err_pass = new JLabel(" ");
        lbl_err_pass.setFont(new Font("Optima", Font.PLAIN, 12));
        lbl_err_pass.setForeground(new Color(231, 76, 60));
        lbl_err_pass.setBorder(new EmptyBorder(4, 0, 0, 0));

        // Global error label
        lbl_err_global = new JLabel(" ");
        lbl_err_global.setFont(new Font("Optima", Font.PLAIN, 12));
        lbl_err_global.setForeground(new Color(231, 76, 60));
        lbl_err_global.setBorder(new EmptyBorder(8, 0, 0, 0));
        lbl_err_global.setAlignmentX(Component.CENTER_ALIGNMENT);
        lbl_err_global.setHorizontalAlignment(SwingConstants.CENTER);

        // Form container
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setAlignmentX(Component.CENTER_ALIGNMENT);

        form.add(txt_lg);
        form.add(lbl_err_login);
        form.add(Box.createVerticalStrut(16));
        form.add(txt_pass);
        form.add(lbl_err_pass);
        form.add(Box.createVerticalStrut(8));
        form.add(lbl_err_global);

        // Login box container
        JPanel loginBox = new JPanel(new BorderLayout());
        loginBox.setBackground(Color.WHITE);
        loginBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(40, 40, 40, 40)
        ));
        loginBox.setMaximumSize(new Dimension(500, Integer.MAX_VALUE));
        loginBox.setPreferredSize(new Dimension(500, 400));

        // Header
        JPanel headerContainer = new JPanel(new BorderLayout());
        headerContainer.setOpaque(false);
        headerContainer.setBorder(new EmptyBorder(0, 0, 30, 0));
        headerContainer.add(buildHeader(), BorderLayout.CENTER);

        // Footer buttons
        JPanel footerContainer = new JPanel(new BorderLayout());
        footerContainer.setOpaque(false);
        footerContainer.setBorder(new EmptyBorder(20, 0, 0, 0));
        footerContainer.add(buildFooterButtons(), BorderLayout.CENTER);

        loginBox.add(headerContainer, BorderLayout.NORTH);
        loginBox.add(form, BorderLayout.CENTER);
        loginBox.add(footerContainer, BorderLayout.SOUTH);

        // Center container
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(loginBox);

        return center;
    }
    // UI Footer Builder  ———————————————————————————————————————————————————————————————————
    private JPanel buildFooterButtons() {
        btLogin = new JButton("Se connecter");
        btLogin.setFont(new Font("Optima", Font.BOLD, 14));
        btLogin.setForeground(Color.WHITE);
        btLogin.setBackground(new Color(1, 135, 144)); // #018790
        btLogin.setFocusPainted(false);
        btLogin.setBorderPainted(false);
        btLogin.setOpaque(true);
        btLogin.setPreferredSize(new Dimension(180, 40));
        btLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btLogin.addActionListener(this::loginAction);

        btCancel = new JButton("Annuler");
        btCancel.setFont(new Font("Optima", Font.PLAIN, 14));
        btCancel.setForeground(new Color(0, 84, 97)); // #005461
        btCancel.setBackground(Color.WHITE);
        btCancel.setFocusPainted(false);
        btCancel.setBorderPainted(true);
        btCancel.setBorder(BorderFactory.createLineBorder(new Color(0, 84, 97), 1));
        btCancel.setOpaque(true);
        btCancel.setPreferredSize(new Dimension(180, 40));
        btCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btCancel.addActionListener(this::cancelAction);

        // Hover effects
        btLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btLogin.setBackground(new Color(0, 84, 97)); // #005461
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btLogin.setBackground(new Color(1, 135, 144)); // #018790
            }
        });

        btCancel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btCancel.setBackground(new Color(244, 244, 244)); // #F4F4F4
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btCancel.setBackground(Color.WHITE);
            }
        });

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        footer.setOpaque(false);
        footer.add(btLogin);
        footer.add(btCancel);

        return footer;
    }


    private JPanel buildRoot() {
        // Create a panel with background image
        JPanel root = new JPanel(new BorderLayout(0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                try {
                    ImageIcon bgImage = ImageTools.loadIcon("/static/images/login-bg.jpg", getWidth(), getHeight());
                    if (bgImage != null && bgImage.getIconWidth() > 0) {
                        g.drawImage(bgImage.getImage(), 0, 0, getWidth(), getHeight(), this);
                    } else {
                        // Fallback to gradient if image not found
                        Graphics2D g2 = (Graphics2D) g.create();
                        GradientPaint gradient = new GradientPaint(
                            0, 0, new Color(0, 84, 97), // #005461
                            getWidth(), getHeight(), new Color(0, 183, 181) // #00B7B5
                        );
                        g2.setPaint(gradient);
                        g2.fillRect(0, 0, getWidth(), getHeight());
                        g2.dispose();
                    }
                } catch (Exception e) {
                    // Fallback to gradient if image loading fails
                    Graphics2D g2 = (Graphics2D) g.create();
                    GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(0, 84, 97), // #005461
                        getWidth(), getHeight(), new Color(0, 183, 181) // #00B7B5
                    );
                    g2.setPaint(gradient);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.dispose();
                }
            }
        };
        root.setOpaque(false);

        // Form container (contains the login box)
        JPanel formContainer = buildCenterForm();
        root.add(formContainer, BorderLayout.CENTER);

        return root;
    }

    // —————————————— KEY BINDINGS (BONNE PRATIQUE SWING)

    private void installKeyBindings() {

        // InputMap du RootPane → actif partout dans la fenêtre
        InputMap inputMap   =  getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap =  getRootPane().getActionMap();

        // Association de la touche ENTER à l'action "LOGIN"
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER,0), "LOGIN");
        // Association de la touche Escape à l'action "CANCEL"
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE,0), "CANCEL");

        // Action exécutée quand ENTER est pressée
        actionMap.put("LOGIN", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loginAction(e);
            }
        });
        // Action exécutée quand ENTER est pressée
        actionMap.put("CANCEL", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancelAction(e);
            }
        });
    }
}





