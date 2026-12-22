package org.brainstorm.style;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Shared colors, sizes and helpers of the optional Brainstorm interface theme (style only).
 *
 * <p>The theme has two parts that work together: the MATLAB function toolbox/gui/gui_theme.m in
 * Brainstorm, which styles the windows created from MATLAB, and this package, which styles what is
 * painted in Java (database tree, lists, toolbar buttons, rounded borders, segmented tabs).
 *
 * <p>The Java part is off by default ({@link #isEnabled()}): with it off, the trees, lists and toolbars
 * keep their original look, so this jar can be used with a Brainstorm version that does not have the
 * theme. gui_theme.m turns it on at startup, before the trees and lists are created, when the user's
 * theme preference is on (turned off with gui_theme('SetEnabled', 0) and a restart).
 *
 * <p>All sizes are given at 100% and scaled with Brainstorm's interface scaling
 * ({@link #setInterfaceScaling(float)}, called by BstTree, which is created when Brainstorm starts).
 * Nothing here changes the look and feel or UIManager: every helper works on one component.
 * Colors: one accent, neutral cool greys, and the semantic red / green of the original renderers;
 * radius scale 4 (small items) / 6 (controls) / 8 (cards).
 *
 * @author Takfarinas Medani
 */
public final class BstTheme {
    private BstTheme() {}

    // ===== PALETTE =====
    /** Accent (same as the MATLAB-side palette): 6.8:1 on white */
    public static final Color ACCENT          = new Color(13, 82, 204);
    /** Selected row / item background (accent at about 15% on white) */
    public static final Color SELECTION_BG    = new Color(217, 230, 250);
    /** Selected row / item outline (accent at about 45% on white) */
    public static final Color SELECTION_LINE  = new Color( 80, 124, 204);
    /** Text on a selected row (dark, 13:1 on SELECTION_BG) */
    public static final Color SELECTION_TEXT  = new Color(17, 24, 39);
    /** Hovered row / item background */
    public static final Color HOVER_BG        = new Color(232, 237, 245);
    /** Pressed toggle / button background */
    public static final Color PRESSED_BG      = new Color(222, 228, 238);
    /** Selected but disabled toggle background (neutral) */
    public static final Color DISABLED_SELECTED_BG = new Color(228, 231, 236);
    /** Regular text */
    public static final Color TEXT            = new Color(31, 41, 55);
    /** Secondary text (unselected tabs, hints): 7.0:1 on CANVAS, 6.2:1 on TAB_TRACK */
    public static final Color TEXT_SECONDARY  = new Color(75, 85, 99);
    /** Window background: light cool grey, lighter than the look-and-feel panel grey */
    public static final Color CANVAS          = new Color(250, 251, 252);
    /** Surfaces: lists, trees, fields, selected tab */
    public static final Color SURFACE         = new Color(255, 255, 255);
    /** Track behind segmented tabs */
    public static final Color TAB_TRACK       = new Color(228, 232, 238);
    /** Hovered (unselected) tab */
    public static final Color TAB_HOVER       = new Color(240, 243, 247);
    /** Thin frames */
    public static final Color BORDER          = new Color(214, 218, 224);
    /** Stronger frames (tooltips, swatch outlines) */
    public static final Color BORDER_STRONG   = new Color(128, 136, 150);
    /** Tooltip background */
    public static final Color TOOLTIP_BG      = new Color(252, 252, 253);
    /** Semantic colors, unchanged from the original renderers */
    public static final Color TEXT_BAD        = new Color(200, 0, 0);
    public static final Color TEXT_MARKED     = new Color(0, 150, 0);
    /** Marked (green) text on a selected row: darker, 4.5:1 on SELECTION_BG */
    public static final Color TEXT_MARKED_SELECTED = new Color(0, 120, 0);
    public static final Color TEXT_DISABLED   = new Color(150, 150, 150);

    // ===== SIZES (at 100%) =====
    /** Minimum height of a tree row */
    public static final int ROW_HEIGHT        = 22;
    /** Corner radius of controls and selection shapes (radius scale: 4 / 6 / 8) */
    public static final int RADIUS            = 6;
    /** Corner radius of small items (toolbar button hover, chips) */
    public static final int RADIUS_SMALL      = 4;
    /** Corner radius of cards (database explorer, section frames, tab track) */
    public static final int RADIUS_CARD       = 8;
    /** Extra room after a tree label (keeps the last letter clear of the row edge) */
    public static final int LABEL_PAD_RIGHT   = 4;

    // ===== ON / OFF =====
    private static volatile boolean s_enabled = false;

    /**
     * True when the theme is on. Off by default: the trees, lists and toolbar buttons then keep their
     * original look and the style* helpers do nothing. Turned on by Brainstorm (gui_theme.m) at startup.
     */
    public static boolean isEnabled() {
        return s_enabled;
    }
    /** Turn the theme on or off. Set it before the trees and lists are created (no effect on existing ones). */
    public static void setEnabled(boolean isOn) {
        s_enabled = isOn;
    }

    // ===== INTERFACE SCALING =====
    private static float s_scaling = 1.0f;

    /** Set Brainstorm's interface scaling (1 = 100%). Ignored if not a positive number. */
    public static void setInterfaceScaling(float scaling) {
        if ((scaling > 0) && !Float.isNaN(scaling) && !Float.isInfinite(scaling)) {
            s_scaling = scaling;
        }
    }
    public static float getInterfaceScaling() {
        return s_scaling;
    }
    /** Scale a size given at 100% (never below 1 for a positive input) */
    public static int scale(int px) {
        if (px <= 0) {
            return px;
        }
        return Math.max(1, Math.round(px * s_scaling));
    }

    // ===== LOOK AND FEEL DETECTION (read only) =====
    private static String lafId() {
        LookAndFeel laf = UIManager.getLookAndFeel();
        return (laf == null) ? "" : String.valueOf(laf.getID());
    }
    /** macOS Aqua */
    public static boolean isAqua() {
        return "Aqua".equals(lafId());
    }
    /** Windows (or Windows Classic) look and feel */
    public static boolean isWindows() {
        return lafId().startsWith("Windows");
    }
    /** A native look and feel that already draws modern controls (Aqua, Windows): leave its controls alone */
    public static boolean isNativeLook() {
        return isAqua() || isWindows();
    }

    // ===== PAINT HELPERS =====
    /** Antialiased copy of a graphics context (dispose it after use) */
    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    /**
     * Paint a rounded shape with a fill and an optional 1 px outline (scaled).
     * (x,y,w,h) is the outer box of the shape; radius is already scaled.
     */
    public static void paintRounded(Graphics g, int x, int y, int w, int h, int radius, Color fill, Color line) {
        if ((w <= 0) || (h <= 0)) {
            return;
        }
        Graphics2D g2 = smooth(g);
        try {
            int arc = 2 * Math.max(0, radius);
            if (fill != null) {
                g2.setColor(fill);
                g2.fillRoundRect(x, y, w, h, arc, arc);
            }
            if (line != null) {
                float t = Math.max(1f, Math.round(s_scaling));
                g2.setStroke(new BasicStroke(t));
                g2.setColor(line);
                float o = t / 2f;
                g2.draw(new java.awt.geom.RoundRectangle2D.Float(x + o, y + o, w - t, h - t, Math.max(0, arc - t), Math.max(0, arc - t)));
            }
        } finally {
            g2.dispose();
        }
    }

    /** Selection shape used by trees and lists */
    public static void paintSelection(Graphics g, int x, int y, int w, int h) {
        paintRounded(g, x, y, w, h, scale(RADIUS), SELECTION_BG, SELECTION_LINE);
    }
    /** Hover shape used by trees and lists */
    public static void paintHover(Graphics g, int x, int y, int w, int h) {
        paintRounded(g, x, y, w, h, scale(RADIUS), HOVER_BG, null);
    }

    // ===== COMPONENT HELPERS (one component at a time, never global) =====
    /**
     * Flat look for a toolbar toggle button: soft accent fill when selected, light tint on hover and press.
     * Only on cross-platform looks (JGoodies Plastic on Linux, Metal...): Aqua and Windows keep their native toggles.
     * The button keeps its size: its current insets are kept as an empty border.
     * @return true if the flat look was applied
     */
    public static boolean styleToolbarToggle(AbstractButton button) {
        if (!s_enabled || !(button instanceof JToggleButton)) {
            return false;
        }
        return styleFlat(button, new FlatToggleButtonUI());
    }

    /**
     * Flat look for a toolbar button (not a toggle): light tint on hover and press, same rules as styleToolbarToggle.
     * @return true if the flat look was applied
     */
    public static boolean styleToolbarButton(AbstractButton button) {
        if (!s_enabled || !(button instanceof JButton)) {
            return false;
        }
        return styleFlat(button, new FlatButtonUI());
    }

    /**
     * Framed on/off button: soft accent fill and accent frame when it is on. Call it after setting its RoundedBorder.
     * Same rules as styleToolbarToggle; the border, margin and size of the button are not changed.
     * @return true if the style was applied
     */
    public static boolean styleToggle(AbstractButton button) {
        if (!s_enabled || !(button instanceof JToggleButton) || (button instanceof JCheckBox) || (button instanceof JRadioButton) || isNativeLook()) {
            return false;
        }
        try {
            button.setUI(new FramedToggleButtonUI());
            button.setRolloverEnabled(true);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }
    /** Enabled on/off button styled with styleToggle, currently on */
    static boolean isToggleOn(Component c) {
        return (c instanceof JToggleButton) && (((JToggleButton) c).getUI() instanceof FramedToggleButtonUI)
                && c.isEnabled() && ((JToggleButton) c).isSelected();
    }

    /**
     * White check box, same size as the look and feel's. Not on Aqua and Windows, and never if the application set an icon.
     * @return true if the style was applied
     */
    public static boolean styleCheckBox(AbstractButton button) {
        if (!s_enabled || !(button instanceof JCheckBox) || isNativeLook() || (button.getIcon() != null)) {
            return false;
        }
        Icon lafIcon = UIManager.getIcon("CheckBox.icon");
        if ((lafIcon == null) || (lafIcon.getIconWidth() < 8) || (lafIcon.getIconHeight() < 8)) {
            return false;
        }
        button.setIcon(new CheckBoxIcon(lafIcon.getIconWidth(), lafIcon.getIconHeight()));
        return true;
    }

    private static boolean styleFlat(AbstractButton button, javax.swing.plaf.ButtonUI flatUI) {
        if ((button == null) || isNativeLook()) {
            return false;
        }
        try {
            // The button keeps the insets of its current border (which include its margin, also when the
            // margin is changed later), but that border is no longer painted
            Border lafBorder = button.getBorder();
            // Styled again: keep the original border, not a chain of wrappers
            if (lafBorder instanceof InsetsOnlyBorder) {
                lafBorder = ((InsetsOnlyBorder) lafBorder).m_ref;
            }
            Insets ins = button.getInsets();
            button.setUI(flatUI);
            // UIResource borders: if updateUI() is called later, the look and feel installs its own border again
            button.setBorder((lafBorder != null) ? new InsetsOnlyBorder(lafBorder) : new javax.swing.plaf.BorderUIResource.EmptyBorderUIResource(ins.top, ins.left, ins.bottom, ins.right));
            button.setRolloverEnabled(true);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Border with the insets of another border, painting nothing (flat buttons keep their exact size) */
    static final class InsetsOnlyBorder implements Border, javax.swing.plaf.UIResource {
        private final Border m_ref;
        InsetsOnlyBorder(Border ref) {
            m_ref = ref;
        }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        }
        public Insets getBorderInsets(Component c) {
            try {
                return m_ref.getBorderInsets(c);
            } catch (Throwable t) {
                return new Insets(0, 0, 0, 0);
            }
        }
        public boolean isBorderOpaque() {
            return false;
        }
    }

    /**
     * Border that paints the rounded selection shape of a list item (use it on a non-opaque cell).
     * The insets are given in final pixels, so a cell keeps exactly the same layout as before.
     */
    public static Border createSelectionBorder(Insets insets) {
        return new RoundedBorder(SELECTION_LINE, SELECTION_BG, RADIUS, 1, insets, scale(1));
    }
    /** Border that paints the rounded hover shape of a list item (use it on a non-opaque cell) */
    public static Border createHoverBorder(Insets insets) {
        return new RoundedBorder(null, HOVER_BG, RADIUS, 1, insets, scale(1));
    }

    /** Rounded 1 px frame (scaled radius), same insets as a 1 px LineBorder */
    public static Border createRoundedBorder(Color line) {
        return new RoundedBorder(line, RADIUS);
    }
}
