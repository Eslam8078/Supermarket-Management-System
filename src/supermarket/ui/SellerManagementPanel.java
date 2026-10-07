package supermarket.ui;

import supermarket.model.Seller;
import supermarket.service.SellerService;
import supermarket.ui.components.AppButton;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

@SuppressWarnings("serial")
public final class SellerManagementPanel extends JPanel {
    private final MainFrame frame; private final SellerService service;
    private final DefaultTableModel model = UiUtils.model("ID", "Name", "Gender", "Status");
    private final JTable table = new JTable(model); private final JTextField search = AppTheme.field("Search sellers");
    private List<Seller> sellers = List.of();

    public SellerManagementPanel(MainFrame frame, SellerService service) {
        this.frame=frame; this.service=service; setName("sellers"); setLayout(new BorderLayout(0,16)); setBackground(AppTheme.BACKGROUND); setBorder(BorderFactory.createEmptyBorder(6,6,6,6));
        JPanel header=new JPanel(new BorderLayout(12,0)); header.setOpaque(false);
        JPanel titles=new JPanel(); titles.setOpaque(false); titles.setLayout(new BoxLayout(titles,BoxLayout.Y_AXIS));
        JLabel title=new JLabel("Sellers"); title.setFont(AppTheme.TITLE); title.setForeground(AppTheme.TEXT); JLabel sub=new JLabel("Manage seller accounts and access status."); sub.setFont(AppTheme.SUBTITLE); sub.setForeground(AppTheme.MUTED); titles.add(title); titles.add(Box.createVerticalStrut(5)); titles.add(sub); header.add(titles,BorderLayout.WEST);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0)); actions.setOpaque(false); search.setPreferredSize(new Dimension(220,42)); actions.add(search);
        AppButton add=new AppButton("+ Add seller"); add.addActionListener(e->openDialog(null)); actions.add(add); AppButton edit=new AppButton("Edit",new Color(232,235,241),AppTheme.TEXT); edit.addActionListener(e->editSelected()); actions.add(edit); AppButton toggle=new AppButton("Toggle status",new Color(232,235,241),AppTheme.TEXT); toggle.addActionListener(e->toggleSelected()); actions.add(toggle); JButton refresh=new JButton("↻"); refresh.setFocusPainted(false); refresh.addActionListener(e->refresh()); actions.add(refresh); header.add(actions,BorderLayout.EAST); add(header,BorderLayout.NORTH);
        AppTheme.styleTable(table); table.getColumnModel().getColumn(0).setPreferredWidth(90); table.getColumnModel().getColumn(1).setPreferredWidth(260); table.getColumnModel().getColumn(3).setPreferredWidth(100); add(new JScrollPane(table),BorderLayout.CENTER);
        search.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){filter();}public void removeUpdate(DocumentEvent e){filter();}public void changedUpdate(DocumentEvent e){filter();}}); refresh();
    }
    public void refresh(){try{sellers=service.getSellers();filter();}catch(Exception ex){UiUtils.error(this,ex.getMessage());}}
    private void filter(){String q=search.getText().trim().toLowerCase(); model.setRowCount(0); for(Seller s:sellers){if(!q.isEmpty()&&!s.getId().toLowerCase().contains(q)&&!s.getName().toLowerCase().contains(q))continue; model.addRow(new Object[]{s.getId(),s.getName(),s.getGender(),s.isActive()?"Active":"Inactive"});}}
    private Seller selected(){int row=table.getSelectedRow(); if(row<0)return null; String id=String.valueOf(table.getValueAt(row,0)); return sellers.stream().filter(s->s.getId().equals(id)).findFirst().orElse(null);}
    private void editSelected(){Seller s=selected(); if(s==null){UiUtils.error(this,"Select a seller first.");return;}openDialog(s);}
    private void toggleSelected(){Seller s=selected(); if(s==null){UiUtils.error(this,"Select a seller first.");return;}String a=s.isActive()?"deactivate":"activate";if(!UiUtils.confirm(this,"Do you want to "+a+" seller '"+s.getName()+"'?","Change status"))return;try{service.setActive(s.getId(),!s.isActive());refresh();UiUtils.success(this,"Seller status updated.");}catch(Exception ex){UiUtils.error(this,ex.getMessage());}}
    private void openDialog(Seller existing){
        JTextField id=AppTheme.field("Seller ID"); id.setText(existing==null?"":existing.getId()); id.setEditable(existing==null);
        JTextField name=AppTheme.field("Full name"); name.setText(existing==null?"":existing.getName());
        JComboBox<String> gender=AppTheme.combo("Male","Female","Other"); if (existing != null) { String g = existing.getGender(); if ("female".equalsIgnoreCase(g)) gender.setSelectedItem("Female"); else if ("other".equalsIgnoreCase(g)) gender.setSelectedItem("Other"); else gender.setSelectedItem("Male"); }
        JPasswordField pass=AppTheme.passwordField();
        JPanel form=new JPanel(new GridLayout(0,2,10,10)); form.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        form.add(UiUtils.label("Seller ID"));form.add(id);form.add(UiUtils.label("Name"));form.add(name);form.add(UiUtils.label("Gender"));form.add(gender);form.add(UiUtils.label(existing==null?"Password":"New password (optional)"));form.add(pass);
        int result=JOptionPane.showConfirmDialog(frame,form,existing==null?"Add seller":"Edit seller",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);if(result!=JOptionPane.OK_OPTION)return;
        try{char[] p=pass.getPassword();if(existing==null)service.add(id.getText(),name.getText(),String.valueOf(gender.getSelectedItem()),p);else service.update(existing.getId(),name.getText(),String.valueOf(gender.getSelectedItem()),p);java.util.Arrays.fill(p,'\0');refresh();UiUtils.success(this,"Seller saved successfully.");}catch(Exception ex){UiUtils.error(this,ex.getMessage());}
    }
}
