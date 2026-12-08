package mall.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JComboBox;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import mall.service.Session;
import mall.service.ShopService;
import mall.util.Text;

import static mall.util.Text.*;

public class LoginFrame extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;
    private final ShopService service;
    private final Ui.Labels labels = new Ui.Labels();
    private final JTextField username=new JTextField(18);
    private final JPasswordField password=new JPasswordField(18);
    private final JComboBox<String> role=new JComboBox<>();

    public LoginFrame(ShopService service) {
        this.service=service;
        labels.bind(() -> setTitle(LOGIN_TITLE.text()));
        labels.bind(() -> {
            int selected = Math.max(0, role.getSelectedIndex());
            role.setModel(new DefaultComboBoxModel<>(new String[]{BUYER.text(), ADMIN.text()}));
            role.setSelectedIndex(selected);
        });
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel root=new JPanel(new BorderLayout(12,18)); root.setBorder(BorderFactory.createEmptyBorder(24,28,24,28));
        root.add(Ui.header(labels.label(WELCOME), () -> {
            labels.refresh();
            pack();
        }), BorderLayout.NORTH);
        JPanel form=new JPanel(new GridLayout(3,2,8,12));
        form.add(labels.label(LOGIN_ROLE)); form.add(role);
        form.add(labels.label(USERNAME)); form.add(username); form.add(labels.label(PASSWORD)); form.add(password);
        root.add(form,BorderLayout.CENTER);
        JPanel bottom=new JPanel(new BorderLayout());
        JPanel buttons=Ui.bar(); buttons.add(labels.button(LOGIN,"login",this)); buttons.add(labels.button(REGISTER_ACCOUNT,"register",this)); buttons.add(labels.button(CHANGE_PASSWORD,"password",this));
        bottom.add(buttons,BorderLayout.NORTH);
        root.add(bottom,BorderLayout.SOUTH); setContentPane(root);
        getRootPane().setDefaultButton((javax.swing.JButton)buttons.getComponent(0));
        pack(); setResizable(false); setLocationRelativeTo(null);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            if ("login".equals(e.getActionCommand())) {
                boolean admin=role.getSelectedIndex()==1;
                Session session=service.login(username.getText(),new String(password.getPassword()),admin);
                if (admin) new AdminFrame(service,session).setVisible(true);
                else new BuyerFrame(service,session).setVisible(true);
                dispose();
            } else if ("password".equals(e.getActionCommand())) {
                String name=PasswordDialog.show(this,service,username.getText(),role.getSelectedIndex()==1);
                if (name!=null) { username.setText(name); password.setText(""); }
            } else {
                JTextField name=new JTextField(); JPasswordField pwd=new JPasswordField(); JPasswordField repeat=new JPasswordField();
                if (!Ui.form(this,REGISTER_BUYER.text(),new Text[]{USERNAME_LIMIT,PASSWORD_LIMIT,CONFIRM_PASSWORD},new JComponent[]{name,pwd,repeat})) return;
                String value=new String(pwd.getPassword());
                if (!value.equals(new String(repeat.getPassword()))) throw new IllegalArgumentException(PASSWORD_MISMATCH.text());
                service.register(name.getText(),value);
                username.setText(name.getText()); password.setText("");
                Ui.message(this,REGISTERED.text());
            }
        } catch (Exception ex) { Ui.error(this,ex); }
    }
}
