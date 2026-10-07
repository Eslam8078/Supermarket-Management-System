package supermarket.ui;

import supermarket.model.OrderSummary;
import supermarket.model.Product;
import supermarket.model.Seller;
import supermarket.model.UserSession;
import supermarket.service.DashboardService;
import supermarket.ui.components.RoundedPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

@SuppressWarnings("serial")
public final class DashboardPanel extends JPanel {
    private final DashboardService service;
    private final UserSession session;
    private final JLabel productValue = statValue();
    private final JLabel stockValue = statValue();
    private final JLabel sellerValue = statValue();
    private final JLabel salesValue = statValue();
    private final JLabel welcome = new JLabel();
    private final DefaultListModel<String> recentModel = new DefaultListModel<>();

    public DashboardPanel(MainFrame frame, DashboardService service, UserSession session) {
        this.service = service; this.session = session; setName("dashboard");
        setLayout(new BorderLayout(0, 18)); setBackground(AppTheme.BACKGROUND); setBorder(new EmptyBorder(6, 6, 6, 6));
        welcome.setFont(AppTheme.TITLE); welcome.setForeground(AppTheme.TEXT);
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false);
        JPanel text = new JPanel(); text.setOpaque(false); text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        welcome.setText("Good day, " + session.getName());
        JLabel sub = new JLabel(session.isAdmin() ? "Here is your business overview." : "Here is your shift overview."); sub.setFont(AppTheme.SUBTITLE); sub.setForeground(AppTheme.MUTED);
        text.add(welcome); text.add(Box.createVerticalStrut(5)); text.add(sub); top.add(text, BorderLayout.WEST);
        JButton refresh = new JButton("Refresh"); refresh.setFont(AppTheme.LABEL); refresh.setFocusPainted(false); refresh.addActionListener(e -> refresh()); top.add(refresh, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1,4,14,14)); cards.setOpaque(false);
        cards.add(statCard("Active products", productValue, "catalog"));
        cards.add(statCard("Units in stock", stockValue, "inventory"));
        cards.add(statCard(session.isAdmin() ? "Active sellers" : "Sales today", sellerValue, session.isAdmin() ? "team" : "transactions"));
        cards.add(statCard("Sales revenue", salesValue, "revenue"));

        JPanel center = new JPanel(new BorderLayout(14,14)); center.setOpaque(false);
        JPanel stats = new JPanel(new BorderLayout()); stats.setOpaque(false); stats.add(cards, BorderLayout.NORTH);
        center.add(stats, BorderLayout.NORTH);

        RoundedPanel recent = new RoundedPanel(18, AppTheme.SURFACE); recent.setLayout(new BorderLayout()); recent.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        JLabel recentTitle = new JLabel("Recent sales"); recentTitle.setFont(new Font("SansSerif", Font.BOLD, 17)); recentTitle.setForeground(AppTheme.TEXT);
        JList<String> recentList = new JList<>(recentModel); recentList.setFont(AppTheme.BODY); recentList.setForeground(AppTheme.TEXT); recentList.setBackground(AppTheme.SURFACE); recentList.setBorder(new EmptyBorder(8,0,0,0));
        recent.add(recentTitle, BorderLayout.NORTH); recent.add(new JScrollPane(recentList), BorderLayout.CENTER);
        center.add(recent, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private RoundedPanel statCard(String title, JLabel value, String subtitle) {
        RoundedPanel card = new RoundedPanel(18, AppTheme.SURFACE); card.setBorder(BorderFactory.createEmptyBorder(17,18,17,18)); card.setLayout(new BorderLayout(0,5));
        JLabel t = new JLabel(title); t.setFont(AppTheme.SMALL); t.setForeground(AppTheme.MUTED);
        JLabel s = new JLabel(subtitle); s.setFont(AppTheme.SMALL); s.setForeground(AppTheme.MUTED);
        card.add(t, BorderLayout.NORTH); card.add(value, BorderLayout.CENTER); card.add(s, BorderLayout.SOUTH); return card;
    }
    private static JLabel statValue() { JLabel l = new JLabel("—"); l.setFont(new Font("SansSerif", Font.BOLD, 25)); l.setForeground(AppTheme.TEXT); return l; }

    public void refresh() {
        try {
            List<Product> products = service.products(); List<Seller> sellers = service.sellers(); List<OrderSummary> orders = service.orders();
            productValue.setText(Integer.toString((int) products.stream().filter(Product::isActive).count()));
            stockValue.setText(Integer.toString(products.stream().filter(Product::isActive).mapToInt(Product::getQuantity).sum()));
            if (session.isAdmin()) sellerValue.setText(Integer.toString((int) sellers.stream().filter(Seller::isActive).count()));
            double revenue = session.isAdmin() ? orders.stream().mapToDouble(OrderSummary::getTotal).sum() : orders.stream().filter(o -> o.getOperatorId().equals(session.getId())).mapToDouble(OrderSummary::getTotal).sum();
            salesValue.setText(UiUtils.money(revenue));
            if (!session.isAdmin()) {
                long today = orders.stream().filter(o -> o.getOperatorId().equals(session.getId()) && o.getDateTime().toLocalDate().equals(java.time.LocalDate.now())).count();
                sellerValue.setText(Long.toString(today));
            }
            recentModel.clear();
            orders.stream().filter(o -> session.isAdmin() || o.getOperatorId().equals(session.getId())).limit(7)
                    .forEach(o -> recentModel.addElement(o.getId() + "  ·  " + o.getDateTime().toLocalDate() + "  ·  " + UiUtils.money(o.getTotal())));
            if (recentModel.isEmpty()) recentModel.addElement("No sales recorded yet.");
        } catch (Exception ex) {
            productValue.setText("—"); stockValue.setText("—"); sellerValue.setText("—"); salesValue.setText("—");
        }
    }
}
