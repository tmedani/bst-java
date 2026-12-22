package org.brainstorm.style;

import javax.swing.*;
import java.awt.*;

/**
 * Framed on/off button (Sulci, Edge, Left...), for one component at a time (BstTheme.styleToggle):
 *   - on       : soft accent fill, same as the selected rows and toolbar toggles
 *   - on, disabled: neutral grey
 *   - pressed / hover: light tints
 *   - off      : background color of the button
 * The frame is the button's own RoundedBorder, which uses the accent line while the button is on.
 * A background color set by the application is kept in all states.
 *
 * @author Takfarinas Medani
 */
public class FramedToggleButtonUI extends FlatToggleButtonUI {

    @Override
    public void paint(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;
        ButtonModel model = b.getModel();
        Color bg = b.getBackground();
        boolean isDefault = (bg == null) || (bg instanceof javax.swing.plaf.UIResource) || bg.equals(BstTheme.SURFACE);
        if (isDefault && b.isContentAreaFilled()) {
            Color fill = null;
            if (model.isSelected() && !b.isEnabled()) {
                fill = BstTheme.DISABLED_SELECTED_BG;
            } else if (model.isPressed() && model.isArmed()) {
                fill = BstTheme.PRESSED_BG;
            } else if (model.isSelected()) {
                fill = BstTheme.SELECTION_BG;
            } else if (model.isRollover() && b.isEnabled()) {
                fill = BstTheme.HOVER_BG;
            }
            if (fill != null) {
                BstTheme.paintRounded(g, 0, 0, b.getWidth(), b.getHeight(), BstTheme.scale(BstTheme.RADIUS), fill, null);
            }
        }
        paintContent(g, c);
    }
}
