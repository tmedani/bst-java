package org.brainstorm.style;

import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;

/**
 * Flat toolbar button, for one component at a time (BstTheme.styleToolbarButton): light grey tint on hover,
 * darker tint when pressed, nothing otherwise. Same painting as FlatToggleButtonUI, without the selected state.
 * One instance per button (never shared, never installed in UIManager).
 *
 * @author Takfarinas Medani
 */
public class FlatButtonUI extends BasicButtonUI {

    /** Never shared: a new UI for each button */
    public static ComponentUI createUI(JComponent c) {
        return new FlatButtonUI();
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        FlatToggleButtonUI.paintFlatBackground(g, (AbstractButton) c);
        super.paint(g, c);
    }

    @Override
    protected void paintButtonPressed(Graphics g, AbstractButton b) {
    }

    /** Focus: thin accent outline (only if the button is focusable and has the focus) */
    @Override
    protected void paintFocus(Graphics g, AbstractButton b, Rectangle viewRect, Rectangle textRect, Rectangle iconRect) {
        FlatToggleButtonUI.paintFlatFocus(g, b);
    }

    @Override
    protected void paintText(Graphics g, AbstractButton b, Rectangle textRect, String text) {
        FlatToggleButtonUI.paintFlatText(g, b, textRect, text, getTextShiftOffset());
    }
}
