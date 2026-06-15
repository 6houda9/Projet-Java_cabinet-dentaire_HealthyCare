package ma.emsi.mvc.ui.pages.otherPages.common;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;

public class BasePlaceholderPanel extends JPanel {

    // Palette de couleurs moderne
    private static final Color PRIMARY_BLUE = new Color(1, 135, 144); // #018790
    private static final Color BG_LIGHT = new Color(244, 244, 244); // #F4F4F4
    private static final Color TEXT_PRIMARY = new Color(33, 37, 41);
    private static final Color TEXT_SECONDARY = new Color(108, 117, 125);

    public BasePlaceholderPanel(String title, UserPrincipal principal) {
        setLayout(new BorderLayout(20, 20));
        setBackground(BG_LIGHT);
        setBorder(new EmptyBorder(28, 28, 28, 28));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Optima", Font.BOLD, 32));
        lblTitle.setForeground(TEXT_PRIMARY);

        JPanel head = new JPanel(new GridLayout(0, 1, 8, 0));
        head.setOpaque(false);
        head.add(lblTitle);

        if (principal != null) {
            JLabel lblUser = new JLabel("👤 Session: " + safe(principal.nom()) + "  |  Login: " + safe(principal.login()));
            lblUser.setFont(new Font("Optima", Font.PLAIN, 15));
            lblUser.setForeground(TEXT_SECONDARY);
            head.add(lblUser);

            JLabel lblRole = new JLabel("🔑 Rôle principal: " + (principal.rolePrincipal() != null ? principal.rolePrincipal().name() : "—"));
            lblRole.setFont(new Font("Optima", Font.PLAIN, 15));
            lblRole.setForeground(TEXT_SECONDARY);
            head.add(lblRole);
        }

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, PRIMARY_BLUE),
                new EmptyBorder(24, 24, 24, 24)
        ));

        JTextArea info = new JTextArea(
                "✅ Placeholder prêt.\n" +
                "Ici tu mettras la vraie UI du module (table, forms, filtres...).\n" +
                "Tu peux remplacer ce panel par ton vrai panel plus tard sans changer le routing."
        );
        info.setEditable(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        info.setFont(new Font("Optima", Font.PLAIN, 15));
        info.setForeground(TEXT_SECONDARY);
        info.setBackground(Color.WHITE);
        info.setBorder(new EmptyBorder(0, 0, 0, 0));

        card.add(info, BorderLayout.CENTER);

        add(head, BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);
    }

    private String safe(String s) { return s == null ? "—" : s; }
}
