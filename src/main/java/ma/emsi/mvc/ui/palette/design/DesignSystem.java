package ma.emsi.mvc.ui.palette.design;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Système de design moderne et professionnel pour l'application
 * Inspiré des meilleures pratiques UI/UX modernes
 */
public final class DesignSystem {

    private DesignSystem() {}

    // ========== PALETTE DE COULEURS PRINCIPALE ==========
    
    // Couleurs primaires (nouvelle palette teal)
    public static final Color PRIMARY_BLUE = new Color(1, 135, 144);      // #018790
    public static final Color PRIMARY_BLUE_DARK = new Color(0, 84, 97);   // #005461
    public static final Color PRIMARY_BLUE_LIGHT = new Color(0, 183, 181); // #00B7B5
    
    // Couleurs de statut
    public static final Color SUCCESS_GREEN = new Color(46, 204, 113);
    public static final Color SUCCESS_GREEN_DARK = new Color(39, 174, 96);
    public static final Color ERROR_RED = new Color(231, 76, 60);
    public static final Color ERROR_RED_DARK = new Color(192, 57, 43);
    public static final Color WARNING_ORANGE = new Color(241, 196, 15);
    public static final Color WARNING_ORANGE_DARK = new Color(243, 156, 18);
    public static final Color INFO_PURPLE = new Color(155, 89, 182);
    public static final Color INFO_PURPLE_DARK = new Color(142, 68, 173);
    
    // Couleurs neutres
    public static final Color BG_LIGHT = new Color(244, 244, 244);       // #F4F4F4
    public static final Color BG_WHITE = Color.WHITE;
    public static final Color BG_CARD = new Color(255, 255, 255);
    
    // Couleurs de texte
    public static final Color TEXT_PRIMARY = new Color(33, 37, 41);
    public static final Color TEXT_SECONDARY = new Color(108, 117, 125);
    public static final Color TEXT_MUTED = new Color(173, 181, 189);
    public static final Color TEXT_WHITE = Color.WHITE;
    
    // Couleurs de bordure
    public static final Color BORDER_LIGHT = new Color(230, 230, 230);
    public static final Color BORDER_MEDIUM = new Color(200, 200, 200);
    
    // Ombres
    public static final Color SHADOW_LIGHT = new Color(0, 0, 0, 20);
    public static final Color SHADOW_MEDIUM = new Color(0, 0, 0, 40);
    public static final Color SHADOW_DARK = new Color(0, 0, 0, 60);
    
    // ========== TYPOGRAPHIE ==========
    
    public static final Font FONT_PRIMARY = new Font("Optima", Font.PLAIN, 14);
    public static final Font FONT_BOLD = new Font("Optima", Font.BOLD, 14);
    public static final Font FONT_TITLE_LARGE = new Font("Optima", Font.BOLD, 32);
    public static final Font FONT_TITLE_MEDIUM = new Font("Optima", Font.BOLD, 24);
    public static final Font FONT_TITLE_SMALL = new Font("Optima", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("Optima", Font.PLAIN, 16);
    public static final Font FONT_CAPTION = new Font("Optima", Font.PLAIN, 12);
    
    // ========== ESPACEMENTS ==========
    
    public static final int SPACING_XS = 4;
    public static final int SPACING_SM = 8;
    public static final int SPACING_MD = 16;
    public static final int SPACING_LG = 24;
    public static final int SPACING_XL = 32;
    
    // ========== RAYONS DE BORDURE ==========
    
    public static final int RADIUS_SM = 8;
    public static final int RADIUS_MD = 12;
    public static final int RADIUS_LG = 16;
    public static final int RADIUS_XL = 24;
    
    // ========== MÉTHODES UTILITAIRES ==========
    
    /**
     * Crée un gradient vertical
     */
    public static GradientPaint createGradient(Color start, Color end, int height) {
        return new GradientPaint(0, 0, start, 0, height, end);
    }
    
    /**
     * Crée une ombre portée pour les cartes
     */
    public static void drawCardShadow(Graphics2D g2, int x, int y, int width, int height, int radius) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(SHADOW_LIGHT);
        
        // Ombre principale
        g2.fill(new RoundRectangle2D.Double(x + 2, y + 4, width - 4, height - 4, radius, radius));
        
        // Ombre secondaire plus subtile
        g2.setColor(new Color(0, 0, 0, 10));
        g2.fill(new RoundRectangle2D.Double(x + 1, y + 2, width - 2, height - 2, radius, radius));
    }
    
    /**
     * Applique un effet de glassmorphism
     */
    public static void applyGlassmorphism(Graphics2D g2, int x, int y, int width, int height, int radius) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Fond semi-transparent
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.9f));
        g2.setColor(BG_WHITE);
        g2.fill(new RoundRectangle2D.Double(x, y, width, height, radius, radius));
        
        // Bordure subtile
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
        g2.setColor(BORDER_LIGHT);
        g2.setStroke(new BasicStroke(1));
        g2.draw(new RoundRectangle2D.Double(x, y, width, height, radius, radius));
        
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
    }
    
    /**
     * Crée une couleur avec transparence
     */
    public static Color withAlpha(Color color, float alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(alpha * 255));
    }
    
    /**
     * Crée une couleur plus claire
     */
    public static Color lighter(Color color, float factor) {
        int r = Math.min(255, (int)(color.getRed() + (255 - color.getRed()) * factor));
        int g = Math.min(255, (int)(color.getGreen() + (255 - color.getGreen()) * factor));
        int b = Math.min(255, (int)(color.getBlue() + (255 - color.getBlue()) * factor));
        return new Color(r, g, b);
    }
    
    /**
     * Crée une couleur plus foncée
     */
    public static Color darker(Color color, float factor) {
        int r = Math.max(0, (int)(color.getRed() * (1 - factor)));
        int g = Math.max(0, (int)(color.getGreen() * (1 - factor)));
        int b = Math.max(0, (int)(color.getBlue() * (1 - factor)));
        return new Color(r, g, b);
    }
}

