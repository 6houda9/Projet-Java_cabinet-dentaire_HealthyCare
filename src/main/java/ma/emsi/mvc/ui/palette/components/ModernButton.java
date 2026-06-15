package ma.emsi.mvc.ui.palette.components;

import ma.emsi.mvc.ui.palette.design.DesignSystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Bouton moderne avec effets 3D et animations
 */
public class ModernButton extends JButton {
    
    private Color bgColor;
    private Color hoverColor;
    private boolean isHovered = false;
    private int cornerRadius = DesignSystem.RADIUS_MD;
    
    public ModernButton(String text, Color bgColor) {
        super(text);
        this.bgColor = bgColor;
        this.hoverColor = DesignSystem.darker(bgColor, 0.15f);
        
        setFont(DesignSystem.FONT_BOLD);
        setForeground(DesignSystem.TEXT_WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(140, 42));
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                repaint();
            }
        });
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        int width = getWidth();
        int height = getHeight();
        
        Color currentColor = isHovered ? hoverColor : bgColor;
        
        // Ombre portée
        if (isHovered) {
            g2.setColor(DesignSystem.withAlpha(Color.BLACK, 0.2f));
            g2.fill(new RoundRectangle2D.Double(1, 3, width - 2, height - 2, cornerRadius, cornerRadius));
        }
        
        // Fond du bouton avec gradient
        GradientPaint gradient = new GradientPaint(
            0, 0, currentColor,
            0, height, DesignSystem.darker(currentColor, 0.1f)
        );
        g2.setPaint(gradient);
        g2.fill(new RoundRectangle2D.Double(0, 0, width, height, cornerRadius, cornerRadius));
        
        // Bordure subtile
        g2.setColor(DesignSystem.withAlpha(Color.WHITE, 0.3f));
        g2.setStroke(new BasicStroke(1));
        g2.draw(new RoundRectangle2D.Double(0.5, 0.5, width - 1, height - 1, cornerRadius, cornerRadius));
        
        g2.dispose();
        
        super.paintComponent(g);
    }
}

