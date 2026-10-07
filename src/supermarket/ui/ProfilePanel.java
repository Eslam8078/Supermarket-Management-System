package supermarket.ui;

import supermarket.model.UserSession;
import supermarket.service.AuthService;
import supermarket.ui.components.AppButton;

import javax.swing.*;
import java.awt.*;

@SuppressWarnings("serial")
public final class ProfilePanel extends JPanel {
    private final MainFrame frame; private final AuthService authService; private final UserSession session;
    private final JTextField name=AppTheme.field("Full name"); private final JComboBox<String> gender=AppTheme.combo("Male","Female","Other"); private final JPasswordField password=AppTheme.passwordField();
    public ProfilePanel(MainFrame frame,AuthService authService,UserSession session){this.frame=frame;this.authService=authService;this.session=session;setName("profile");setLayout(new BorderLayout());setBackground(AppTheme.BACKGROUND);setBorder(BorderFactory.createEmptyBorder(6,6,6,6));
        JPanel head=new JPanel();head.setOpaque(false);head.setLayout(new BoxLayout(head,BoxLayout.Y_AXIS));JLabel t=new JLabel("My Profile");t.setFont(AppTheme.TITLE);t.setForeground(AppTheme.TEXT);JLabel s=new JLabel("Update your seller information and optionally change your password.");s.setFont(AppTheme.SUBTITLE);s.setForeground(AppTheme.MUTED);head.add(t);head.add(Box.createVerticalStrut(5));head.add(s);add(head,BorderLayout.NORTH);
        JPanel card=UiUtils.card(new GridLayout(0,2,12,12));card.setPreferredSize(new Dimension(620,260));name.setText(session.getName());gender.setSelectedItem(session.getGender());card.add(UiUtils.label("User ID"));JTextField id=AppTheme.field("User ID");id.setText(session.getId());id.setEditable(false);card.add(id);card.add(UiUtils.label("Full name"));card.add(name);card.add(UiUtils.label("Gender"));card.add(gender);card.add(UiUtils.label("New password"));card.add(password);
        AppButton save=new AppButton("Save changes");save.addActionListener(e->save());JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT));buttons.setOpaque(false);buttons.add(save);card.add(new JLabel());card.add(buttons);JPanel wrap=new JPanel(new FlowLayout(FlowLayout.LEFT,0,20));wrap.setOpaque(false);wrap.add(card);add(wrap,BorderLayout.CENTER);
    }
    private void save(){try{char[] p=password.getPassword();authService.updateSellerCredentials(session.getId(),name.getText(),String.valueOf(gender.getSelectedItem()),p);java.util.Arrays.fill(p,'\0');password.setText("");UiUtils.success(frame,"Profile updated successfully. Sign in again next time to load the latest display name.");}catch(Exception ex){UiUtils.error(this,ex.getMessage());}}
}
