package mall.ui;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import mall.model.Product;
import mall.model.User;
import mall.service.Session;
import mall.service.ShopService;
import mall.util.Money;
import mall.util.DemoProduct;
import mall.util.Text;

import static mall.util.Text.*;

public class AdminFrame extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;
    private final ShopService service;
    private final Ui.Labels labels = new Ui.Labels();
    private final Session session;
    private final JTextField keyword=new JTextField(22);
    private final JTable products=labels.table(ID,NAME,PRICE,AVAILABLE_STOCK,STATUS);
    private final ProductImagePanel productImage=new ProductImagePanel();
    private final JTable users=labels.table(USER_ID,USERNAME,BALANCE);
    private final OrderPanel orders;

    public AdminFrame(ShopService service, Session session) throws IOException {
        this.service=service; this.session=session;
        labels.bind(() -> setTitle(ADMIN_TITLE.text()));
        // 防止误用构造方法；真正的写权限仍由每个 service 方法检查。
        User admin = service.currentUser(session);
        if (!"ADMIN".equals(admin.getRole())) throw new IllegalArgumentException(NEEDS_ADMIN.text());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel root=new JPanel(new BorderLayout(8,8)); root.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        JPanel top=Ui.bar(); JLabel name = new JLabel();
        labels.bind(() -> name.setText(ADMIN_INFO.text(admin.getUsername())));
        top.add(name); top.add(labels.button(REFRESH_ALL,"refresh",this)); top.add(labels.button(LOGOUT,"logout",this)); root.add(Ui.header(top, this::languageChanged),BorderLayout.NORTH);
        JTabbedPane tabs=new JTabbedPane(); labels.tab(tabs,PRODUCTS_AND_STOCK,productPanel());
        orders=new OrderPanel(service,session,true,null); labels.tab(tabs,MANAGE_ORDERS,orders); labels.tab(tabs,BUYER_BALANCES,userPanel()); root.add(tabs,BorderLayout.CENTER);
        root.add(labels.label(BUYER_CAN_REFRESH),BorderLayout.SOUTH);
        setContentPane(root); setSize(1120,700); setLocationRelativeTo(null); refresh();
    }

    private JPanel productPanel() {
        JPanel panel=new JPanel(new BorderLayout()); JPanel top=Ui.bar();
        top.add(labels.label(SEARCH_BY_NAME)); top.add(keyword); top.add(labels.button(FIND,"search",this)); panel.add(top,BorderLayout.NORTH);
        panel.add(new JScrollPane(products),BorderLayout.CENTER);
        panel.add(productImage,BorderLayout.EAST);
        products.getColumnModel().getColumn(0).setPreferredWidth(55);
        products.getColumnModel().getColumn(0).setMaxWidth(70);
        products.getColumnModel().getColumn(1).setPreferredWidth(400);
        products.getColumnModel().getColumn(2).setPreferredWidth(105);
        products.getColumnModel().getColumn(2).setMinWidth(90);
        products.getColumnModel().getColumn(2).setMaxWidth(120);
        products.getColumnModel().getColumn(3).setPreferredWidth(80);
        products.getColumnModel().getColumn(3).setMinWidth(70);
        products.getColumnModel().getColumn(3).setMaxWidth(95);
        products.getColumnModel().getColumn(4).setPreferredWidth(65);
        products.getColumnModel().getColumn(4).setMaxWidth(75);
        products.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override public void valueChanged(ListSelectionEvent e) { if (!e.getValueIsAdjusting()) updateProductImage(); }
        });
        JPanel bottom=Ui.bar(); bottom.add(labels.button(ADD_PRODUCT,"addProduct",this)); bottom.add(labels.button(EDIT_PRODUCT,"editProduct",this)); bottom.add(labels.button(DELETE_PRODUCT,"deleteProduct",this)); bottom.add(labels.button(LIST_PRODUCT,"on",this)); bottom.add(labels.button(UNLIST_PRODUCT,"off",this)); bottom.add(labels.button(SET_STOCK,"stock",this)); panel.add(bottom,BorderLayout.SOUTH); return panel;
    }

    private JPanel userPanel() {
        JPanel panel=new JPanel(new BorderLayout()); panel.add(new JScrollPane(users),BorderLayout.CENTER);
        JPanel bottom=Ui.bar(); bottom.add(labels.button(SET_BALANCE,"balance",this)); bottom.add(labels.label(BALANCE_IS_TOTAL)); panel.add(bottom,BorderLayout.SOUTH); return panel;
    }

    private void search() throws IOException {
        Ui.clear(products);
        for (Product p:service.products(session,keyword.getText())) Ui.row(products,new Object[]{p.getId(),DemoProduct.name(p.getId(),p.getName()),Money.format(p.getPrice()),p.getStock(),(p.isActive() ? ON_SALE : NOT_LISTED).text()});
    }

    private void updateProductImage() {
        if (products.getSelectedRow()<0) { productImage.clear(); return; }
        try {
            int id=Ui.selectedId(products);
            Product p=service.product(session,id);
            productImage.showPhoto(DemoProduct.name(p.getId(),p.getName()),service.productImage(session,id));
        } catch(Exception e) { productImage.showPhoto(IMAGE_UNAVAILABLE.text(),null); }
    }

    public void refresh() throws IOException {
        search();
        Ui.clear(users);
        for (User u:service.buyers(session)) Ui.row(users,new Object[]{u.getId(),u.getUsername(),Money.format(u.getBalance())});
        orders.refresh();
    }

    private void languageChanged() {
        labels.refresh();
        orders.updateLanguage();
        Runnable restoreSelection = Ui.rememberSelection(products, users);
        try {
            refresh();
        } catch (Exception ex) {
            Ui.error(this,ex);
        } finally {
            restoreSelection.run();
            updateProductImage();
        }
    }

    private void editProduct(boolean add) throws IOException {
        int id=add ? 0 : Ui.selectedId(products);
        Product product=add ? null : service.product(session,id);
        JTextField name=new JTextField(); JTextArea description=new JTextArea(3,20); description.setLineWrap(true); description.setWrapStyleWord(true);
        JTextField price=new JTextField(); JTextField stock=new JTextField("0"); JCheckBox active=new JCheckBox(LIST_PRODUCT.text(),true);
        ImagePicker photo=new ImagePicker(product!=null && !product.getImagePath().isEmpty());
        if (product != null) {
            name.setText(DemoProduct.name(product.getId(),product.getName())); description.setText(DemoProduct.description(product)); price.setText(Money.format(product.getPrice())); stock.setText(String.valueOf(product.getStock())); active.setSelected(product.isActive());
        }
        String initialName = name.getText();
        String initialDescription = description.getText();
        if (!Ui.form(this,(add ? ADD_PRODUCT : EDIT_PRODUCT_TITLE).text(),
                new Text[]{NAME,DESCRIPTION,UNIT_PRICE,STOCK_INTEGER,SALE_STATUS,OPTIONAL_PHOTO},new JComponent[]{name,new JScrollPane(description),price,stock,active,photo})) return;
        String savedName = product != null && initialName.equals(name.getText()) ? product.getName() : name.getText();
        String savedDescription = product != null && initialDescription.equals(description.getText())
                ? product.getDescription() : description.getText();
        service.saveProduct(session,id,savedName,savedDescription,Money.parse(price.getText()),Integer.parseInt(stock.getText().trim()),active.isSelected(),photo.getSelectedFile(),photo.isRemoveRequested());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            String cmd=e.getActionCommand();
            if ("logout".equals(cmd)) { new LoginFrame(service).setVisible(true); dispose(); return; }
            if ("search".equals(cmd)) { search(); return; }
            if ("addProduct".equals(cmd)) editProduct(true);
            else if ("editProduct".equals(cmd)) editProduct(false);
            else if ("deleteProduct".equals(cmd)) {
                int id=Ui.selectedId(products); Product p=service.product(session,id);
                if (Ui.confirm(this,CONFIRM_DELETE_PRODUCT.text(DemoProduct.name(p.getId(),p.getName())))) service.deleteProduct(session,id);
            }
            else if ("on".equals(cmd) || "off".equals(cmd)) service.setActive(session,Ui.selectedId(products),"on".equals(cmd));
            else if ("stock".equals(cmd)) {
                int id=Ui.selectedId(products); Product p=service.product(session,id);
                String value=Ui.input(this,ENTER_STOCK.text(DemoProduct.name(p.getId(),p.getName())),String.valueOf(p.getStock()));
                if (value == null) return; service.setStock(session,id,Integer.parseInt(value.trim()));
            } else if ("balance".equals(cmd)) {
                int id=Ui.selectedId(users); int row=users.getSelectedRow();
                String value=Ui.input(this,ENTER_BALANCE.text(users.getValueAt(row,1)),users.getValueAt(row,2));
                if (value == null) return; long cents=Money.parse(value);
                if (Ui.confirm(this,CONFIRM_BALANCE.text(Money.format(cents)))) service.setBalance(session,id,cents);
            }
            refresh();
        } catch (Exception ex) { Ui.error(this,ex); }
    }
}
