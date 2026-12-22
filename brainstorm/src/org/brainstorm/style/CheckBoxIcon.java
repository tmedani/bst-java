package org.brainstorm.style;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

/**
 * White check box with a thin rounded frame and the same dark check mark (BstTheme.styleCheckBox).
 * Same size as the look and feel's icon, so the check box keeps its size. The state is read from the button.
 *
 * @author Takfarinas Medani
 */
public class CheckBoxIcon implements Icon {
    private final int m_width;
    private final int m_height;

    public CheckBoxIcon(int width, int height) {
        m_width  = width;
        m_height = height;
    }

    public int getIconWidth()  { return m_width; }
    public int getIconHeight() { return m_height; }

    public void paintIcon(Component c, Graphics g, int x, int y) {
        boolean isEnabled = c.isEnabled();
        boolean isSelected = false, isPressed = false, isHover = false;
        if (c instanceof AbstractButton) {
            ButtonModel model = ((AbstractButton) c).getModel();
            isSelected = model.isSelected();
            isPressed  = model.isPressed() && model.isArmed();
            isHover    = model.isRollover() && isEnabled;
        }
        int s = Math.min(m_width, m_height);
        x += (m_width - s) / 2;
        y += (m_height - s) / 2;
        Graphics2D g2 = BstTheme.smooth(g);
        try {
            int arc = Math.max(4, s / 3);
            g2.setColor(!isEnabled ? BstTheme.CANVAS : isPressed ? BstTheme.PRESSED_BG : BstTheme.SURFACE);
            g2.fillRoundRect(x, y, s, s, arc, arc);
            g2.setColor(!isEnabled ? BstTheme.BORDER : isHover ? BstTheme.SELECTION_LINE : BstTheme.BORDER_STRONG);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new java.awt.geom.RoundRectangle2D.Float(x + .5f, y + .5f, s - 1, s - 1, arc - 1, arc - 1));
            if (isSelected) {
                Path2D.Float p = new Path2D.Float();
                p.moveTo(x + .25f * s, y + .52f * s);
                p.lineTo(x + .43f * s, y + .70f * s);
                p.lineTo(x + .76f * s, y + .31f * s);
                g2.setColor(isEnabled ? BstTheme.TEXT : BstTheme.TEXT_DISABLED);
                g2.setStroke(new BasicStroke(Math.max(1.6f, s * .14f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(p);
            }
        } finally {
            g2.dispose();
        }
    }
}
