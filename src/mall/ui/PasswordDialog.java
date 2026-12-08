package mall.ui;

import java.awt.Component;
import java.io.IOException;
import javax.swing.JComponent;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import mall.service.ShopService;
import mall.util.Text;

import static mall.util.Text.*;

/** 登录页改密：必须验证账户、角色和原密码。 */
public class PasswordDialog {
    public static String show(Component parent, ShopService service, String initialName, boolean admin) throws IOException {
        JTextField username=new JTextField(initialName);
        JPasswordField oldPassword=new JPasswordField();
        JPasswordField newPassword=new JPasswordField();
        JPasswordField repeat=new JPasswordField();
        if (!Ui.form(parent,(admin ? CHANGE_ADMIN_PASSWORD : CHANGE_BUYER_PASSWORD).text(),new Text[]{USERNAME,OLD_PASSWORD,NEW_PASSWORD_LIMIT,CONFIRM_NEW_PASSWORD},new JComponent[]{username,oldPassword,newPassword,repeat})) return null;
        String value=new String(newPassword.getPassword());
        if (!value.equals(new String(repeat.getPassword()))) throw new IllegalArgumentException(NEW_PASSWORD_MISMATCH.text());
        service.changePassword(username.getText(),new String(oldPassword.getPassword()),value,admin);
        Ui.message(parent,PASSWORD_CHANGED.text());
        return username.getText();
    }

    private PasswordDialog() { }
}
