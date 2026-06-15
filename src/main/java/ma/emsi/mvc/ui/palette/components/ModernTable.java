package ma.emsi.mvc.ui.palette.components;

import ma.emsi.mvc.ui.palette.design.DesignSystem;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Table moderne avec en-têtes stylisés et effets hover
 */
public class ModernTable extends JTable {
    
    public ModernTable() {
        super();
        setupModernStyle();
    }
    
    public ModernTable(javax.swing.table.TableModel model) {
        super(model);
        setupModernStyle();
    }
    
    private void setupModernStyle() {
        setFont(DesignSystem.FONT_PRIMARY);
        setRowHeight(48);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setSelectionBackground(DesignSystem.withAlpha(DesignSystem.PRIMARY_BLUE, 0.15f));
        setSelectionForeground(DesignSystem.TEXT_PRIMARY);
        setGridColor(DesignSystem.BORDER_LIGHT);
        setShowGrid(true);
        setIntercellSpacing(new Dimension(0, 0));
        
        // En-tête moderne
        JTableHeader header = getTableHeader();
        header.setFont(DesignSystem.FONT_BOLD);
        header.setBackground(DesignSystem.PRIMARY_BLUE);
        header.setForeground(DesignSystem.TEXT_WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setReorderingAllowed(false);
        
        // Renderer personnalisé pour les cellules
        setDefaultRenderer(Object.class, new ModernTableCellRenderer());
    }
    
    /**
     * Renderer moderne pour les cellules
     */
    private static class ModernTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (isSelected) {
                c.setBackground(DesignSystem.withAlpha(DesignSystem.PRIMARY_BLUE, 0.15f));
                c.setForeground(DesignSystem.TEXT_PRIMARY);
            } else {
                c.setBackground(row % 2 == 0 ? DesignSystem.BG_WHITE : DesignSystem.BG_LIGHT);
                c.setForeground(DesignSystem.TEXT_PRIMARY);
            }
            
            setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            return c;
        }
    }
}

