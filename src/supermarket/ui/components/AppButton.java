package supermarket.ui.components;

import supermarket.ui.AppTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

@SuppressWarnings({"serial", "this-escape"})
public class AppButton extends JButton {
    private final Color base;
    private final Color hover;

    public AppButton(String text) {
        this(text, AppTheme.PRIMARY, Color.WHITE);
    }

    public AppButton(String text, Color base, Color foreground) {
        super(text);
        this.base = base;
        this.hover = base.darker();
        setForeground(foreground);
        setBackground(base);
        setFont(AppTheme.LABEL);
        setFocusPainted(false);
        setBorder(new EmptyBorder(10, 16, 10, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setContentAreaFilled(false);
        setOpaque(false);
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) { repaint(); }
            @Override public void mouseExited(java.awt.event.MouseEvent e) { repaint(); }
        });
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean hoverState = getModel().isRollover();
        g2.setColor(hoverState ? hover : base);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.dispose();
        super.paintComponent(g);
    }
}
