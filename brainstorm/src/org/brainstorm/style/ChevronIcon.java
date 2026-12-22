package org.brainstorm.style;

import javax.swing.Icon;
import javax.swing.plaf.UIResource;
import java.awt.*;
import java.awt.geom.Path2D;

/**
 * Thin chevron used as tree expand / collapse handle (right-pointing when collapsed, down-pointing when expanded).
 * Square icon; the size is given in final pixels (already scaled). UIResource: replaced by the look and feel's
 * own handle if the look and feel changes. In a BstTree, the square behind the chevron is filled with the row color, so
 * the dotted connector lines stop at the handle.
 *
 * @author Takfarinas Medani
 */
public class ChevronIcon implements Icon, UIResource {
    private static final Color COLOR = new Color(107, 114, 128);
    private final boolean m_expanded;
    private final int     m_size;

    public ChevronIcon(boolean expanded, int size) {
        m_expanded = expanded;
        m_size     = Math.max(5, size);
    }

    public int getIconWidth()  { return m_size; }
    public int getIconHeight() { return m_size; }

    public void paintIcon(Component c, Graphics g, int x, int y) {
        // Hide the tree connector lines under the handle (as the look and feel's boxed handles do), with the
        // exact color painted behind the row (selection, hover or background)
        if (c instanceof org.brainstorm.tree.BstTree) {
            Color fill = ((org.brainstorm.tree.BstTree) c).getRowFillColor(y + m_size / 2);
            if (fill != null) {
                g.setColor(fill);
                g.fillRect(x, y, m_size, m_size);
            }
        }
        Graphics2D g2 = BstTheme.smooth(g);
        try {
            float s  = m_size;
            float cx = x + s / 2f, cy = y + s / 2f;
            float a  = s * 0.22f;     // half length of the chevron arms
            Path2D.Float p = new Path2D.Float();
            if (m_expanded) {
                p.moveTo(cx - 1.6f * a, cy - 0.8f * a);
                p.lineTo(cx,            cy + 0.8f * a);
                p.lineTo(cx + 1.6f * a, cy - 0.8f * a);
            } else {
                p.moveTo(cx - 0.8f * a, cy - 1.6f * a);
                p.lineTo(cx + 0.8f * a, cy);
                p.lineTo(cx - 0.8f * a, cy + 1.6f * a);
            }
            g2.setColor(((c != null) && !c.isEnabled()) ? new Color(170, 175, 184) : COLOR);
            g2.setStroke(new BasicStroke(Math.max(1.2f, s / 7f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(p);
        } finally {
            g2.dispose();
        }
    }
}
