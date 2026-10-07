package supermarket.ui;

import supermarket.model.Product;
import supermarket.service.ProductService;
import supermarket.ui.components.AppButton;
import supermarket.ui.components.RoundedPanel;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@SuppressWarnings("serial")
public final class ProductManagementPanel extends JPanel {
    private final MainFrame frame;
    private final ProductService service;
    private final boolean admin;
    private final DefaultTableModel model = UiUtils.model("ID", "Product", "Price", "Stock", "Expiry", "Validity", "Status");
    private final JTable table = new JTable(model);
    private final JTextField search = AppTheme.field("Search products");
    private List<Product> products = List.of();

    public ProductManagementPanel(MainFrame frame, ProductService service, boolean admin) {
        this.frame = frame; this.service = service; this.admin = admin; setName("products");
        setLayout(new BorderLayout(0,16)); setBackground(AppTheme.BACKGROUND); setBorder(BorderFactory.createEmptyBorder(6,6,6,6));
        JPanel header = new JPanel(new BorderLayout(12,0)); header.setOpaque(false);
        JPanel titles = new JPanel(); titles.setOpaque(false); titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(admin ? "Products" : "Product Catalog"); title.setFont(AppTheme.TITLE); title.setForeground(AppTheme.TEXT);
        JLabel sub = new JLabel(admin ? "Manage pricing, stock and product availability." : "Browse the current active product inventory."); sub.setFont(AppTheme.SUBTITLE); sub.setForeground(AppTheme.MUTED);
        titles.add(title); titles.add(Box.createVerticalStrut(5)); titles.add(sub);
        header.add(titles, BorderLayout.WEST);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0)); actions.setOpaque(false);
        search.setPreferredSize(new Dimension(220, 42)); actions.add(search);
        if (admin) {
            AppButton add = new AppButton("+ Add product"); add.addActionListener(e -> openDialog(null)); actions.add(add);
            AppButton edit = new AppButton("Edit", new Color(232,235,241), AppTheme.TEXT); edit.addActionListener(e -> editSelected()); actions.add(edit);
            AppButton toggle = new AppButton("Toggle status", new Color(232,235,241), AppTheme.TEXT); toggle.addActionListener(e -> toggleSelected()); actions.add(toggle);
        }
        JButton refresh = new JButton("↻"); refresh.setToolTipText("Refresh"); refresh.setFocusPainted(false); refresh.addActionListener(e -> refresh()); actions.add(refresh);
        header.add(actions, BorderLayout.EAST); add(header, BorderLayout.NORTH);

        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN); AppTheme.styleTable(table); table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(80); table.getColumnModel().getColumn(1).setPreferredWidth(220); table.getColumnModel().getColumn(2).setPreferredWidth(110); table.getColumnModel().getColumn(3).setPreferredWidth(90); table.getColumnModel().getColumn(6).setPreferredWidth(100);
        JScrollPane scroll = new JScrollPane(table); scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER)); scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        search.getDocument().addDocumentListener(new DocumentListener() { public void insertUpdate(DocumentEvent e){filter();} public void removeUpdate(DocumentEvent e){filter();} public void changedUpdate(DocumentEvent e){filter();} });
        refresh();
    }

    public void refresh() {
        try { products = service.getAllProducts(); filter(); } catch (Exception ex) { UiUtils.error(this, ex.getMessage()); }
    }

    private void filter() {
        String q = search.getText().trim().toLowerCase(); model.setRowCount(0);
        for (Product p : products) {
            if (!admin && !p.isActive()) continue;
            if (!q.isEmpty() && !(p.getId().toLowerCase().contains(q) || p.getName().toLowerCase().contains(q))) continue;
            model.addRow(new Object[]{p.getId(), p.getName(), UiUtils.money(p.getPrice()), p.getQuantity(), p.getExpiryDate() == null ? "—" : p.getExpiryDate().toString(), p.getValidityPeriod(), p.isActive() ? "Active" : "Inactive"});
        }
    }

    private Product selected() {
        int row = table.getSelectedRow(); if (row < 0) return null;
        String id = String.valueOf(table.getValueAt(row,0)); return products.stream().filter(p -> p.getId().equals(id)).findFirst().orElse(null);
    }

    private void editSelected() { Product p = selected(); if (p == null) { UiUtils.error(this,"Select a product first."); return; } openDialog(p); }

    private void toggleSelected() {
        Product p = selected(); if (p == null) { UiUtils.error(this,"Select a product first."); return; }
        String action = p.isActive() ? "deactivate" : "activate";
        if (!UiUtils.confirm(this, "Do you want to " + action + " '" + p.getName() + "'?", "Change status")) return;
        try { service.setActive(p.getId(), !p.isActive()); refresh(); UiUtils.success(this, "Product status updated."); } catch (Exception ex) { UiUtils.error(this, ex.getMessage()); }
    }

    private void openDialog(Product existing) {
        JTextField id = AppTheme.field("Product ID"); id.setText(existing == null ? "" : existing.getId()); id.setEditable(existing == null);
        JTextField name = AppTheme.field("Product name"); name.setText(existing == null ? "" : existing.getName());
        JTextField price = AppTheme.field("Price"); price.setText(existing == null ? "" : Double.toString(existing.getPrice()));
        JSpinner quantity = new JSpinner(new SpinnerNumberModel(existing == null ? 0 : existing.getQuantity(),0,1_000_000,1));
        JTextField expiry = AppTheme.field("YYYY-MM-DD (optional)"); expiry.setText(existing == null || existing.getExpiryDate() == null ? "" : existing.getExpiryDate().toString());
        JTextField validity = AppTheme.field("Validity period"); validity.setText(existing == null ? "" : existing.getValidityPeriod());
        JPanel form = new JPanel(new GridLayout(0,2,10,10)); form.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        form.add(UiUtils.label("Product ID")); form.add(id); form.add(UiUtils.label("Product name")); form.add(name); form.add(UiUtils.label("Price (EGP)")); form.add(price); form.add(UiUtils.label("Stock quantity")); form.add(quantity); form.add(UiUtils.label("Expiry date")); form.add(expiry); form.add(UiUtils.label("Validity period")); form.add(validity);
        String title = existing == null ? "Add product" : "Edit product";
        int result = JOptionPane.showConfirmDialog(frame, form, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            double p = Double.parseDouble(price.getText().trim()); int q = (Integer) quantity.getValue(); LocalDate date = expiry.getText().trim().isEmpty() ? null : LocalDate.parse(expiry.getText().trim());
            if (existing == null) service.add(id.getText(), name.getText(), p, q, date, validity.getText());
            else service.update(existing.getId(), name.getText(), p, q, date, validity.getText());
            refresh(); UiUtils.success(this, "Product saved successfully.");
        } catch (NumberFormatException ex) { UiUtils.error(this, "Price must be a valid number."); }
        catch (DateTimeParseException ex) { UiUtils.error(this, "Expiry date must use YYYY-MM-DD."); }
        catch (Exception ex) { UiUtils.error(this, ex.getMessage()); }
    }
}
