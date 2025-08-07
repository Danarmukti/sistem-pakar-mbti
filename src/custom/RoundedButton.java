package custom;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import javax.swing.*;

public class RoundedButton extends JButton {

    private int topLeftRadius = 20;
    private int topRightRadius = 20;
    private int bottomLeftRadius = 20;
    private int bottomRightRadius = 20;

    private Color hoverBackgroundColor = new Color(30, 144, 255); // default hover color
    private Color normalBackgroundColor = new Color(0, 123, 255);

    private boolean hovered = false;

    public RoundedButton() {
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setBackground(normalBackgroundColor);

        // Tambahkan mouse listener untuk efek hover dan cursor
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                setCursor(Cursor.getDefaultCursor());
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        int w = getWidth();
        int h = getHeight();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Shape shape = createRoundedShape(w, h);
        g2.setColor(hovered ? hoverBackgroundColor : normalBackgroundColor);
        g2.fill(shape);

        // Set background agar super.paintComponent tidak menimpa bentuk
        setBackground(new Color(0, 0, 0, 0));
        super.paintComponent(g);
        g2.dispose();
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

    // Properti untuk NetBeans UI Designer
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

    public Color getHoverBackgroundColor() {
        return hoverBackgroundColor;
    }

    public void setHoverBackgroundColor(Color color) {
        this.hoverBackgroundColor = color;
        repaint();
    }

    public Color getNormalBackgroundColor() {
        return normalBackgroundColor;
    }

    public void setNormalBackgroundColor(Color color) {
        this.normalBackgroundColor = color;
        this.setBackground(color);
        repaint();
    }
}
