package ma.emsi.mvc.ui.palette.components;

import ma.emsi.mvc.ui.palette.design.DesignSystem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Carte moderne avec ombre portée et effets visuels
 */
public class ModernCard extends JPanel {
    
    private Color accentColor;
    private boolean showShadow = true;
    private int cornerRadius = DesignSystem.RADIUS_MD;
    
    public ModernCard() {
        setOpaque(false);
        setBackground(DesignSystem.BG_CARD);
    }
    
    public ModernCard(Color accentColor) {
        this();
        this.accentColor = accentColor;
    }
    
    public void setAccentColor(Color accentColor) {
        this.accentColor = accentColor;
        repaint();
    }
    
    public void setShowShadow(boolean showShadow) {
        this.showShadow = showShadow;
        repaint();
    }
    
    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        int width = getWidth();
        int height = getHeight();
        
        // Ombre portée
        if (showShadow) {
            g2.setColor(DesignSystem.SHADOW_LIGHT);
            g2.fill(new RoundRectangle2D.Double(2, 4, width - 4, height - 4, cornerRadius, cornerRadius));
        }
        
        // Fond de la carte
        g2.setColor(getBackground());
        g2.fill(new RoundRectangle2D.Double(0, 0, width, height, cornerRadius, cornerRadius));
        
        // Bordure accent colorée à gauche
        if (accentColor != null) {
            g2.setColor(accentColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, 4, height, cornerRadius, cornerRadius));
        }
        
        // Bordure subtile
        g2.setColor(DesignSystem.BORDER_LIGHT);
        g2.setStroke(new BasicStroke(1));
        g2.draw(new RoundRectangle2D.Double(0.5, 0.5, width - 1, height - 1, cornerRadius, cornerRadius));
        
        g2.dispose();
        super.paintComponent(g);
    }
}

