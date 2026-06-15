package ma.emsi.mvc.ui.palette.menu;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

public class MyMenuBar extends JMenuBar {

    // Color palette
    private static final Color MENU_BG = new Color(244, 244, 244);      // #F4F4F4
    private static final Color MENU_FG = new Color(0, 84, 97);          // #005461
    private static final Color MENU_HOVER_BG = new Color(0, 183, 181);  // #00B7B5

    private static final Font MENU_FONT = new Font("Optima", Font.PLAIN, 12);

    public MyMenuBar(ActionListener onLogout, ActionListener onExit) {
        setBackground(MENU_BG);
        setBorder(new EmptyBorder(2, 6, 2, 6));

        JMenu sessionMenu = buildMenu("Session");

        JMenuItem logout = buildMenuItem("Déconnexion", onLogout);
        JMenuItem exit = buildMenuItem("Quitter", onExit);

        sessionMenu.add(logout);
        sessionMenu.addSeparator();
        sessionMenu.add(exit);

        add(sessionMenu);
    }

    private JMenu buildMenu(String text) {
        JMenu menu = new JMenu(text);
        menu.setFont(MENU_FONT);
        menu.setForeground(MENU_FG);
        menu.setOpaque(true);
        menu.setBackground(MENU_BG);
        menu.getPopupMenu().setBackground(MENU_BG);
        return menu;
    }

    private JMenuItem buildMenuItem(String text, ActionListener action) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(MENU_FONT);
        item.setForeground(MENU_FG);
        item.setOpaque(true);
        item.setBackground(MENU_BG);
        item.setBorder(new EmptyBorder(4, 8, 4, 8));
        item.addActionListener(action);

        // Simple hover effect
        item.addChangeListener(e -> {
            ButtonModel model = item.getModel();
            if (model.isArmed() || model.isSelected()) {
                item.setBackground(MENU_HOVER_BG);
                item.setForeground(Color.WHITE);
            } else {
                item.setBackground(MENU_BG);
                item.setForeground(MENU_FG);
            }
        });

        return item;
    }
}
