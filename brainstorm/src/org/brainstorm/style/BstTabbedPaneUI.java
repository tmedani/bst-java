package org.brainstorm.style;

import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.UIResource;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;

/**
 * Segmented ("pill") tabs for one JTabbedPane (style only).
 *
 * - The tabs of each run sit on a rounded track; the selected tab is a white rounded pill with a thin
 *   outline and an accent title; the tab under the mouse gets a light tint. No 3D tab borders and no
 *   content border (the panels below sit directly on the window background).
 * - Titles, icons, tab components (e.g. the "+" button), order, enabled states, mnemonics, wrapping and
 *   selection are the standard Swing ones (BasicTabbedPaneUI): only the painting and the tab insets change.
 * - A title color set on purpose with setForegroundAt (e.g. a red tab) is painted as is; black is treated
 *   as the default color (Brainstorm uses black to reset a tab).
 * - Installed on one component with {@link #install(JTabbedPane)}, never through UIManager. Only on
 *   cross-platform looks (JGoodies Plastic, Metal...): Aqua and Windows keep their native tabs.
 * - Sizes are given at 100% and scaled with BstTheme's interface scaling.
 *
 * @author Takfarinas Medani
 */
public class BstTabbedPaneUI extends BasicTabbedPaneUI {
    /** Client property set on a tabbed pane that uses this UI */
    public static final String KEY = "BstTabbedPaneUI";

    // Sizes at 100%
    private static final int PAD_X      = 5;   // text to pill edge
    private static final int PAD_Y      = 3;
    private static final int AREA_SIDE  = 2;   // track to the pane edge
    private static final int AREA_EDGE  = 4;   // track to the outer edge (top for TOP tabs)
    private static final int AREA_INNER = 3;   // track to the content
    private static final int TRACK_PAD  = 2;   // track around the tabs
    private static final int GAP        = 1;   // between two tabs (pill shapes do not touch)

    /**
     * Install the segmented tabs on one tabbed pane. Returns false (nothing changed) on Aqua / Windows,
     * or if anything fails (the previous UI is restored).
     */
    public static boolean install(JTabbedPane tabPane) {
        if (!BstTheme.isEnabled() || (tabPane == null) || BstTheme.isNativeLook()) {
            return false;
        }
        if (tabPane.getUI() instanceof BstTabbedPaneUI) {
            return true;
        }
        javax.swing.plaf.TabbedPaneUI oldUI = tabPane.getUI();
        // Some look and feels written before Java 6 (JGoodies Plastic 2.0) do not remove the container of the
        // tab components (e.g. Brainstorm's "+" button) when their UI is uninstalled, and moving a component
        // out of that orphan container fails. So the tab components are detached first (through the old UI),
        // the orphan container is removed, the new UI is installed, and the same components are attached again.
        int n = tabPane.getTabCount();
        Component[] tabComps = new Component[n];
        boolean isOk = false;
        try {
            for (int i = 0; i < n; i++) {
                tabComps[i] = tabPane.getTabComponentAt(i);
                if (tabComps[i] != null) {
                    tabPane.setTabComponentAt(i, null);
                }
            }
            removeOrphans(tabPane);
            tabPane.setUI(new BstTabbedPaneUI());
            isOk = true;
        } catch (Throwable t) {
            try {
                tabPane.setUI(oldUI);
            } catch (Throwable t2) {
                // nothing more to do
            }
        } finally {
            try {
                removeOrphans(tabPane);
                for (int i = 0; (i < n) && (i < tabPane.getTabCount()); i++) {
                    if ((tabComps[i] != null) && (tabPane.getTabComponentAt(i) == null)) {
                        tabPane.setTabComponentAt(i, tabComps[i]);
                    }
                }
            } catch (Throwable t3) {
                isOk = false;
            }
        }
        if (isOk) {
            tabPane.putClientProperty(KEY, Boolean.TRUE);
        }
        tabPane.revalidate();
        tabPane.repaint();
        return isOk && (tabPane.getUI() instanceof BstTabbedPaneUI);
    }

