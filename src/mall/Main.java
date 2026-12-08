package mall;

import java.awt.Font;
import java.util.Enumeration;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import mall.dao.TextStore;
import mall.service.ShopService;
import mall.ui.LoginFrame;
import mall.ui.Ui;
import mall.util.Text;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    configureUi();
                    TextStore store = new TextStore(System.getProperty("mall.data", "data/shop.txt"));
                    store.initialize();
                    new LoginFrame(new ShopService(store)).setVisible(true);
                } catch (Exception e) { Ui.error(null,e); }
            }
        });
    }

    public static void configureUi() throws Exception {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        Enumeration<Object> keys=UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key=keys.nextElement();
            if (UIManager.get(key) instanceof FontUIResource) UIManager.put(key,new FontUIResource(Font.DIALOG,Font.PLAIN,14));
        }
        Ui.applyLanguage(Text.language());
    }
}
