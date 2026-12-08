package mall.dao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.StringJoiner;
import mall.model.Address;
import mall.model.Order;
import mall.model.OrderItem;
import mall.model.Product;
import mall.util.DemoProduct;
import mall.util.Text;

public class OrderDao {
    private Order withSummary(ShopData data, Order order) {
        StringJoiner summary = new StringJoiner(Text.language() == Text.Language.CHINESE ? "、" : ", ");
        for (OrderItem item : items(data, order.getId())) {
            summary.add(DemoProduct.name(item.getProductId(), item.getName()) + " × " + item.getQuantity());
        }
        return new Order(order.getId(), order.getUserId(), order.getUsername(), order.getTotal(),
                order.getStatus(), order.getReceiver(), order.getPhone(), order.getAddress(),
                order.getCreatedAt(), order.getTracking(), summary.toString());
    }

    public Order find(ShopData data, int id) {
        Order order = data.orders.get(id);
        return order == null ? null : withSummary(data, order);
    }

    public List<Order> list(ShopData data, Integer buyerId, String keyword) {
        List<Order> list = new ArrayList<>();
        for (Order order : data.orders.descendingMap().values()) {
            if ((buyerId == null || order.getUserId() == buyerId) && matches(data, order, keyword)) {
                list.add(withSummary(data, order));
            }
        }
        return list;
    }

    private boolean matches(ShopData data, Order order, String keyword) {
        if (Integer.toString(order.getId()).contains(keyword) || order.getUsername().contains(keyword)
                || Text.statusMatches(order.getStatus(), keyword)) {
            return true;
        }
        for (OrderItem item : items(data, order.getId())) {
            if (DemoProduct.matchesName(item.getProductId(), item.getName(), keyword)) return true;
        }
        return false;
    }

    public int create(ShopData data, int userId, long total, Address address, String time) {
        int id = data.lastOrderId = Math.incrementExact(data.lastOrderId);
        String username = data.accounts.get(userId).user.getUsername();
        data.orders.put(id, new Order(id, userId, username, total, "待支付", address.getReceiver(),
                address.getPhone(), address.getDetail(), time, ""));
        return id;
    }

    public void addItem(ShopData data, int orderId, Product product, int quantity) {
        data.orderItems.computeIfAbsent(orderId, key -> new ArrayList<>())
                .add(new OrderItem(product.getId(), product.getName(), product.getPrice(), quantity));
    }

    public List<OrderItem> items(ShopData data, int id) {
        return data.orderItems.getOrDefault(id, Collections.emptyList());
    }

    public int transition(ShopData data, int id, String from, String to, String tracking) {
        Order order = data.orders.get(id);
        if (order == null || !from.equals(order.getStatus())) return 0;
        data.orders.put(id, new Order(id, order.getUserId(), order.getUsername(), order.getTotal(), to,
                order.getReceiver(), order.getPhone(), order.getAddress(), order.getCreatedAt(), tracking));
        return 1;
    }
}
