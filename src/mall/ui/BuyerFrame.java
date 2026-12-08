package mall.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import mall.model.Address;
import mall.model.CartItem;
import mall.model.Product;
import mall.model.User;
import mall.service.Session;
import mall.service.ShopService;
import mall.util.Money;
import mall.util.DemoProduct;
import mall.util.Text;

import static mall.util.Text.*;

public class BuyerFrame extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;
    private final ShopService service;
    private final Ui.Labels labels = new Ui.Labels();
    private final Session session;
    private final JLabel userInfo=new JLabel();
    private final JLabel cartInfo=new JLabel();
    private final JTextField keyword=new JTextField(22);
    private final JTable products=labels.table(ID,PRODUCT_NAME,UNIT_PRICE,STOCK);
    private final ProductImagePanel productImage=new ProductImagePanel();
    private final JTable cart=labels.table(PRODUCT_ID,PRODUCT_NAME,CURRENT_PRICE,QUANTITY,SUBTOTAL,STATUS);
    private final JTable addresses=labels.table(ID,RECEIVER,PHONE,ADDRESS_DETAIL);
    private final JComboBox<Address> addressChoice=new JComboBox<Address>();
    private final OrderPanel orders;
    private final JTabbedPane tabs=new JTabbedPane();

    public BuyerFrame(ShopService service, Session session) throws IOException {
        this.service=service; this.session=session;
        labels.bind(() -> setTitle(BUYER_TITLE.text()));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel root=new JPanel(new BorderLayout(8,8)); root.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        JPanel top=Ui.bar(); top.add(userInfo); top.add(labels.button(RECHARGE,"recharge",this)); top.add(labels.button(REFRESH_ALL,"refresh",this)); top.add(labels.button(LOGOUT,"logout",this)); root.add(Ui.header(top, this::languageChanged),BorderLayout.NORTH);
        labels.tab(tabs,BROWSE,productPanel()); labels.tab(tabs,CART,cartPanel()); labels.tab(tabs,SHIPPING_ADDRESS,addressPanel());
        orders=new OrderPanel(service,session,false,new Runnable() {
            @Override public void run() { try { refresh(); } catch (IOException e) { Ui.error(BuyerFrame.this,e); } }
        });
        labels.tab(tabs,MY_ORDERS,orders); root.add(tabs,BorderLayout.CENTER);
        root.add(labels.label(LATEST_ORDER_VALUES),BorderLayout.SOUTH);
        setContentPane(root); setSize(1120,700); setLocationRelativeTo(null); refresh();
    }

    private JPanel productPanel() {
        JPanel panel=new JPanel(new BorderLayout()); JPanel top=Ui.bar();
        top.add(labels.label(SEARCH_BY_NAME)); top.add(keyword); top.add(labels.button(SEARCH,"search",this));
        panel.add(top,BorderLayout.NORTH); panel.add(new JScrollPane(products),BorderLayout.CENTER);
        panel.add(productImage,BorderLayout.EAST);
        products.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override public void valueChanged(ListSelectionEvent e) { if (!e.getValueIsAdjusting()) updateProductImage(); }
        });
        JPanel bottom=Ui.bar(); bottom.add(labels.button(DETAIL,"detail",this)); bottom.add(labels.button(ADD_TO_CART,"addCart",this)); panel.add(bottom,BorderLayout.SOUTH); return panel;
    }

    private JPanel cartPanel() {
        JPanel panel=new JPanel(new BorderLayout()); panel.add(new JScrollPane(cart),BorderLayout.CENTER);
        JPanel top=Ui.bar(); top.add(labels.button(REFRESH_CART,"refresh",this)); top.add(labels.button(CHANGE_QUANTITY,"quantity",this)); top.add(labels.button(REMOVE_PRODUCT,"remove",this)); top.add(cartInfo); panel.add(top,BorderLayout.NORTH);
        JPanel bottom=Ui.bar();
        bottom.add(labels.label(SHIPPING_ADDRESS));
        JLabel addressPrototype = new JLabel();
        labels.bind(() -> {
            addressPrototype.setText(ADDRESS_EXAMPLE.text());
            addressChoice.setPreferredSize(new Dimension(addressPrototype.getPreferredSize().width + 25,
                    addressChoice.getPreferredSize().height));
        });
        bottom.add(addressChoice);
        bottom.add(labels.button(CHECKOUT,"checkout",this));
        panel.add(bottom,BorderLayout.SOUTH);
        return panel;
    }

    private JPanel addressPanel() {
        JPanel panel=new JPanel(new BorderLayout()); panel.add(new JScrollPane(addresses),BorderLayout.CENTER);
        JPanel bottom=Ui.bar(); bottom.add(labels.button(ADD_ADDRESS,"addAddress",this)); bottom.add(labels.button(EDIT_ADDRESS,"editAddress",this)); bottom.add(labels.button(DELETE_ADDRESS,"deleteAddress",this)); panel.add(bottom,BorderLayout.SOUTH); return panel;
    }

    private void search() throws IOException {
        Ui.clear(products);
        for (Product p : service.products(session,keyword.getText())) Ui.row(products,new Object[]{p.getId(),DemoProduct.name(p.getId(),p.getName()),Money.format(p.getPrice()),p.getStock()});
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
        User u=service.currentUser(session); userInfo.setText(BUYER_INFO.text(u.getUsername(),Money.format(u.getBalance())));
        search(); Ui.clear(cart); long total=0;
        for (CartItem item : service.cart(session)) {
            Product p=item.getProduct(); long subtotal=p.getPrice()*item.getQuantity(); total += subtotal;
            Text state=!p.isActive() ? OFF_SALE : (p.getStock()<item.getQuantity() ? OUT_OF_STOCK : AVAILABLE);
            Ui.row(cart,new Object[]{p.getId(),DemoProduct.name(p.getId(),p.getName()),Money.format(p.getPrice()),item.getQuantity(),Money.format(subtotal),state.text()});
        }
        cartInfo.setText(CART_TOTAL.text(Money.format(total)));
        Address old=(Address)addressChoice.getSelectedItem();
        Ui.clear(addresses); addressChoice.removeAllItems();
        for (Address a : service.addresses(session)) {
            Ui.row(addresses,new Object[]{a.getId(),a.getReceiver(),a.getPhone(),a.getDetail()}); addressChoice.addItem(a);
            if (old != null && old.getId()==a.getId()) addressChoice.setSelectedItem(a);
        }
        orders.refresh();
    }

    private void languageChanged() {
        labels.refresh();
        orders.updateLanguage();
        Runnable restoreSelection = Ui.rememberSelection(products, cart, addresses);
        try {
            refresh();
        } catch (Exception ex) {
            Ui.error(this,ex);
        } finally {
            restoreSelection.run();
            updateProductImage();
        }
    }

    private void editAddress(boolean add) throws IOException {
        int id=add ? 0 : Ui.selectedId(addresses);
        JTextField receiver=new JTextField(); JTextField phone=new JTextField(); JTextField detail=new JTextField();
        if (!add) {
            List<Address> list=service.addresses(session);
            boolean found=false;
            for (Address a : list) if (a.getId()==id) { receiver.setText(a.getReceiver()); phone.setText(a.getPhone()); detail.setText(a.getDetail()); found=true; }
            if (!found) throw new IllegalArgumentException(ADDRESS_CHANGED.text());
        }
        if (Ui.form(this,(add ? ADD_SHIPPING_ADDRESS : EDIT_SHIPPING_ADDRESS).text(),new Text[]{RECEIVER,PHONE,ADDRESS_DETAIL},new JComponent[]{receiver,phone,detail})) service.saveAddress(session,id,receiver.getText(),phone.getText(),detail.getText());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            String cmd=e.getActionCommand();
            if ("logout".equals(cmd)) { new LoginFrame(service).setVisible(true); dispose(); return; }
            if ("recharge".equals(cmd)) {
                String value=Ui.input(this,ENTER_RECHARGE.text()); if (value==null) return;
                long amount=Money.parse(value);
                if (!Ui.confirm(this,CONFIRM_RECHARGE.text(Money.format(amount)))) return;
                service.recharge(session,amount); refresh();
                Ui.message(this,RECHARGE_DONE.text(Money.format(service.currentUser(session).getBalance()))); return;
            }
            if ("search".equals(cmd)) { search(); return; }
            if ("detail".equals(cmd)) {
                Product p=service.product(session,Ui.selectedId(products));
                Ui.detail(this,PRODUCT_DETAIL.text(),PRODUCT_DETAIL_TEXT.text(DemoProduct.name(p.getId(),p.getName()),
                        Money.format(p.getPrice()),p.getStock(),DemoProduct.description(p))); return;
            }
            if ("addCart".equals(cmd) || "quantity".equals(cmd)) {
                int id=Ui.selectedId("addCart".equals(cmd) ? products : cart);
                String value=Ui.input(this,ENTER_QUANTITY.text(),"1"); if (value == null) return;
                service.putCart(session,id,Integer.parseInt(value.trim()),"addCart".equals(cmd));
            } else if ("remove".equals(cmd)) service.removeCart(session,Ui.selectedId(cart));
            else if ("addAddress".equals(cmd)) editAddress(true);
            else if ("editAddress".equals(cmd)) editAddress(false);
            else if ("deleteAddress".equals(cmd)) {
                int id=Ui.selectedId(addresses); if (Ui.confirm(this,CONFIRM_DELETE_ADDRESS.text())) service.deleteAddress(session,id);
            } else if ("checkout".equals(cmd)) {
                Address a=(Address)addressChoice.getSelectedItem(); if (a == null) throw new IllegalArgumentException(ADD_ADDRESS_FIRST.text());
                if (!Ui.confirm(this,CONFIRM_CHECKOUT.text(a))) return;
                int id=service.checkout(session,a.getId()); refresh(); tabs.setSelectedComponent(orders);
                Ui.message(this,ORDER_CREATED.text(id)); return;
            }
            refresh();
        } catch (Exception ex) { Ui.error(this,ex); }
    }
}
