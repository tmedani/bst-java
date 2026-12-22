package org.brainstorm.list;

import javax.swing.*;
import java.awt.*;
import org.brainstorm.style.BstTheme;
import org.brainstorm.style.HoverTracker;

/**
 * Selection and hover look shared by the list renderers based on DefaultListCellRenderer
 * (BstStringListRenderer, BstColorListRenderer, BstCheckListRenderer). Style only.
 *
 * @author Takfarinas Medani
 */
final class BstListStyle {
    private BstListStyle() {}

    /**
     * Paint a selected or hovered list item as a rounded soft shape instead of the look and feel's plain fill.
     * The item keeps its insets (so its layout does not change): its current border is replaced by a
     * border of the same insets that paints the shape, and the item becomes non-opaque.
     * Disabled lists, and all lists when the theme is off (BstTheme.isEnabled), keep the original look.
     *
     * @param cell        component returned to the list
     * @param reusedLabel DefaultListCellRenderer label, if the cell is that reused label (its opacity is reset), else null
     * @return true if a selection or hover shape was applied
     */
    static boolean style(JComponent cell, JLabel reusedLabel, JList list, int index, boolean isSelected) {
        if (reusedLabel instanceof Label) {
            ((Label) reusedLabel).m_shape = Label.NONE;
            reusedLabel.setOpaque(true);   // DefaultListCellRenderer default (the label is reused for every item)
        }
        if (!BstTheme.isEnabled() || (cell == null) || (list == null) || !list.isEnabled()) {
            return false;
        }
        HoverTracker.install(list);
        boolean isHover = !isSelected && (index >= 0) && (HoverTracker.getHoverIndex(list) == index);
        if (!isSelected && !isHover) {
            return false;
        }
        cell.setOpaque(false);
        if (cell instanceof Label) {
            // Label: its text is painted in paintComponent, so the shape is painted there first (border unchanged)
            ((Label) cell).m_shape = isSelected ? Label.SELECTED : Label.HOVER;
        } else {
            // Panel: the border is painted before the children, so a border of the same insets paints the shape
            Insets ins = cell.getInsets();
            cell.setBorder(isSelected ? BstTheme.createSelectionBorder(ins) : BstTheme.createHoverBorder(ins));
        }
        if (isSelected) {
            cell.setForeground(BstTheme.SELECTION_TEXT);
        }
        return true;
    }

    /** DefaultListCellRenderer that paints the rounded selection / hover shape below its text */
    static class Label extends DefaultListCellRenderer {
        static final int NONE = 0, SELECTED = 1, HOVER = 2;
        int m_shape = NONE;

        @Override
        protected void paintComponent(Graphics g) {
            if (m_shape != NONE) {
                int gap = BstTheme.scale(1);
                int h = getHeight();
                int y = (h > 4 * gap) ? gap : 0;
                if (m_shape == SELECTED) {
                    BstTheme.paintSelection(g, 0, y, getWidth(), h - 2 * y);
                } else {
                    BstTheme.paintHover(g, 0, y, getWidth(), h - 2 * y);
                }
            }
            super.paintComponent(g);
        }
    }
}
