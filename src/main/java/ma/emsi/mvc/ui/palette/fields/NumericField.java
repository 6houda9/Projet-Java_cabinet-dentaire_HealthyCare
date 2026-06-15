package ma.emsi.mvc.ui.palette.fields;

import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class NumericField extends JTextField {

    private String hint = "Enter number"; // Texte du placeholder (hint)
    private Color borderColor = new Color(230, 230, 230); // Light gray border
    private Color backgroundColor = Color.WHITE; // White background
    private Color gainColor = new Color(0, 84, 97); // #005461
    private Color lostColor = new Color(108, 117, 125); // Gray for placeholder
    private Font gainFont, lostFont; // Polices au focus et hors focus

    public NumericField(String hint) {
        this.hint = hint;
        // Initialisation des propriétés
        setOpaque(false); // Rendre le champ transparent pour dessiner le fond
        setBorder(new EmptyBorder(8, 12, 8, 12)); // Espacement intérieur plus grand
        lostFont = new Font("Optima", Font.PLAIN, 14); // Normal font size
        gainFont = new Font("Optima", Font.PLAIN, 14); // Normal font size
        setForeground(lostColor); // Couleur par défaut du texte
        setBackgroundColor(backgroundColor);
        setHorizontalAlignment(JTextField.LEFT);
        
        // Taille par défaut plus grande
        setPreferredSize(new Dimension(getPreferredSize().width, 48));

        // Ajouter un FocusListener pour gérer le focus
        addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (getText().equals(hint)) {
                    setText(""); // Effacer le hint
                }
                setFont(gainFont);
                setForeground(gainColor);
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (getText().isEmpty()) {
                    setText(hint); // Réafficher le hint
                    setFont(lostFont);
                    setForeground(lostColor);
                } else {
                    setFont(gainFont); // Maintenir le style si ce n'est pas le hint
                    setForeground(gainColor);
                }
                repaint();
            }
        });

        // Restreindre la saisie aux chiffres uniquement
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (((c < '0') || (c > '9')) && (c != KeyEvent.VK_BACK_SPACE) && (c != KeyEvent.VK_DELETE)) {
                    e.consume(); // Ignorer l'événement
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;

        // Activer l'anti-aliasing
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Dessiner le fond
        drawBackground(g2);

        // Dessiner la bordure
        drawBorder(g2);

        // Dessiner le hint si nécessaire
        if (getText().isEmpty() && !isFocusOwner()) {
            drawHint(g2);
        }

        // Appeler le parent pour gérer le texte saisi
        super.paintComponent(g);
    }

    private void drawBackground(Graphics2D g2) {
        g2.setColor(backgroundColor);
        g2.fillRect(0, 0, getWidth(), getHeight());
    }

    private void drawBorder(Graphics2D g2) {
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(1));
        g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
    }

    private void drawHint(Graphics2D g2) {
        g2.setColor(lostColor);
        g2.setFont(lostFont);
        g2.drawString(hint, getInsets().left, getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 3);
    }

    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
        repaint();
    }

    public Integer getValue() {
        String text = getText();
        if (text == null || text.isEmpty() || text.equals(hint)) {
            return null;
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public void setText(String t) {
        if (t == null || t.isEmpty() || t.equals(hint)) {
            super.setText(hint);
            setFont(lostFont);
            setForeground(lostColor);
        } else {
            super.setText(t);
            setFont(gainFont);
            setForeground(gainColor);
        }
        repaint();
    }
}
