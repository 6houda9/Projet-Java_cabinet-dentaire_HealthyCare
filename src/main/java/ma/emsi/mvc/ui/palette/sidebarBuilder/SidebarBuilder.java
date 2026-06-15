package ma.emsi.mvc.ui.palette.sidebarBuilder;

import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.ui.palette.alert.Alert;
import ma.emsi.service.authentificationService.api.AuthorizationService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;

public final class SidebarBuilder {

    // New color palette
    private static final Color COLOR_DARK = new Color(0, 84, 97);        // #005461
    private static final Color COLOR_PRIMARY = new Color(1, 135, 144);   // #018790
    private static final Color COLOR_LIGHT = new Color(0, 183, 181);     // #00B7B5
    private static final Color COLOR_BG = new Color(244, 244, 244);      // #F4F4F4

    private SidebarBuilder(){}

    public interface Navigator {
        void go(AbstractButton source, String pageId);
    }

    public static JComponent build(
            Component parentForAlerts,
            UserPrincipal principal,
            AuthorizationService auth,
            List<NavSpec> items,
            Navigator navigator,
            boolean hideForbidden
    ) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(12, 8, 12, 8));
        sidebar.setBackground(COLOR_BG);

        java.util.List<TextButton> allButtons = new java.util.ArrayList<>();

        // Simple flat list - no section grouping
        for (NavSpec spec : items) {
            boolean allowed = (spec.privilege() == null || spec.privilege().isBlank())
                              || auth.hasPrivilege(principal, spec.privilege());
            
            if (!allowed && hideForbidden) continue;

            TextButton btn = new TextButton(spec.label());
            btn.setEnabled(allowed);

            btn.addActionListener(e -> {
                if (!btn.isEnabled()) {
                    Alert.warning(parentForAlerts, "Accès refusé : privilège requis = " + spec.privilege());
                    return;
                }
                for (TextButton b : allButtons) b.setActive(false);
                btn.setActive(true);
                navigator.go(btn, spec.pageId());
            });

            sidebar.add(btn);
            allButtons.add(btn);
            sidebar.add(Box.createVerticalStrut(4));
        }

        sidebar.add(Box.createVerticalGlue());

        JScrollPane sp = new JScrollPane(sidebar);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setBackground(COLOR_BG);
        sp.getViewport().setBackground(COLOR_BG);
        sp.getVerticalScrollBar().setUnitIncrement(14);
        sp.getVerticalScrollBar().setBackground(COLOR_BG);
        return sp;
    }

    // Simple text-only button with modern design
    private static class TextButton extends JButton {
        private boolean active = false;
        private boolean hover = false;

        public TextButton(String text) {
            super(text);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(true);
            setFocusable(false);
            setFont(new Font("Optima", Font.PLAIN, 14));
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(10, 16, 10, 16));
            setPreferredSize(new Dimension(200, 40));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        hover = true;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (active) {
                // Active state: primary background with white text
                g2.setColor(COLOR_PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                setForeground(Color.WHITE);
            } else if (hover && isEnabled()) {
                // Hover state: light background with primary text
                g2.setColor(COLOR_LIGHT);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                setForeground(COLOR_PRIMARY);
            } else {
                // Normal state: transparent background with dark text
                g2.setColor(COLOR_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                setForeground(isEnabled() ? COLOR_DARK : new Color(COLOR_DARK.getRed(), COLOR_DARK.getGreen(), COLOR_DARK.getBlue(), 100));
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
