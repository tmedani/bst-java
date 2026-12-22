package org.brainstorm.list;

import javax.swing.*;
import java.awt.*;
import org.brainstorm.style.BstTheme;
import org.brainstorm.style.HoverTracker;

/**
 * @author Francois Tadel
 */
public class BstProcessListRenderer implements ListCellRenderer {
    protected Font jFont;
    protected int panelHeight;
       
    public BstProcessListRenderer(int fontSize, int panelHeight){
        jFont = new Font("Dialog", java.awt.Font.PLAIN, fontSize);
        this.panelHeight = panelHeight;
    }

    public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        //JLabel label = (JLabel) defaultRenderer.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        // Get list item
        BstListItem item = (BstListItem) value;
        // Panel container
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(10, panelHeight));
        // Left label: Name
        JLabel labelLeft = new JLabel(item.getName());
        labelLeft.setOpaque(false);
        labelLeft.setFont(jFont);
        panel.add(labelLeft, BorderLayout.WEST);
        // Right label: Type
        JLabel labelRight = new JLabel(item.getType());
        labelRight.setOpaque(false);
        labelRight.setFont(jFont);
        panel.add(labelRight, BorderLayout.EAST);

        // Selection border
        if (isSelected){
            //renderer.setBorder(label.getBorder());
            if (BstTheme.isEnabled()){
                // Style: rounded soft selection (same insets as the former 1 px line + 11 px padding)
                panel.setOpaque(false);
                panel.setBorder(BorderFactory.createCompoundBorder(BstTheme.createSelectionBorder(new Insets(1,1,1,1)),
                                                                   BorderFactory.createEmptyBorder(0,11,0,11)));
                panel.setBackground(BstTheme.SELECTION_BG);
                labelLeft.setForeground(BstTheme.SELECTION_TEXT);
                labelRight.setForeground(BstTheme.SELECTION_TEXT);
            }else{
                panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(99, 130, 191)),
                                                                   BorderFactory.createEmptyBorder(0,11,0,11)));
                panel.setBackground(new Color(184, 207, 229));
                labelLeft.setForeground(new Color(51, 51, 51));
                labelRight.setForeground(new Color(51, 51, 51));
            }
        }else{
            panel.setBorder(BorderFactory.createEmptyBorder(0,12,0,12));
            panel.setBackground(new Color(255,255,255));
            labelLeft.setForeground(new Color(0, 0, 0));
            labelRight.setForeground(new Color(0, 0, 0));
            // Style: hover tint (theme on only: the tracker is not installed when it is off)
            HoverTracker.install(list);
            if (list.isEnabled() && (HoverTracker.getHoverIndex(list) == index)){
                panel.setOpaque(false);
                panel.setBorder(BorderFactory.createCompoundBorder(BstTheme.createHoverBorder(new Insets(0,0,0,0)),
                                                                   BorderFactory.createEmptyBorder(0,12,0,12)));
            }
        }
        return panel;
    }
}