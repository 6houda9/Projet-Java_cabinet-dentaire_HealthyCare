package ma.emsi.mvc.ui.palette.components;

import ma.emsi.mvc.ui.palette.design.DesignSystem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Carte de statistique simple avec titre, valeur, description et design noir et blanc
 */
public class StatCard extends JPanel {
    
    private JLabel lblTitle;
    private JLabel lblValue;
    private JLabel lblDescription;
    
    public StatCard(String title, String value, String description) {
        setOpaque(false);
        setBackground(Color.WHITE);
        setBorder(new EmptyBorder(DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL, DesignSystem.SPACING_XL));
        setPreferredSize(new Dimension(250, 140));
        
        setLayout(new BorderLayout(DesignSystem.SPACING_MD, DesignSystem.SPACING_MD));
        
        // Titre
        lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Optima", Font.PLAIN, 14));
        lblTitle.setForeground(Color.BLACK);
        
        // Valeur - Police beaucoup plus grande
        lblValue = new JLabel(value);
        lblValue.setFont(new Font("Optima", Font.BOLD, 48));
        lblValue.setForeground(Color.BLACK);
        
        // Description
        lblDescription = new JLabel(description);
        lblDescription.setFont(new Font("Optima", Font.PLAIN, 12));
        lblDescription.setForeground(new Color(100, 100, 100)); // Gris foncé
        
        JPanel content = new JPanel(new BorderLayout(DesignSystem.SPACING_SM, DesignSystem.SPACING_SM));
        content.setOpaque(false);
        content.add(lblTitle, BorderLayout.NORTH);
        content.add(lblValue, BorderLayout.CENTER);
        content.add(lblDescription, BorderLayout.SOUTH);
        
        add(content, BorderLayout.CENTER);
    }
    
    public void setValue(String value) {
        lblValue.setText(value);
    }
    
    public void setTitle(String title) {
        lblTitle.setText(title);
    }
    
    public void setDescription(String description) {
        lblDescription.setText(description);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Fond blanc
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), DesignSystem.RADIUS_MD, DesignSystem.RADIUS_MD);
        
        // Bordure noire
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, DesignSystem.RADIUS_MD, DesignSystem.RADIUS_MD);
        
        // Ombre légère
        g2.setColor(new Color(0, 0, 0, 15));
        g2.fillRoundRect(2, 4, getWidth() - 4, getHeight() - 4, DesignSystem.RADIUS_MD, DesignSystem.RADIUS_MD);
        
        g2.dispose();
        super.paintComponent(g);
    }
}

