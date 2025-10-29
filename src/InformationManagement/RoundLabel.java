package InformationManagement;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
// Display of Label
class RoundLabel extends JLabel {
    private int arc;

    public RoundLabel(String text, int arc) {
        super(text);
        this.arc = arc;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // Create a rounded rectangle shape
        RoundRectangle2D.Float roundRect = new RoundRectangle2D.Float(0, 0, width - 1, height - 1, arc, arc);

        // Gradient for background color following the curve
        GradientPaint gradient = new GradientPaint(0, 0, getBackground(), width, 0, getBackground().darker());

        // Set the gradient paint
        g2.setPaint(gradient);

        // Fill the rounded rectangle with the gradient
        g2.fill(roundRect);

        // Clip the graphics to the rounded rectangle
        g2.clip(roundRect);

        // Paint the text component
        super.paintComponent(g2);

        g2.dispose();
    }
}
