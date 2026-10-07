package supermarket.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public final class AppTheme {
    public static final Color NAVY = new Color(16, 24, 40);
    public static final Color NAVY_2 = new Color(24, 36, 58);
    public static final Color PRIMARY = new Color(36, 99, 235);
    public static final Color PRIMARY_DARK = new Color(29, 78, 216);
    public static final Color BACKGROUND = new Color(245, 247, 250);
    public static final Color SURFACE = Color.WHITE;
    public static final Color BORDER = new Color(225, 229, 236);
    public static final Color TEXT = new Color(25, 33, 45);
    public static final Color MUTED = new Color(99, 110, 126);
    public static final Color SUCCESS = new Color(22, 140, 92);
    public static final Color WARNING = new Color(198, 132, 0);
    public static final Color DANGER = new Color(197, 52, 52);
    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 26);
    public static final Font SUBTITLE = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font LABEL = new Font("SansSerif", Font.BOLD, 13);
    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font SMALL = new Font("SansSerif", Font.PLAIN, 12);

    private AppTheme() {}

    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }
        UIManager.put("Button.font", BODY);
        UIManager.put("Label.font", BODY);
        UIManager.put("TextField.font", BODY);
        UIManager.put("PasswordField.font", BODY);
        UIManager.put("ComboBox.font", BODY);
        UIManager.put("Table.font", BODY);
        UIManager.put("TableHeader.font", LABEL);
        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.selectionBackground", new Color(225, 236, 255));
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("ScrollBar.thumb", new Color(185, 192, 204));
        UIManager.put("ScrollBar.track", BACKGROUND);
    }

    public static JTextField field(String placeholder) {
        JTextField field = new JTextField();
        field.setFont(BODY);
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(10, 12, 10, 12)));
        field.setToolTipText(placeholder);
        return field;
    }

    public static JPasswordField passwordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(BODY);
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(10, 12, 10, 12)));
        return field;
    }

    public static JComboBox<String> combo(String... values) {
        JComboBox<String> box = new JComboBox<>(values);
        box.setFont(BODY);
        box.setBackground(SURFACE);
        box.setForeground(TEXT);
        box.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(5, 8, 5, 8)));
        box.setUI(new BasicComboBoxUI());
        return box;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setOpaque(true);
        table.getTableHeader().setBackground(NAVY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 250, 252));
                return c;
            }
        });
    }

    public static JScrollBar modernScrollBar() {
        JScrollBar bar = new JScrollBar();
        bar.setUnitIncrement(16);
        bar.setPreferredSize(new Dimension(10, 10));
        bar.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                this.thumbColor = new Color(190, 197, 209);
                this.trackColor = BACKGROUND;
            }
            @Override protected JButton createDecreaseButton(int orientation) { return zeroButton(); }
            @Override protected JButton createIncreaseButton(int orientation) { return zeroButton(); }
            private JButton zeroButton() { JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b; }
        });
        return bar;
    }
}
