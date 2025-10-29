package InformationManagement;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
// Display of textfield
class RoundTextField extends JTextField {
    private int arc;

    public RoundTextField(int columns, int arc) {
        super(columns);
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

        // Paint the background
        //g2.setColor(getBackground());
        //g2.fillRect(0, 0, width, height);

        // Clip the graphics to the rounded rectangle
        g2.clip(roundRect);

        // Paint the text component
        super.paintComponent(g2);

        // Paint the border
        g2.setColor(Color.decode("#B2BEB5"));

        // Adjust the border based on the modifications in searchPanel
        int borderSize = 7;  // Adjust this value as needed
        g2.drawRoundRect(borderSize / 2, borderSize / 2, width - 1 - borderSize, height - 1 - borderSize, arc, arc);

        g2.dispose();
    }
}
