package org.brainstorm.style;

import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.plaf.basic.BasicToggleButtonUI;
import java.awt.*;

/**
 * Flat toolbar toggle button, for one component at a time (BstTheme.styleToolbarToggle):
 *   - selected : soft accent fill + thin accent outline, rounded
 *   - pressed  : darker grey tint
 *   - hover    : light grey tint
 *   - otherwise: nothing behind the icon
 * Icon, text and layout are painted by BasicToggleButtonUI (unchanged); disabled text is drawn flat
 * in the look and feel's disabled color (instead of Basic's etched text).
 * One instance per button (never shared, never installed in UIManager).
 *
 * @author Takfarinas Medani
 */
public class FlatToggleButtonUI extends BasicToggleButtonUI {

    /** Never shared: a new UI for each button */
    public static ComponentUI createUI(JComponent c) {
        return new FlatToggleButtonUI();
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        paintFlatBackground(g, (AbstractButton) c);
        paintContent(g, c);
    }

    /** Icon, text and focus only */
    final void paintContent(Graphics g, JComponent c) {
        super.paint(g, c);
    }

    /** No pressed background from the parent class: painted in paint() */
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
        paintFlatText(g, b, textRect, text, getTextShiftOffset());
    }

    /**
     * Disabled + selected: the light disabled icon (the look and feel's disabled-selected icon is made darker
     * for its dark pressed background, which is not painted here)
     */
    @Override
    protected void paintIcon(Graphics g, AbstractButton b, Rectangle iconRect) {
        ButtonModel model = b.getModel();
        if (!model.isEnabled() && model.isSelected()) {
            Icon icon = b.getDisabledIcon();
            if (icon != null) {
                icon.paintIcon(b, g, iconRect.x, iconRect.y);
                return;
            }
        }
        super.paintIcon(g, b, iconRect);
    }

    // ===== Shared with FlatButtonUI =====
    /** Background shape for the current state of the button model */
    static void paintFlatBackground(Graphics g, AbstractButton b) {
        ButtonModel model = b.getModel();
        int inset = BstTheme.scale(1);
        int x = inset, y = inset;
        int w = b.getWidth() - 2 * inset, h = b.getHeight() - 2 * inset;
        int radius = BstTheme.scale(BstTheme.RADIUS_SMALL);
        boolean isPressed = model.isPressed() && model.isArmed();
        // A background color set on purpose by the application (not the look and feel's) is kept
        Color bg = b.getBackground();
        if (b.isContentAreaFilled() && (bg != null) && !(bg instanceof javax.swing.plaf.UIResource)) {
            BstTheme.paintRounded(g, x, y, w, h, radius, bg, null);
        }
        if (model.isSelected() && !b.isEnabled()) {
            // Disabled + selected: neutral grey, so it does not look active
            BstTheme.paintRounded(g, x, y, w, h, radius, BstTheme.DISABLED_SELECTED_BG, BstTheme.BORDER);
        } else if (model.isSelected()) {
            BstTheme.paintRounded(g, x, y, w, h, radius, isPressed ? BstTheme.PRESSED_BG : BstTheme.SELECTION_BG, BstTheme.SELECTION_LINE);
        } else if (isPressed) {
            BstTheme.paintRounded(g, x, y, w, h, radius, BstTheme.PRESSED_BG, null);
        } else if (model.isRollover() && b.isEnabled()) {
            BstTheme.paintRounded(g, x, y, w, h, radius, BstTheme.HOVER_BG, null);
        }
    }

    /** Focus outline, painted by BasicButtonUI only when the button has the focus and isFocusPainted() */
    static void paintFlatFocus(Graphics g, AbstractButton b) {
        int inset = BstTheme.scale(1);
        BstTheme.paintRounded(g, inset, inset, b.getWidth() - 2 * inset, b.getHeight() - 2 * inset, BstTheme.scale(BstTheme.RADIUS_SMALL), null, BstTheme.ACCENT);
    }

    /** Text: as BasicButtonUI when enabled; when disabled, flat in the look and feel's disabled color */
    static void paintFlatText(Graphics g, AbstractButton b, Rectangle textRect, String text, int shift) {
        FontMetrics fm = b.getFontMetrics(b.getFont());
        int mnemonicIndex = b.getDisplayedMnemonicIndex();
        Color color = b.isEnabled() ? b.getForeground() : UIManager.getColor("Button.disabledText");
        if (color == null) {
            color = BstTheme.TEXT_DISABLED;
        }
        g.setColor(color);
        BasicGraphicsUtils.drawStringUnderlineCharAt(g, text, mnemonicIndex,
                textRect.x + shift, textRect.y + fm.getAscent() + shift);
    }
}
