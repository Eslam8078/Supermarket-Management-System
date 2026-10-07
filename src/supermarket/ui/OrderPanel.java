package supermarket.ui;

import supermarket.model.CartItem;
import supermarket.model.Product;
import supermarket.model.OrderSummary;
import supermarket.model.UserSession;
import supermarket.service.OrderService;
import supermarket.service.ProductService;
import supermarket.ui.components.AppButton;
import supermarket.ui.components.RoundedPanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("serial")
public final class OrderPanel extends JPanel {
    private final MainFrame frame; private final ProductService productService; private final OrderService orderService; private final UserSession session;
    private final JComboBox<Product> productBox = new JComboBox<>(); private final JSpinner quantity = new JSpinner(new SpinnerNumberModel(1,1,1,1));
    private final DefaultTableModel model = UiUtils.model("ID","Product","Unit price","Qty","Line total"); private final JTable table = new JTable(model);
    private final JLabel subtotal = totalLabel(); private final JLabel discount = totalLabel(); private final JLabel total = totalLabel();
    private final List<CartItem> cart = new ArrayList<>();

    public OrderPanel(MainFrame frame, ProductService productService, OrderService orderService, UserSession session) {
        this.frame=frame;this.productService=productService;this.orderService=orderService;this.session=session;setName("order");setLayout(new BorderLayout(0,16));setBackground(AppTheme.BACKGROUND);setBorder(BorderFactory.createEmptyBorder(6,6,6,6));
        JPanel header=new JPanel(new BorderLayout());header.setOpaque(false);JLabel title=new JLabel("New Order");title.setFont(AppTheme.TITLE);title.setForeground(AppTheme.TEXT);JLabel sub=new JLabel("Build the cart, confirm stock and complete the sale.");sub.setFont(AppTheme.SUBTITLE);sub.setForeground(AppTheme.MUTED);JPanel tt=new JPanel();tt.setOpaque(false);tt.setLayout(new BoxLayout(tt,BoxLayout.Y_AXIS));tt.add(title);tt.add(Box.createVerticalStrut(5));tt.add(sub);header.add(tt,BorderLayout.WEST);add(header,BorderLayout.NORTH);
        JPanel top=new JPanel(new BorderLayout(10,0));top.setBackground(AppTheme.SURFACE);top.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(AppTheme.BORDER),BorderFactory.createEmptyBorder(12,12,12,12)));
        productBox.setFont(AppTheme.BODY);productBox.setPreferredSize(new Dimension(420,44));productBox.setRenderer(new DefaultListCellRenderer(){@Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus){super.getListCellRendererComponent(list,value,index,selected,focus);if(value instanceof Product p)setText(p.getId()+" · "+p.getName()+"  —  "+UiUtils.money(p.getPrice())+"  ·  "+p.getQuantity()+" in stock");return this;}});
        top.add(productBox,BorderLayout.CENTER);quantity.setPreferredSize(new Dimension(90,44));top.add(quantity,BorderLayout.EAST);AppButton add=new AppButton("Add to cart");add.addActionListener(e->addSelected());top.add(add,BorderLayout.WEST);
        JPanel center=new JPanel(new BorderLayout(0,12));center.setOpaque(false);center.add(top,BorderLayout.NORTH);AppTheme.styleTable(table);center.add(new JScrollPane(table),BorderLayout.CENTER);add(center,BorderLayout.CENTER);

        RoundedPanel summary=new RoundedPanel(18,AppTheme.SURFACE);summary.setBorder(BorderFactory.createEmptyBorder(16,18,16,18));summary.setLayout(new BorderLayout(10,10));
        JPanel totals=new JPanel(new GridLayout(3,2,8,8));totals.setOpaque(false);totals.add(UiUtils.label("Subtotal"));totals.add(subtotal);totals.add(UiUtils.label("Discount"));totals.add(discount);JLabel totalTitle=UiUtils.label("Grand total");totalTitle.setFont(new Font("SansSerif",Font.BOLD,15));totals.add(totalTitle);total.addMouseListener(new java.awt.event.MouseAdapter(){});totals.add(total);summary.add(totals,BorderLayout.CENTER);
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));buttons.setOpaque(false);AppButton remove=new AppButton("Remove selected",new Color(232,235,241),AppTheme.TEXT);remove.addActionListener(e->removeSelected());buttons.add(remove);AppButton clear=new AppButton("Clear cart",new Color(232,235,241),AppTheme.TEXT);clear.addActionListener(e->clearCart());buttons.add(clear);AppButton complete=new AppButton("Complete sale");complete.addActionListener(e->complete());buttons.add(complete);summary.add(buttons,BorderLayout.SOUTH);add(summary,BorderLayout.SOUTH);
        refreshProducts();updateSummary();
    }

    private JLabel totalLabel(){JLabel l=new JLabel(UiUtils.money(0));l.setHorizontalAlignment(SwingConstants.RIGHT);l.setFont(new Font("SansSerif",Font.BOLD,15));l.setForeground(AppTheme.TEXT);return l;}
    public void refreshProducts(){try{Product selected=(Product)productBox.getSelectedItem();productBox.removeAllItems();for(Product p:productService.getProducts(true))if(p.getQuantity()>0)productBox.addItem(p);if(selected!=null)for(int i=0;i<productBox.getItemCount();i++)if(productBox.getItemAt(i).getId().equals(selected.getId()))productBox.setSelectedIndex(i);adjustMax();}catch(Exception ex){UiUtils.error(this,ex.getMessage());}}
    private void adjustMax(){Product p=(Product)productBox.getSelectedItem();int max=p==null?1:Math.max(1,p.getQuantity());SpinnerNumberModel m=(SpinnerNumberModel)quantity.getModel();m.setMaximum(max);if(((Integer)m.getNumber())>max)m.setValue(max);}
    private void addSelected(){Product p=(Product)productBox.getSelectedItem();if(p==null){UiUtils.error(this,"No active product with stock is available.");return;}int q=(Integer)quantity.getValue();CartItem existing=cart.stream().filter(i->i.getProduct().getId().equals(p.getId())).findFirst().orElse(null);int requested=q+(existing==null?0:existing.getQuantity());if(requested>p.getQuantity()){UiUtils.error(this,"Requested quantity exceeds available stock ("+p.getQuantity()+").");return;}if(existing==null)cart.add(new CartItem(p.copy(),q));else existing.setQuantity(requested);renderCart();}
    private void removeSelected(){int row=table.getSelectedRow();if(row<0){UiUtils.error(this,"Select an item in the cart first.");return;}String id=String.valueOf(table.getValueAt(row,0));cart.removeIf(i->i.getProduct().getId().equals(id));renderCart();}
    private void clearCart(){if(cart.isEmpty())return;if(UiUtils.confirm(this,"Clear all items from this cart?","Clear cart")){cart.clear();renderCart();}}
    private void renderCart(){model.setRowCount(0);for(CartItem i:cart)model.addRow(new Object[]{i.getProduct().getId(),i.getProduct().getName(),UiUtils.money(i.getProduct().getPrice()),i.getQuantity(),UiUtils.money(i.getTotal())});updateSummary();}
    private void updateSummary(){subtotal.setText(UiUtils.money(orderService.subtotal(cart)));discount.setText(UiUtils.money(orderService.discount(cart)));total.setText(UiUtils.money(orderService.total(cart)));}
    private void complete(){try{if(cart.isEmpty()){UiUtils.error(this,"Add at least one item before completing the sale.");return;}double amount=orderService.total(cart);if(!UiUtils.confirm(frame,"Complete this sale for "+UiUtils.money(amount)+"?","Confirm sale"))return;OrderSummary order=orderService.complete(session.getId(),cart);cart.clear();renderCart();refreshProducts();JTextArea receipt=new JTextArea("Sale completed successfully.\n\nOrder: "+order.getId()+"\nTotal: "+UiUtils.money(order.getTotal())+"\n\nReceipt saved inside data/receipts.");receipt.setEditable(false);receipt.setFont(new Font("Monospaced",Font.PLAIN,13));JOptionPane.showMessageDialog(frame,receipt,"Sale completed",JOptionPane.INFORMATION_MESSAGE);}catch(Exception ex){UiUtils.error(this,ex.getMessage());}}
}
