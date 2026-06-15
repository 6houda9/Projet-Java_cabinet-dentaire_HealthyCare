package ma.emsi.mvc.ui.pages.dashboardPages;

import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.ui.palette.design.DesignSystem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DefaultDashboardPanel extends JPanel {

    private final UserPrincipal principal;

    public DefaultDashboardPanel(UserPrincipal principal) {
        this.principal = principal;
        setLayout(new BorderLayout(DesignSystem.SPACING_LG, DesignSystem.SPACING_LG));
        setBackground(DesignSystem.BG_LIGHT);
        setBorder(new EmptyBorder(DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(DesignSystem.SPACING_MD, 0));
        header.setOpaque(false);

        JLabel title = new JLabel("Tableau de Bord");
        title.setFont(DesignSystem.FONT_TITLE_LARGE);
        title.setForeground(DesignSystem.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Bienvenue, " + (principal != null ? principal.nom() : "Utilisateur"));
        subtitle.setFont(DesignSystem.FONT_SUBTITLE);
        subtitle.setForeground(DesignSystem.TEXT_SECONDARY);

        JPanel leftPanel = new JPanel(new GridLayout(0, 1, DesignSystem.SPACING_XS, 0));
        leftPanel.setOpaque(false);
        leftPanel.add(title);
        leftPanel.add(subtitle);

        header.add(leftPanel, BorderLayout.WEST);
        return header;
    }

    private JComponent buildContent() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(DesignSystem.BG_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DesignSystem.BORDER_LIGHT, 1),
                new EmptyBorder(DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL)
        ));

        JLabel msg = new JLabel("Aucun dashboard spécifique pour ce rôle.");
        msg.setFont(DesignSystem.FONT_PRIMARY);
        msg.setForeground(DesignSystem.TEXT_SECONDARY);
        msg.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(msg, BorderLayout.CENTER);
        return card;
    }
}

