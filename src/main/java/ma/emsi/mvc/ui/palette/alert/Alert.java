package ma.emsi.mvc.ui.palette.alert;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public final class Alert {

    // Color palette
    private static final Color COLOR_DARK = new Color(0, 84, 97);        // #005461
    private static final Color COLOR_PRIMARY = new Color(1, 135, 144);   // #018790
    private static final Color COLOR_LIGHT = new Color(0, 183, 181);     // #00B7B5
    private static final Color COLOR_BG = new Color(244, 244, 244);      // #F4F4F4

    // Alert type colors
    private static final Color INFO_BG = COLOR_PRIMARY;
    private static final Color SUCCESS_BG = new Color(46, 204, 113);
    private static final Color WARNING_BG = new Color(241, 196, 15);
    private static final Color ERROR_BG = new Color(231, 76, 60);

    private static final Font TITLE_FONT = new Font("Optima", Font.BOLD, 18);
    private static final Font TEXT_FONT = new Font("Optima", Font.PLAIN, 14);

    // Dialog size
    private static final int MSG_WIDTH = 450;
    private static final int MSG_HEIGHT = 180;

    private Alert() {}

    /* ======================
       API PUBLIQUE
       ====================== */

    public static void info(Component parent, String message) {
        show(parent, "Information", message, INFO_BG, false);
    }

    public static void success(Component parent, String message) {
        show(parent, "Succès", message, SUCCESS_BG, false);
    }

    public static void warning(Component parent, String message) {
        show(parent, "Attention", message, WARNING_BG, false);
    }

    public static void error(Component parent, String message) {
        show(parent, "Erreur", message, ERROR_BG, false);
    }

    public static boolean confirm(Component parent, String message) {
        return show(parent, "Confirmation", message, INFO_BG, true);
    }

    /* ======================
       IMPLÉMENTATION
       ====================== */

    private static boolean show(Component parent,
                                String title,
                                String message,
                                Color headerColor,
                                boolean confirm) {

        final boolean[] result = {false};

        Window owner = (parent != null)
                ? SwingUtilities.getWindowAncestor(parent)
                : null;

        JDialog dialog = new JDialog(owner, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setLayout(new BorderLayout());
        dialog.setBackground(Color.WHITE);

        // Main container with border
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));

        // Header with colored bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(headerColor);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));
        header.setPreferredSize(new Dimension(0, 50));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(TITLE_FONT);
        lblTitle.setForeground(Color.WHITE);

        JButton btClose = createHeaderCloseButton();
        btClose.addActionListener(e -> dialog.dispose());

        header.add(lblTitle, BorderLayout.WEST);
        header.add(btClose, BorderLayout.EAST);

        makeDraggable(dialog, header);

        // Message body
        JTextArea area = new JTextArea(message);
        area.setFont(TEXT_FONT);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setForeground(COLOR_DARK);
        area.setBorder(new EmptyBorder(20, 20, 20, 20));

        JScrollPane sp = new JScrollPane(area);
        sp.setBorder(new EmptyBorder(0, 0, 0, 0));
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setPreferredSize(new Dimension(MSG_WIDTH, MSG_HEIGHT));
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Color.WHITE);
        body.add(sp, BorderLayout.CENTER);

        // Footer with buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        footer.setBackground(Color.WHITE);
        footer.setBorder(new EmptyBorder(12, 20, 16, 20));

        // Primary button (OK / Oui)
        JButton btnOk = createButton(confirm ? "Oui" : "OK", headerColor);
        btnOk.addActionListener(e -> {
            result[0] = true;
            dialog.dispose();
        });
        footer.add(btnOk);

        // Secondary button (Non) for confirm
        JButton btnNo = null;
        if (confirm) {
            btnNo = createButton("Non", null);
            btnNo.addActionListener(e -> dialog.dispose());
            footer.add(btnNo);
        }

        installDialogKeyBindings(dialog, btnOk, btnNo);

        // Assembly
        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(body, BorderLayout.CENTER);
        mainPanel.add(footer, BorderLayout.SOUTH);

        dialog.add(mainPanel, BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        return result[0];
    }

    /* ======================
       OUTILS UI
       ====================== */

    private static JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(TEXT_FONT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setPreferredSize(new Dimension(100, 36));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        if (bgColor != null) {
            // Primary button
            btn.setBackground(bgColor);
            btn.setForeground(Color.WHITE);
            btn.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    btn.setBackground(darker(bgColor));
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    btn.setBackground(bgColor);
                }
            });
        } else {
            // Secondary button
            btn.setBackground(Color.WHITE);
            btn.setForeground(COLOR_DARK);
            btn.setBorder(BorderFactory.createLineBorder(COLOR_DARK, 1));
            btn.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    btn.setBackground(COLOR_BG);
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    btn.setBackground(Color.WHITE);
                }
            });
        }

        return btn;
    }

    private static Color darker(Color color) {
        return new Color(
            Math.max(0, color.getRed() - 20),
            Math.max(0, color.getGreen() - 20),
            Math.max(0, color.getBlue() - 20)
        );
    }

    private static JButton createHeaderCloseButton() {
        JButton bt = new JButton("✕");
        bt.setFont(new Font("Optima", Font.BOLD, 18));
        bt.setForeground(Color.WHITE);
        bt.setFocusPainted(false);
        bt.setBorderPainted(false);
        bt.setContentAreaFilled(false);
        bt.setOpaque(false);
        bt.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bt.setBorder(new EmptyBorder(0, 0, 0, 0));
        bt.setPreferredSize(new Dimension(30, 30));
        return bt;
    }

    /**
     * KeyBindings pro au niveau du rootPane :
     * - ENTER => clique sur btnOk (OK / Oui)
     * - ESC   => si confirm => clique "Non", sinon => ferme
     *
     * Important : on N'utilise PAS setDefaultButton(btnOk)
     * pour ne pas changer le style/couleur du bouton (bleu sur macOS/Nimbus).
     */
    private static void installDialogKeyBindings(JDialog dialog, JButton btnOk, JButton btnNo) {
        JRootPane root = dialog.getRootPane();

        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        // ENTER : action principale
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "ALERT_OK");
        am.put("ALERT_OK", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                btnOk.doClick();
            }
        });

        // ESC : annuler (Non si confirm, sinon close)
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "ALERT_CANCEL");
        am.put("ALERT_CANCEL", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (btnNo != null) btnNo.doClick();
                else dialog.dispose();
            }
        });
    }

    // 🖱️ Permet de déplacer une fenêtre undecorated
    private static void makeDraggable(JDialog dialog, JComponent dragArea) {
        final Point[] click = {null};

        dragArea.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                click[0] = e.getPoint();
            }
        });

        dragArea.addMouseMotionListener(new MouseAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                if (click[0] == null) return;
                Point p = e.getLocationOnScreen();
                dialog.setLocation(p.x - click[0].x, p.y - click[0].y);
            }
        });
    }
}
