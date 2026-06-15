package ma.emsi.mvc.ui.palette.utils;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import ma.emsi.config.ApplicationContext;

public class ImageTools {

    public static String[] getEnumNames(Class<? extends Enum<?>> enumClass) {
        Enum<?>[] enumConstants = enumClass.getEnumConstants();
        if (enumConstants == null) {
            throw new IllegalArgumentException("La classe fournie n'est pas une énumération.");
        }

        String[] names = new String[enumConstants.length];
        for (int i = 0; i < enumConstants.length; i++) {
            names[i] = enumConstants[i].name();
        }

        return names;
    }

    public static ImageIcon loadIcon(String path, int w, int h) {
        // Normaliser le chemin (supprimer le / initial si présent pour ClassLoader)
        String normalizedPath = path.startsWith("/") ? path.substring(1) : path;
        
        // Essayer plusieurs approches pour trouver la ressource
        java.net.URL url = null;
        
        // 1. Essayer avec ClassLoader (méthode recommandée pour les ressources)
        url = ImageTools.class.getClassLoader().getResource(normalizedPath);
        
        // 2. Si échec, essayer avec getResource() de la classe (avec / initial)
        if (url == null) {
            url = ImageTools.class.getResource(path);
        }
        
        // 3. Si toujours null, essayer sans le / initial
        if (url == null && path.startsWith("/")) {
            url = ImageTools.class.getResource(normalizedPath);
        }
        
        // 4. Si toujours null, essayer depuis le système de fichiers (src/main/resources)
        if (url == null) {
            try {
                java.nio.file.Path sourcePath = java.nio.file.Paths.get("src/main/resources", normalizedPath);
                if (java.nio.file.Files.exists(sourcePath)) {
                    url = sourcePath.toUri().toURL();
                }
            } catch (Exception e) {
                // Ignorer les erreurs de système de fichiers
            }
        }
        
        // 5. Si toujours null, essayer depuis target/classes
        if (url == null) {
            try {
                java.nio.file.Path targetPath = java.nio.file.Paths.get("target/classes", normalizedPath);
                if (java.nio.file.Files.exists(targetPath)) {
                    url = targetPath.toUri().toURL();
                }
            } catch (Exception e) {
                // Ignorer les erreurs de système de fichiers
            }
        }
        
        if (url == null) {
            // Si toujours null, créer une icône vide pour éviter le crash de l'application
            System.err.println("⚠️ ATTENTION: Ressource introuvable: " + path);
            System.err.println("   Chemins essayés:");
            System.err.println("   - ClassLoader: " + normalizedPath);
            System.err.println("   - Class.getResource: " + path);
            System.err.println("   - Fichier système: src/main/resources/" + normalizedPath);
            System.err.println("   - Fichier système: target/classes/" + normalizedPath);
            System.err.println("   → Création d'une icône de substitution");
            
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Fond gris clair
            g.setColor(new Color(240, 240, 240));
            g.fillRect(0, 0, w, h);
            
            // Bordure grise
            g.setColor(new Color(200, 200, 200));
            g.drawRect(0, 0, w-1, h-1);
            
            // Icône "?" au centre
            g.setColor(new Color(150, 150, 150));
            g.setFont(new Font("Arial", Font.BOLD, w/3));
            FontMetrics fm = g.getFontMetrics();
            String text = "?";
            int textX = (w - fm.stringWidth(text)) / 2;
            int textY = (h - fm.getHeight()) / 2 + fm.getAscent();
            g.drawString(text, textX, textY);
            
            g.dispose();
            return new ImageIcon(img);
        }
        
        // Charger et redimensionner l'image
        Image img = new ImageIcon(url).getImage()
                .getScaledInstance(w, h, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    public static ImageIcon resizeImageIcon(ImageIcon originalIcon, int newWidth, int newHeight) {

        Image originalImage = originalIcon.getImage(); // Récupérer l'image de l'ImageIcon
        Image resizedImage = originalImage.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH); // Redimensionner
        return new ImageIcon(resizedImage); // Retourner une nouvelle ImageIcon
    }

    public static ImageIcon loadAvatarFromProfilePath(String storedPath, int w, int h) {
        if (storedPath == null || storedPath.isBlank()) return null;

        // si absolu
        java.nio.file.Path p = java.nio.file.Paths.get(storedPath);
        if (p.isAbsolute() && java.nio.file.Files.exists(p)) {
            return new ImageIcon(new ImageIcon(p.toString()).getImage().getScaledInstance(w, h, java.awt.Image.SCALE_SMOOTH));
        }

        // relatif: on lit profile.avatars.dir via ApplicationContext
        String dir = ApplicationContext.getInstance()
                .getProperty("profile.avatars.dir", "data/avatars");

        String fn = storedPath.replace("\\", "/");
        if (fn.contains("/")) fn = fn.substring(fn.lastIndexOf('/') + 1);

        java.nio.file.Path file = java.nio.file.Paths.get(dir).resolve(fn);
        if (!java.nio.file.Files.exists(file)) return null;

        return new ImageIcon(new ImageIcon(file.toString()).getImage().getScaledInstance(w, h, java.awt.Image.SCALE_SMOOTH));
    }


    public static Image scaleImage(Image source, int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = (Graphics2D) img.getGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(source, 0, 0, width, height, null);
        g.dispose();
        return img;
    }
    public static Image scaleImage(Image source, int size) {
        int width = source.getWidth(null);
        int height = source.getHeight(null);
        double f = 0;
        if (width < height) {//portrait
            f = (double) height / (double) width;
            width = (int) (size / f);
            height = size;
        } else {//paysage
            f = (double) width / (double) height;
            width = size;
            height = (int) (size / f);
        }
        return scaleImage(source, width, height);
    }

    //avec un facteur (<1 pour rétrécir, >1 pour agrandir):
    public static Image scaleImage(final Image source, final double factor) {
        int width = (int) (source.getWidth(null) * factor);
        int height = (int) (source.getHeight(null) * factor);
        return scaleImage(source, width, height);
    }



    public static Color getDominantColor(ImageIcon icon) {
        // Convertir l'ImageIcon en BufferedImage
        Image img = icon.getImage();
        BufferedImage bufferedImage = new BufferedImage(img.getWidth(null), img.getHeight(null), BufferedImage.TYPE_INT_RGB);
        Graphics g = bufferedImage.getGraphics();
        g.drawImage(img, 0, 0, null);
        g.dispose();

        // Analyser les pixels pour déterminer la couleur dominante
        int red = 0, green = 0, blue = 0, pixelCount = 0;

        for (int x = 0; x < bufferedImage.getWidth(); x++) {
            for (int y = 0; y < bufferedImage.getHeight(); y++) {
                int rgb = bufferedImage.getRGB(x, y);
                Color color = new Color(rgb);

                // Ignorer les pixels très sombres ou très clairs (optionnel)
                if (isSignificantColor(color)) {
                    red += color.getRed();
                    green += color.getGreen();
                    blue += color.getBlue();
                    pixelCount++;
                }
            }
        }

        // Éviter la division par zéro
        if (pixelCount == 0) return Color.GRAY;

        // Calculer la couleur moyenne
        red /= pixelCount;
        green /= pixelCount;
        blue /= pixelCount;

        // Augmenter la luminosité de la couleur (ajuster selon vos besoins)
        float[] hsb = Color.RGBtoHSB(red, green, blue, null);
        hsb[2] = Math.min(1.0f, hsb[2] + 0.2f); // Augmenter la luminosité (Value)
        return Color.getHSBColor(hsb[0], hsb[1], hsb[2]);
    }

    private static boolean isSignificantColor(Color color) {
        // Ignorer les couleurs trop sombres ou trop claires
        int brightness = (color.getRed() + color.getGreen() + color.getBlue()) / 3;
        return brightness > 30 && brightness < 130;
    }

    public static ImageIcon applyColorOverlay(ImageIcon icon, Color overlayColor, float alpha) {
        if (icon == null || icon.getIconWidth() <= 0 || icon.getIconHeight() <= 0) return icon;

        // Clamp alpha to [0..1]
        alpha = Math.max(0f, Math.min(1f, alpha));

        int w = icon.getIconWidth();
        int h = icon.getIconHeight();

        BufferedImage src = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = src.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(icon.getImage(), 0, 0, null);

        g.setComposite(AlphaComposite.SrcAtop.derive(alpha));
        g.setColor(overlayColor);
        g.fillRect(0, 0, w, h);

        g.dispose();
        return new ImageIcon(src);
    }

}
