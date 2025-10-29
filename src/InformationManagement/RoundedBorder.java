package InformationManagement;

import java.awt.*;
import javax.swing.border.AbstractBorder;
// Display of border
class RoundedBorder extends AbstractBorder {
    private static final long serialVersionUID = 1L;
    private Color color;

    public RoundedBorder(Color color) {
        this.color = color;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        super.paintBorder(c, g, x, y, width, height);
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(color);
        g2.drawRoundRect(x, y, width - 1, height - 1, 10, 10); // Adjust the corner radius as needed
    }
}

