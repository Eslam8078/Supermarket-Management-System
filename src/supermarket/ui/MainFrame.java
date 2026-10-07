package supermarket.ui;

import supermarket.model.UserRole;
import supermarket.model.UserSession;
import supermarket.repository.DataStore;
import supermarket.service.*;
import supermarket.ui.components.AppButton;
import supermarket.ui.components.NavButton;
import supermarket.ui.components.RoundedPanel;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Paths;

@SuppressWarnings("serial")
public final class MainFrame extends JFrame {
    private final UserSession session;
    private final DataStore store;
    private final ProductService productService;
    private final SellerService sellerService;
    private final OrderService orderService;
    private final AuthService authService;
    private final DashboardService dashboardService;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final java.util.Map<String, NavButton> nav = new java.util.LinkedHashMap<>();

    public MainFrame(UserSession session) {
        this.session = session;
        this.store = new DataStore(Paths.get("data"), Paths.get("legacy-data"));
        try { store.initialize(); } catch (Exception ex) { throw new IllegalStateException("Unable to initialize storage.", ex); }
        this.productService = new ProductService(store);
        this.sellerService = new SellerService(store);
        this.orderService = new OrderService(store, productService);
        this.authService = new AuthService(store);
        this.dashboardService = new DashboardService(store);
        build();
    }

    private void build() {
        setTitle("HyperMarket · " + session.getRole());
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppTheme.BACKGROUND);
        root.add(buildSidebar(), BorderLayout.WEST);

        content.setBackground(AppTheme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        content.add(new DashboardPanel(this, dashboardService, session), "dashboard");
        content.add(new ProductManagementPanel(this, productService, session.isAdmin()), "products");
        content.add(new SellerManagementPanel(this, sellerService), "sellers");
        content.add(new OrderPanel(this, productService, orderService, session), "order");
        content.add(new ProfilePanel(this, authService, session), "profile");
        content.add(new SalesPanel(this, dashboardService, session), "sales");
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
        showPage("dashboard");
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(AppTheme.NAVY);
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 20, 16));

        JPanel header = new JPanel(); header.setOpaque(false); header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("HYPERMARKET"); brand.setFont(new Font("SansSerif", Font.BOLD, 22)); brand.setForeground(Color.WHITE);
        JLabel role = new JLabel(session.getRole() == UserRole.ADMIN ? "ADMIN WORKSPACE" : "SELLER WORKSPACE"); role.setFont(AppTheme.SMALL); role.setForeground(new Color(155, 173, 201));
        header.add(brand); header.add(Box.createVerticalStrut(4)); header.add(role); header.add(Box.createVerticalStrut(26));

        JPanel menu = new JPanel(); menu.setOpaque(false); menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        addNav(menu, "dashboard", "▦  Dashboard");
        if (session.isAdmin()) addNav(menu, "products", "▤  Products");
        else addNav(menu, "products", "▤  Product Catalog");
        if (session.isAdmin()) addNav(menu, "sellers", "♙  Sellers");
        addNav(menu, "sales", session.isAdmin() ? "▤  Sales History" : "▤  My Sales");
        if (!session.isAdmin()) addNav(menu, "order", "＋  New Order");
        if (!session.isAdmin()) addNav(menu, "profile", "◎  My Profile");

        JPanel user = new RoundedPanel(16, AppTheme.NAVY_2);
        user.setLayout(new BorderLayout(10, 10)); user.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel avatar = new JLabel(session.getName().isBlank() ? "U" : session.getName().substring(0,1).toUpperCase(), SwingConstants.CENTER);
        avatar.setOpaque(true); avatar.setBackground(AppTheme.PRIMARY); avatar.setForeground(Color.WHITE); avatar.setFont(AppTheme.LABEL); avatar.setPreferredSize(new Dimension(36,36));
        JPanel userText = new JPanel(); userText.setOpaque(false); userText.setLayout(new BoxLayout(userText, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(session.getName()); name.setForeground(Color.WHITE); name.setFont(AppTheme.LABEL);
        JLabel id = new JLabel("ID " + session.getId()); id.setForeground(new Color(164, 177, 198)); id.setFont(AppTheme.SMALL);
        userText.add(name); userText.add(id);
        user.add(avatar, BorderLayout.WEST); user.add(userText, BorderLayout.CENTER);
        AppButton logout = new AppButton("Sign out", new Color(54, 69, 94), Color.WHITE); logout.addActionListener(e -> logout());
        JPanel bottom = new JPanel(new BorderLayout(0, 12)); bottom.setOpaque(false); bottom.add(user, BorderLayout.CENTER); bottom.add(logout, BorderLayout.SOUTH);

        sidebar.add(header, BorderLayout.NORTH); sidebar.add(menu, BorderLayout.CENTER); sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNav(JPanel menu, String key, String text) {
        NavButton button = new NavButton(text);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        button.addActionListener(e -> showPage(key));
        nav.put(key, button); menu.add(button); menu.add(Box.createVerticalStrut(6));
    }

    public void showPage(String key) {
        cards.show(content, key);
        nav.forEach((k, b) -> b.setActive(k.equals(key)));
        content.revalidate(); content.repaint();
        if (key.equals("dashboard")) ((DashboardPanel) findPage("dashboard")).refresh();
        if (key.equals("products")) ((ProductManagementPanel) findPage("products")).refresh();
        if (key.equals("sellers")) ((SellerManagementPanel) findPage("sellers")).refresh();
        if (key.equals("sales")) ((SalesPanel) findPage("sales")).refresh();
        if (key.equals("order")) ((OrderPanel) findPage("order")).refreshProducts();
    }

    private Component findPage(String name) {
        for (Component c : content.getComponents()) if (name.equals(c.getName())) return c;
        return switch (name) {
            case "dashboard" -> content.getComponent(0);
            case "products" -> content.getComponent(1);
            case "sellers" -> content.getComponent(2);
            case "order" -> content.getComponent(3);
            case "profile" -> content.getComponent(4);
            case "sales" -> content.getComponent(5);
            default -> null;
        };
    }

    private void logout() {
        if (!UiUtils.confirm(this, "Sign out of the current session?", "Sign out")) return;
        new LoginFrame(authService).setVisible(true);
        dispose();
    }

    public static void launch(UserSession session) { new MainFrame(session).setVisible(true); }
}
