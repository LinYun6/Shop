package mall.ui;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import mall.model.Order;
import mall.service.Session;
import mall.service.ShopService;
import mall.util.Money;
import mall.util.Text;

import static mall.util.Text.*;

/** 买家与管理员复用订单展示；service 仍独立检查角色和归属。 */
public class OrderPanel extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;
    private final ShopService service;
    private final Ui.Labels labels = new Ui.Labels();
    private final Session session;
    private final boolean admin;
    private final Runnable afterChange;
    private final JTextField keyword=new JTextField(16);
    private final JTable table;

    public OrderPanel(ShopService service, Session session, boolean admin, Runnable afterChange) throws IOException {
        super(new BorderLayout()); this.service=service; this.session=session; this.admin=admin; this.afterChange=afterChange;
        table=labels.table(ORDER_ID,admin ? BUYER : PURCHASED_PRODUCTS,ORDER_TOTAL,STATUS,CREATED_AT,TRACKING_NUMBER);
        if (!admin) table.getColumnModel().getColumn(1).setPreferredWidth(300);
        JPanel top=Ui.bar(); top.add(labels.label(admin ? ADMIN_ORDER_SEARCH : BUYER_ORDER_SEARCH)); top.add(keyword); top.add(labels.button(FIND_REFRESH,"refresh",this));
        add(top,BorderLayout.NORTH); add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel bottom=Ui.bar(); bottom.add(labels.button(ORDER_DETAIL,"detail",this));
        if (admin) bottom.add(labels.button(SHIP,"ship",this));
        else {
            bottom.add(labels.button(PAY_FROM_BALANCE,"pay",this)); bottom.add(labels.button(CANCEL_UNPAID_ORDER,"cancel",this)); bottom.add(labels.button(CONFIRM_RECEIPT,"receive",this));
        }
        add(bottom,BorderLayout.SOUTH); refresh();
    }

    void updateLanguage() {
        labels.refresh();
    }

    public void refresh() throws IOException {
        Runnable restoreSelection = Ui.rememberSelection(table);
        List<Order> results = service.orders(session,keyword.getText());
        Ui.clear(table);
        for (Order o : results) {
            Ui.row(table,new Object[]{o.getId(),admin ? o.getUsername() : o.getProductSummary(),Money.format(o.getTotal()),Text.status(o.getStatus()),o.getCreatedAt(),o.getTracking()});
        }
        restoreSelection.run();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            String cmd=e.getActionCommand();
            if ("refresh".equals(cmd)) { refresh(); return; }
            int id=Ui.selectedId(table);
            if ("detail".equals(cmd)) { Ui.detail(this,ORDER_SNAPSHOT.text(),service.orderDetail(session,id)); return; }
            if ("pay".equals(cmd)) {
                String detail=service.orderDetail(session,id);
                if (!Ui.confirm(this,detail+"\n"+CONFIRM_PAYMENT.text())) return;
                service.pay(session,id);
            } else if ("cancel".equals(cmd)) {
                if (!Ui.confirm(this,CONFIRM_CANCEL.text(id))) return;
                service.cancel(session,id);
            } else if ("receive".equals(cmd)) {
                if (!Ui.confirm(this,CONFIRM_RECEIVED.text(id))) return;
                service.receive(session,id);
            } else if ("ship".equals(cmd)) {
                service.checkCanShip(session,id);
                String tracking=Ui.input(this,ENTER_TRACKING.text());
                if (tracking == null) return;
                service.ship(session,id,tracking);
            }
            refresh(); if (afterChange != null) afterChange.run();
            Ui.message(this,DONE.text());
        } catch (Exception ex) { Ui.error(this,ex); }
    }
}
