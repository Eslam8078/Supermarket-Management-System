package supermarket.ui;

import supermarket.model.OrderSummary;
import supermarket.model.UserSession;
import supermarket.service.DashboardService;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

@SuppressWarnings("serial")
public final class SalesPanel extends JPanel {
    private final DashboardService service; private final UserSession session;
    private final DefaultTableModel model = UiUtils.model("Order", "Date", "Operator", "Items", "Subtotal", "Discount", "Total");
    private final JTable table = new JTable(model); private final JTextField search = AppTheme.field("Search order or operator");
    private List<OrderSummary> orders = List.of();
    public SalesPanel(MainFrame frame, DashboardService service, UserSession session) {
        this.service=service;this.session=session;setName("sales");setLayout(new BorderLayout(0,16));setBackground(AppTheme.BACKGROUND);setBorder(BorderFactory.createEmptyBorder(6,6,6,6));
        JPanel header=new JPanel(new BorderLayout(12,0));header.setOpaque(false);
        JPanel titles=new JPanel();titles.setOpaque(false);titles.setLayout(new BoxLayout(titles,BoxLayout.Y_AXIS));JLabel title=new JLabel(session.isAdmin()?"Sales History":"My Sales");title.setFont(AppTheme.TITLE);title.setForeground(AppTheme.TEXT);JLabel sub=new JLabel("Review completed transactions and revenue.");sub.setFont(AppTheme.SUBTITLE);sub.setForeground(AppTheme.MUTED);titles.add(title);titles.add(Box.createVerticalStrut(5));titles.add(sub);header.add(titles,BorderLayout.WEST);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));actions.setOpaque(false);search.setPreferredSize(new Dimension(250,42));actions.add(search);JButton refresh=new JButton("↻");refresh.setFocusPainted(false);refresh.addActionListener(e->refresh());actions.add(refresh);header.add(actions,BorderLayout.EAST);add(header,BorderLayout.NORTH);
        AppTheme.styleTable(table);add(new JScrollPane(table),BorderLayout.CENTER);
        search.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){filter();}public void removeUpdate(DocumentEvent e){filter();}public void changedUpdate(DocumentEvent e){filter();}});refresh();
    }
    public void refresh(){try{orders=service.orders();filter();}catch(Exception ex){UiUtils.error(this,ex.getMessage());}}
    private void filter(){String q=search.getText().trim().toLowerCase();model.setRowCount(0);orders.stream().filter(o->session.isAdmin()||o.getOperatorId().equals(session.getId())).filter(o->q.isEmpty()||o.getId().toLowerCase().contains(q)||o.getOperatorId().toLowerCase().contains(q)).forEach(o->model.addRow(new Object[]{o.getId(),o.getDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),o.getOperatorId(),o.getItemCount(),UiUtils.money(o.getSubtotal()),UiUtils.money(o.getDiscount()),UiUtils.money(o.getTotal())}));}
}
