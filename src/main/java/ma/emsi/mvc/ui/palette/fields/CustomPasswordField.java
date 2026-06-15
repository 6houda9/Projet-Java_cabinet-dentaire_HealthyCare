package ma.emsi.mvc.ui.palette.fields;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import lombok.Data;

@Data
public class CustomPasswordField extends JPasswordField {
    private String hint             = "Enter password"; // Le texte du placeholder (hint)
    private int arcWidth            = 0; // No rounded corners
    private int arcHeight           = 0; // No rounded corners
    private Color borderColor       = new Color(230, 230, 230); // Light gray border
    private Color backgroundColor   = Color.WHITE; // White background
    private Font lostFont, gainFont;
    private Color gainColor         = new Color(0, 84, 97); // #005461
    private Color lostColor         = new Color(108, 117, 125); // Gray for placeholder


    public void setGainColor(Color gainColor) {
        this.gainColor = gainColor;
        setForeground(gainColor);
        repaint();
    }
    public void setLostFont(Font lostFont) {
        this.lostFont = lostFont;
        repaint();
    }
    public void setGainFont(Font gainFont) {
        this.gainFont = gainFont;
        setFont(gainFont);
        repaint();
    }

    public CustomPasswordField(String hint) {
        this.hint = hint;
        lostFont = new Font("Optima", Font.PLAIN, 14); // Normal font size
        gainFont = new Font("Optima", Font.PLAIN, 14); // Normal font size
        setOpaque(false); // Rendre le champ transparent pour dessiner le fond nous-mêmes
        setBorder(new EmptyBorder(5, 10, 5, 10)); // Espacement intérieur
        setHorizontalAlignment(JTextField.LEFT);

    }
    public CustomPasswordField() {
        setOpaque(false); // Rendre le champ transparent pour dessiner le fond nous-mêmes
        setBorder(new EmptyBorder(5, 10, 5, 10)); // Espacement intérieur
    }

    public void setHint(String hint) {
        this.hint = hint;
        repaint();
    }

    public void setArc(int arcWidth, int arcHeight) {
        this.arcWidth = arcWidth;
        this.arcHeight = arcHeight;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fond
        g2.setColor(backgroundColor);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Bordure
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(1));
        g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);

        // Hint aligné à gauche
        if (getPassword().length == 0 && !isFocusOwner()) {
            g2.setFont(lostFont);
            g2.setColor(lostColor);

            FontMetrics fm = g2.getFontMetrics();

            // Alignement à gauche
            int x = getInsets().left;

            // Centrage vertical (baseline correcte)
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

            g2.drawString(hint, x, y);
        } else {
            super.paintComponent(g);
        }

        g2.dispose();
    }

}

