package custom;

import java.awt.*;
import javax.swing.*;
import java.awt.geom.Path2D;

public class RoundedPanel extends JPanel {

    private int topLeftRadius = 20;
    private int topRightRadius = 20;
    private int bottomLeftRadius = 20;
    private int bottomRightRadius = 20;

    public RoundedPanel() {
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        int w = getWidth();
        int h = getHeight();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Shape shape = createRoundedShape(w, h);
        g2.setColor(getBackground());
        g2.fill(shape);

        g2.dispose();
        super.paintComponent(g);
    }

    private Shape createRoundedShape(int width, int height) {
        Path2D path = new Path2D.Double();

        path.moveTo(0, topLeftRadius);
        if (topLeftRadius > 0)
            path.quadTo(0, 0, topLeftRadius, 0);
        else
            path.lineTo(0, 0);

        path.lineTo(width - topRightRadius, 0);
        if (topRightRadius > 0)
            path.quadTo(width, 0, width, topRightRadius);
        else
            path.lineTo(width, 0);

        path.lineTo(width, height - bottomRightRadius);
        if (bottomRightRadius > 0)
            path.quadTo(width, height, width - bottomRightRadius, height);
        else
            path.lineTo(width, height);

        path.lineTo(bottomLeftRadius, height);
        if (bottomLeftRadius > 0)
            path.quadTo(0, height, 0, height - bottomLeftRadius);
        else
            path.lineTo(0, height);

        path.closePath();
        return path;
    }

    // Getter & Setter supaya bisa diatur di Inspector NetBeans
    public int getTopLeftRadius() { return topLeftRadius; }
    public void setTopLeftRadius(int radius) {
        this.topLeftRadius = radius;
        repaint();
    }

    public int getTopRightRadius() { return topRightRadius; }
    public void setTopRightRadius(int radius) {
        this.topRightRadius = radius;
        repaint();
    }

    public int getBottomLeftRadius() { return bottomLeftRadius; }
    public void setBottomLeftRadius(int radius) {
        this.bottomLeftRadius = radius;
        repaint();
    }

    public int getBottomRightRadius() { return bottomRightRadius; }
    public void setBottomRightRadius(int radius) {
        this.bottomRightRadius = radius;
        repaint();
    }
}
