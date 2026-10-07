package supermarket.ui.components;

import supermarket.ui.AppTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

@SuppressWarnings({"serial", "this-escape"})
public class NavButton extends JButton {
    public NavButton(String text) {
        super(text);
        setHorizontalAlignment(SwingConstants.LEFT);
        setFont(AppTheme.BODY);
        setForeground(new Color(218, 225, 237));
        setBackground(AppTheme.NAVY);
        setFocusPainted(false);
        setBorder(new EmptyBorder(12, 16, 12, 16));
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void setActive(boolean active) {
        setBackground(active ? new Color(38, 55, 84) : AppTheme.NAVY);
        setForeground(active ? Color.WHITE : new Color(205, 214, 229));
        setOpaque(active);
        repaint();
    }

    @Override protected void paintComponent(Graphics g) {
        if (isOpaque()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(6, 2, getWidth()-12, getHeight()-4, 10, 10);
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
