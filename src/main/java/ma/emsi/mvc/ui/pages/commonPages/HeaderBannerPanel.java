package ma.emsi.mvc.ui.pages.commonPages;

import ma.emsi.mvc.dto.authentificationDtos.UserPrincipal;
import ma.emsi.mvc.dto.profileDtos.ProfileData;
import ma.emsi.mvc.ui.pages.pagesNames.ApplicationPages;
import ma.emsi.mvc.ui.palette.utils.ImageTools;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.function.Consumer;

public class HeaderBannerPanel extends JPanel {

    private final JLabel logoLabel = new JLabel();

    private final JLabel lblUserName = new JLabel("");
    private final JLabel lblRole = new JLabel("");

    private final CircularAvatarLabel avatarLabel = new CircularAvatarLabel(); //  champ pour pouvoir refresh

    private final Consumer<ApplicationPages> onNavigate; // Kept for potential future use

    private static final String LOGO_PATH = "/static/icons/logo.png";

    public HeaderBannerPanel(UserPrincipal principal, Consumer<ApplicationPages> onNavigate) {
        this.onNavigate = onNavigate;

        setLayout(new BorderLayout(8, 0));
        setBorder(new EmptyBorder(6, 12, 6, 12));
        setBackground(Color.WHITE);
        setOpaque(true);

        add(buildLeftLogo(), BorderLayout.WEST);
        add(buildCenterTitle(), BorderLayout.CENTER);
        add(buildRightUser(), BorderLayout.EAST);

        refresh(principal);

        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                updateLogoSize();
            }
        });
        SwingUtilities.invokeLater(this::updateLogoSize);
    }

    private JComponent buildLeftLogo() {
        logoLabel.setHorizontalAlignment(SwingConstants.LEFT);
        logoLabel.setVerticalAlignment(SwingConstants.CENTER);
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(logoLabel, BorderLayout.CENTER);
        return p;
    }

    private JComponent buildCenterTitle() {
        JLabel title = new JLabel("HealthySmile");
        title.setFont(new Font("Optima", Font.BOLD, 16));
        title.setForeground(new Color(0, 84, 97)); // #005461

        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(title, BorderLayout.CENTER);
        return p;
    }

    private JComponent buildRightUser() {
        avatarLabel.setBorder(new EmptyBorder(0, 0, 0, 12));
        avatarLabel.setPreferredSize(new Dimension(32, 32));
        avatarLabel.setMinimumSize(new Dimension(32, 32));
        avatarLabel.setMaximumSize(new Dimension(32, 32));
        updateAvatarDisplay(""); // Initial empty

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBorder(new EmptyBorder(0, 0, 0, 0)); // Ensure no extra padding

        lblUserName.setFont(new Font("Optima", Font.BOLD, 13));
        lblRole.setFont(new Font("Optima", Font.PLAIN, 11));
        lblRole.setForeground(new Color(108, 117, 125));

        info.add(lblUserName);
        info.add(lblRole);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(avatarLabel);
        right.add(Box.createHorizontalStrut(12)); // Consistent spacing
        right.add(info);

        return right;
    }

    private void updateAvatarDisplay(String name) {
        String firstLetter = name != null && !name.trim().isEmpty() 
            ? String.valueOf(name.trim().charAt(0)).toUpperCase() 
            : "?";
        avatarLabel.setLetter(firstLetter);
    }

    private void updateLogoSize() {
        int h = Math.max(1, getHeight());
        int size = Math.max(20, Math.min(32, h - 12));
        logoLabel.setIcon(ImageTools.loadIcon(LOGO_PATH, size, size));
    }

    // ✅ appelé au login (principal)
    public void refresh(UserPrincipal principal) {
        if (principal == null) return;
        String name = safe(principal.nom());
        lblUserName.setText(name);
        lblRole.setText("Rôle: " + (principal.rolePrincipal() != null ? principal.rolePrincipal().name() : "—"));
        updateAvatarDisplay(name);
    }

    // ✅ appelé après save profil
    public void refreshFromProfile(ProfileData profile) {
        if (profile == null) return;

        String fullName = (safe(profile.prenom()) + " " + safe(profile.nom())).trim();
        lblUserName.setText(fullName.isBlank() ? "—" : fullName);

        String role = (profile.rolePrincipal() != null ? profile.rolePrincipal().name() : "—");
        lblRole.setText("Rôle: " + role);

        updateAvatarDisplay(fullName.isBlank() ? "—" : fullName);

        revalidate();
        repaint();
    }


    private String safe(String s) { return s == null ? "" : s; }

    // Custom circular avatar label
    private static class CircularAvatarLabel extends JLabel {
        private String letter = "?";

        public CircularAvatarLabel() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setVerticalAlignment(SwingConstants.CENTER);
            setOpaque(false);
        }

        public void setLetter(String letter) {
            this.letter = letter;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int size = Math.min(getWidth(), getHeight());
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            // Draw circular background
            g2.setColor(new Color(1, 135, 144)); // #018790
            g2.fillOval(x, y, size, size);

            // Draw letter
            if (letter != null && !letter.isEmpty()) {
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Optima", Font.BOLD, size / 2));
                FontMetrics fm = g2.getFontMetrics();
                int textX = x + (size - fm.stringWidth(letter)) / 2;
                int textY = y + (size - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(letter, textX, textY);
            }

            g2.dispose();
        }
    }
}
