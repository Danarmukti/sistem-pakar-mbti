package sistempakar;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import javax.swing.*;

public class CircleButton extends JButton {

    private Color normalColor = new Color(0, 123, 255); // default biru
    private Color hoverColor = new Color(30, 144, 255); // lebih terang saat hover
    private boolean hoverEffect = true;

    private boolean hovered = false;

    public CircleButton() {
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Mouse listener untuk efek hover
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (hoverEffect) {
                    hovered = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (hoverEffect) {
                    hovered = false;
                    repaint();
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        int diameter = Math.min(getWidth(), getHeight());
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color fillColor = hovered ? hoverColor : normalColor;
        Shape circle = new Ellipse2D.Double(0, 0, diameter, diameter);
        g2.setColor(fillColor);
        g2.fill(circle);

        // Teks di tengah lingkaran
        g2.setColor(getForeground());
        FontMetrics fm = g2.getFontMetrics();
        String text = getText();
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getAscent();
        g2.drawString(text, (diameter - textWidth) / 2, (diameter + textHeight) / 2 - 2);

        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(60, 60); // default ukuran
    }

    @Override
    public boolean contains(int x, int y) {
        int diameter = Math.min(getWidth(), getHeight());
        Ellipse2D circle = new Ellipse2D.Double(0, 0, diameter, diameter);
        return circle.contains(x, y);
    }

    // === Getter & Setter agar bisa diatur dari Property Panel ===

    public Color getNormalColor() {
        return normalColor;
    }

    public void setNormalColor(Color normalColor) {
        this.normalColor = normalColor;
        repaint();
    }

    public Color getHoverColor() {
        return hoverColor;
    }

    public void setHoverColor(Color hoverColor) {
        this.hoverColor = hoverColor;
        repaint();
    }

    public boolean isHoverEffect() {
        return hoverEffect;
    }

    public void setHoverEffect(boolean hoverEffect) {
        this.hoverEffect = hoverEffect;
    }

    public void setText(int id) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
}