    /** Remove the children owned by no tab and by no current UI container (empty UIResource containers) */
    private static void removeOrphans(JTabbedPane tabPane) {
        for (Component child : tabPane.getComponents()) {
            // Buttons are never orphans: the scroll arrows of SCROLL_TAB_LAYOUT are empty UIResource buttons
            if ((child instanceof UIResource) && (child instanceof Container) && !(child instanceof javax.swing.AbstractButton)
                    && (tabPane.indexOfComponent(child) < 0)
                    && (((Container) child).getComponentCount() == 0)) {
                tabPane.remove(child);
            }
        }
    }

    /** True if the tabbed pane is painted by this class */
    public static boolean isInstalled(JTabbedPane tabPane) {
        return (tabPane != null) && (tabPane.getUI() instanceof BstTabbedPaneUI);
    }

    @Override
    protected void installDefaults() {
        super.installDefaults();
        int s = BstTheme.scale(PAD_X);
        tabInsets = new Insets(BstTheme.scale(PAD_Y), s, BstTheme.scale(PAD_Y), s);
        selectedTabPadInsets = new Insets(0, 0, 0, 0);
        tabRunOverlay = 0;
        textIconGap = BstTheme.scale(4);
        updateAreaInsets();
        // Window background behind the track (only if not set on purpose)
        if ((tabPane.getBackground() == null) || (tabPane.getBackground() instanceof UIResource)) {
            tabPane.setBackground(new ColorUIResource(BstTheme.CANVAS));
        }
    }

    private void updateAreaInsets() {
        int side = BstTheme.scale(AREA_SIDE);
        int edge = BstTheme.scale(AREA_EDGE);
        int inner = BstTheme.scale(AREA_INNER);
        int trk = BstTheme.scale(TRACK_PAD);
        if (tabPane.getTabPlacement() == BOTTOM) {
            tabAreaInsets = new Insets(inner + trk, side + trk, edge + trk, side + trk);
        } else {
            tabAreaInsets = new Insets(edge + trk, side + trk, inner + trk, side + trk);
        }
        contentBorderInsets = new Insets(0, 0, 0, 0);
    }

    @Override
    protected Insets getTabAreaInsets(int tabPlacement) {
        return tabAreaInsets;
    }

    @Override
    protected Insets getContentBorderInsets(int tabPlacement) {
        return contentBorderInsets;
    }

    @Override
    protected int calculateTabWidth(int tabPlacement, int tabIndex, FontMetrics metrics) {
        // Same as BasicTabbedPaneUI without its 3 extra pixels (the pills need no room for 3D edges), plus the gap
        return super.calculateTabWidth(tabPlacement, tabIndex, metrics) - 3 + BstTheme.scale(GAP);
    }

    @Override
    protected int getTabLabelShiftX(int tabPlacement, int tabIndex, boolean isSelected) {
        return 0;
    }

    @Override
    protected int getTabLabelShiftY(int tabPlacement, int tabIndex, boolean isSelected) {
        return 0;
    }

    @Override
    protected void setRolloverTab(int index) {
        int old = getRolloverTab();
        super.setRolloverTab(index);
        if (old != index) {
            repaintTab(old);
            repaintTab(index);
        }
    }

    private void repaintTab(int index) {
        if ((index >= 0) && (rects != null) && (index < rects.length) && (index < tabPane.getTabCount())) {
            Rectangle r = rects[index];
            if (r != null) {
                tabPane.repaint(r.x - 2, r.y - 2, r.width + 4, r.height + 4);
            }
        }
    }

    // ===== PAINTING =====
    /** Pill shape of a tab (inside its rectangle; adjacent pills do not touch) */
    private Rectangle pillRect(Rectangle r) {
        int gap = BstTheme.scale(GAP);
        return new Rectangle(r.x, r.y, Math.max(0, r.width - gap), r.height);
    }

