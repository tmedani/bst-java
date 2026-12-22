package org.brainstorm.style;

import javax.swing.JLabel;
import java.awt.*;

/**
 * Color chip for list items: rounded square with a thin darker outline, centered in the label bounds.
 * It is a JLabel so that it keeps the size of the plain label it replaces (same text = same preferred size);
 * the text itself is not drawn. Not opaque: the item background shows around the chip.
 *
 * @author Takfarinas Medani
 */
public class ColorSwatch extends JLabel {
    private final Color m_color;
    private final int   m_padX;
    private final int   m_padY;

    /**
     * @param sizingText  text giving the same preferred size as the label this chip replaces (not drawn)
     * @param color       chip color
     * @param padX, padY  room around the chip, in final pixels
     */
    public ColorSwatch(String sizingText, Color color, int padX, int padY) {
        super(sizingText);
        m_color = color;
        m_padX  = Math.max(0, padX);
        m_padY  = Math.max(0, padY);
        setOpaque(false);
    }

    public Color getSwatchColor() {
        return m_color;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (m_color == null) {
            return;
        }
        // Square chip, centered in the space left by the padding
        int size = Math.min(getWidth() - 2 * m_padX, getHeight() - 2 * m_padY);
        if (size <= 0) {
            return;
        }
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;
        int radius = Math.max(1, Math.min(BstTheme.scale(3), size / 4));
        Color line = new Color(Math.max(0, m_color.getRed() - 60), Math.max(0, m_color.getGreen() - 60), Math.max(0, m_color.getBlue() - 60));
        BstTheme.paintRounded(g, x, y, size, size, radius, m_color, line);
    }
}
