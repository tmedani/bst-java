package org.brainstorm.style;

import javax.swing.border.AbstractBorder;
import java.awt.*;

/**
 * Rounded frame with a scaled radius (Swing's LineBorder rounds by about 1 px only).
 *
 * - The radius and the line thickness are given at 100% and scaled with BstTheme's interface scaling
 *   when the border is created.
 * - Insets: by default the same as a LineBorder of the same thickness, so swapping a LineBorder
 *   for a RoundedBorder never changes a component's size. Custom insets can be given.
 * - Optional fill: when set, the inside of the rounded shape is painted first. Use it on a
 *   non-opaque component (the border is painted before the children), so the corners show the parent.
 *
 * @author Takfarinas Medani
 */
public class RoundedBorder extends AbstractBorder {
    private final Color  m_line;
    private final Color  m_fill;
    private final int    m_radius;      // scaled
    private final int    m_thickness;   // scaled
    private final Insets m_insets;      // null = thickness on all sides
    private final int    m_gapY;        // shape drawn this many px inside the top and bottom edges (final px)

    /** 1 px line (scaled), radius in px at 100% */
    public RoundedBorder(Color line, int radius) {
        this(line, null, radius, 1, null);
    }
    /** Line + fill, radius in px at 100% */
    public RoundedBorder(Color line, Color fill, int radius) {
        this(line, fill, radius, 1, null);
    }
    /** Line + fill, radius and thickness at 100%, insets in final pixels (null = thickness) */
    public RoundedBorder(Color line, Color fill, int radius, int thickness, Insets insets) {
        this(line, fill, radius, thickness, insets, 0);
    }
    /**
     * Same, and the shape is drawn gapY pixels (final) inside the top and bottom edges, so that
     * shapes of adjacent list items do not touch. The insets (and so the layout) do not depend on gapY.
     */
    public RoundedBorder(Color line, Color fill, int radius, int thickness, Insets insets, int gapY) {
        m_gapY      = Math.max(0, gapY);
        m_line      = line;
        m_fill      = fill;
        m_radius    = BstTheme.scale(Math.max(0, radius));
        m_thickness = (line == null) ? 0 : BstTheme.scale(Math.max(1, thickness));
        m_insets    = (insets == null) ? null : (Insets) insets.clone();
    }

    public Color getLineColor() { return m_line; }
    public Color getFillColor() { return m_fill; }
    public int   getRadius()    { return m_radius; }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        if ((m_gapY > 0) && (height > 4 * m_gapY)) {
            y += m_gapY;
            height -= 2 * m_gapY;
        }
        if ((width <= 0) || (height <= 0)) {
            return;
        }
        Graphics2D g2 = BstTheme.smooth(g);
        try {
            int arc = 2 * m_radius;
            if (m_fill != null) {
                g2.setColor(m_fill);
                g2.fillRoundRect(x, y, width, height, arc, arc);
            }
            if ((m_line != null) && (m_thickness > 0)) {
                float t = m_thickness;
                float o = t / 2f;
                g2.setStroke(new BasicStroke(t));
                g2.setColor(BstTheme.isToggleOn(c) ? BstTheme.SELECTION_LINE : m_line);
                g2.draw(new java.awt.geom.RoundRectangle2D.Float(x + o, y + o, width - t, height - t,
                        Math.max(0, arc - t), Math.max(0, arc - t)));
            }
        } finally {
            g2.dispose();
        }
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return getBorderInsets(c, new Insets(0, 0, 0, 0));
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        if (m_insets != null) {
            insets.set(m_insets.top, m_insets.left, m_insets.bottom, m_insets.right);
        } else {
            insets.set(m_thickness, m_thickness, m_thickness, m_thickness);
        }
        return insets;
    }

    @Override
    public boolean isBorderOpaque() {
        return false;
    }
}