    @Override
    protected void paintTabArea(Graphics g, int tabPlacement, int selectedIndex) {
        int tabCount = tabPane.getTabCount();
        if ((tabCount > 0) && (rects != null)) {
            int trk = BstTheme.scale(TRACK_PAD);
            // One track per run
            for (int run = 0; run < runCount; run++) {
                int start = tabRuns[run];
                int next = tabRuns[(run == runCount - 1) ? 0 : run + 1];
                int end = (next != 0) ? next - 1 : tabCount - 1;
                Rectangle u = null;
                for (int j = start; (j <= end) && (j < rects.length); j++) {
                    Rectangle p = pillRect(rects[j]);
                    u = (u == null) ? p : u.union(p);
                }
                if (u != null) {
                    BstTheme.paintRounded(g, u.x - trk, u.y - trk, u.width + 2 * trk, u.height + 2 * trk,
                            BstTheme.scale(BstTheme.RADIUS_CARD), BstTheme.TAB_TRACK, null);
                }
            }
            // Hovered tab: light tint
            int hover = getRolloverTab();
            if ((hover >= 0) && (hover < tabCount) && (hover != selectedIndex) && tabPane.isEnabledAt(hover)) {
                Rectangle p = pillRect(rects[hover]);
                BstTheme.paintRounded(g, p.x, p.y, p.width, p.height, BstTheme.scale(BstTheme.RADIUS), BstTheme.TAB_HOVER, null);
            }
            // Selected tab: white pill with a thin outline
            if ((selectedIndex >= 0) && (selectedIndex < tabCount)) {
                Rectangle p = pillRect(rects[selectedIndex]);
                BstTheme.paintRounded(g, p.x, p.y, p.width, p.height, BstTheme.scale(BstTheme.RADIUS), BstTheme.SURFACE, BstTheme.BORDER_STRONG);
            }
        }
        super.paintTabArea(g, tabPlacement, selectedIndex);
    }

    @Override
    protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
        // Painted by paintTabArea
    }

    @Override
    protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
        // No tab border
    }

    @Override
    protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex,
                                       Rectangle iconRect, Rectangle textRect, boolean isSelected) {
        // Focus: a thin accent outline inside the selected pill, only when the tabs have the focus
        if (tabPane.hasFocus() && isSelected && (rects != null) && (tabIndex < rects.length)) {
            Rectangle p = pillRect(rects[tabIndex]);
            int o = BstTheme.scale(1);
            BstTheme.paintRounded(g, p.x + o, p.y + o, p.width - 2 * o, p.height - 2 * o, BstTheme.scale(BstTheme.RADIUS) - o, null, BstTheme.ACCENT);
        }
    }

    @Override
    protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
        // No content border
    }

    @Override
    protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics, int tabIndex,
                             String title, Rectangle textRect, boolean isSelected) {
        if (getTextViewForTab(tabIndex) != null) {
            super.paintText(g, tabPlacement, font, metrics, tabIndex, title, textRect, isSelected);
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setFont(font);
            Object aa = tabPane.getClientProperty(RenderingHints.KEY_TEXT_ANTIALIASING);
            if (aa != null) {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, aa);
            }
            Color color;
            if (!tabPane.isEnabled() || !tabPane.isEnabledAt(tabIndex)) {
                color = BstTheme.TEXT_DISABLED;
            } else {
                Color fg = tabPane.getForegroundAt(tabIndex);
                boolean isDefault = (fg == null) || (fg instanceof UIResource) || (fg.getAlpha() == 0)
                        || ((fg.getRed() == 0) && (fg.getGreen() == 0) && (fg.getBlue() == 0));
                if (!isDefault) {
                    color = fg;                       // meaningful color set by the application (e.g. red)
                } else if (isSelected) {
                    color = BstTheme.ACCENT;
                } else {
                    color = BstTheme.TEXT_SECONDARY;
                }
            }
            g2.setColor(color);
            int mnemIndex = tabPane.getDisplayedMnemonicIndexAt(tabIndex);
            javax.swing.plaf.basic.BasicGraphicsUtils.drawStringUnderlineCharAt(g2, title, mnemIndex,
                    textRect.x, textRect.y + metrics.getAscent());
        } finally {
            g2.dispose();
        }
    }
}
