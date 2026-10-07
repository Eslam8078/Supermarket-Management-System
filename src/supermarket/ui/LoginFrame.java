package supermarket.ui;

import supermarket.model.UserRole;
import supermarket.model.UserSession;
import supermarket.repository.DataStore;
import supermarket.service.AuthService;
import supermarket.ui.components.AppButton;
import supermarket.ui.components.RoundedPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.nio.file.Paths;
import java.util.Optional;

@SuppressWarnings("serial")
public final class LoginFrame extends JFrame {
    private final AuthService authService;
    private final JTextField idField = AppTheme.field("User ID");
    private final JPasswordField passwordField = AppTheme.passwordField();
    private final JComboBox<String> roleBox = AppTheme.combo("Seller", "Admin");
    private final JLabel status = new JLabel(" ");

    public LoginFrame(AuthService authService) {
        this.authService = authService;
        build();
    }

    private void build() {
        setTitle("HyperMarket · Sign in");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(980, 620);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.setBackground(AppTheme.BACKGROUND);

        JPanel brand = new JPanel(new BorderLayout());
        brand.setBackground(AppTheme.NAVY);
        brand.setBorder(new EmptyBorder(50, 52, 50, 52));
        JLabel logo = new JLabel("HYPERMARKET");
        logo.setFont(new Font("SansSerif", Font.BOLD, 34));
        logo.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("Inventory, sellers and sales — in one place.");
        tagline.setFont(AppTheme.SUBTITLE);
        tagline.setForeground(new Color(193, 205, 225));
        JLabel version = new JLabel("Desktop Management Suite 2.0");
        version.setFont(AppTheme.SMALL);
        version.setForeground(new Color(150, 166, 190));
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.add(logo); brandText.add(Box.createVerticalStrut(14)); brandText.add(tagline); brandText.add(Box.createVerticalGlue()); brandText.add(version);
        brand.add(brandText, BorderLayout.CENTER);

        RoundedPanel form = new RoundedPanel(24, Color.WHITE);
        form.setLayout(new BorderLayout());
        form.setBorder(new EmptyBorder(46, 48, 46, 48));
        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Welcome back"); title.setFont(AppTheme.TITLE); title.setForeground(AppTheme.TEXT);
        JLabel subtitle = new JLabel("Sign in to continue to your workspace."); subtitle.setFont(AppTheme.SUBTITLE); subtitle.setForeground(AppTheme.MUTED);
        inner.add(title); inner.add(Box.createVerticalStrut(8)); inner.add(subtitle); inner.add(Box.createVerticalStrut(34));
        inner.add(UiUtils.label("Account type")); inner.add(Box.createVerticalStrut(8)); roleBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46)); inner.add(roleBox); inner.add(Box.createVerticalStrut(18));
        inner.add(UiUtils.label("User ID")); inner.add(Box.createVerticalStrut(8)); idField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46)); inner.add(idField); inner.add(Box.createVerticalStrut(18));
        inner.add(UiUtils.label("Password")); inner.add(Box.createVerticalStrut(8)); passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46)); inner.add(passwordField); inner.add(Box.createVerticalStrut(14));
        status.setFont(AppTheme.SMALL); status.setForeground(AppTheme.DANGER); inner.add(status); inner.add(Box.createVerticalStrut(10));
        AppButton signIn = new AppButton("Sign in"); signIn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46)); signIn.addActionListener(e -> login()); inner.add(signIn); inner.add(Box.createVerticalStrut(10));
        AppButton clear = new AppButton("Clear", new Color(235, 238, 243), AppTheme.TEXT); clear.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42)); clear.addActionListener(e -> clearFields()); inner.add(clear);
        form.add(inner, BorderLayout.CENTER);
        root.add(brand); root.add(form);
        setContentPane(root);
        getRootPane().setDefaultButton(signIn);
    }

    private void login() {
        status.setText(" ");
        String id = idField.getText().trim();
        char[] password = passwordField.getPassword();
        if (id.isBlank()) { status.setText("Enter your user ID."); return; }
        if (password.length == 0) { status.setText("Enter your password."); return; }
        UserRole role = roleBox.getSelectedIndex() == 1 ? UserRole.ADMIN : UserRole.SELLER;
        try {
            Optional<UserSession> session = authService.authenticate(role, id, password);
            java.util.Arrays.fill(password, '\0');
            if (session.isEmpty()) { status.setText("Invalid credentials or inactive account."); return; }
            new MainFrame(session.get()).setVisible(true);
            dispose();
        } catch (Exception ex) {
            java.util.Arrays.fill(password, '\0');
            status.setText("Could not complete sign in. Check the data folder.");
            UiUtils.error(this, ex.getMessage() == null ? "Unexpected error." : ex.getMessage());
        }
    }

    private void clearFields() { idField.setText(""); passwordField.setText(""); status.setText(" "); idField.requestFocusInWindow(); }

    public static void launch(DataStore store) {
        AppTheme.install();
        EventQueue.invokeLater(() -> new LoginFrame(new AuthService(store)).setVisible(true));
    }
}
