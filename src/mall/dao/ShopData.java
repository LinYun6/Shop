package mall.dao;

import java.util.HashSet;
import java.util.List;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;
import mall.model.Address;
import mall.model.Order;
import mall.model.OrderItem;
import mall.model.Product;
import mall.model.User;
import mall.util.Text;
import mall.util.Text.Language;

/** 一次操作从文本文件读出的用户、商品和订单。 */
public final class ShopData {
    final NavigableMap<Integer, Account> accounts = new TreeMap<>();
    final NavigableMap<Integer, Product> products = new TreeMap<>();
    final Set<Integer> deletedProducts = new HashSet<>();
    final NavigableMap<Integer, Address> addresses = new TreeMap<>();
    final NavigableMap<Integer, NavigableMap<Integer, Integer>> carts = new TreeMap<>();
    final NavigableMap<Integer, Order> orders = new TreeMap<>();
    final NavigableMap<Integer, List<OrderItem>> orderItems = new TreeMap<>();
    int lastUserId;
    int lastProductId;
    int lastAddressId;
    int lastOrderId;

    static final class Account {
        User user;
        String password;

        Account(User user, String password) {
            this.user = user;
            this.password = password;
        }

        void setBalance(long balance) {
            user = new User(user.getId(), user.getUsername(), user.getRole(), balance);
        }
    }

    static ShopData demo() {
        ShopData data = new ShopData();
        data.accounts.put(1, new Account(new User(1, "admin", "ADMIN", 0), "admin123"));
        data.accounts.put(2, new Account(new User(2, "buyer", "BUYER", 100000), "123456"));
        data.products.put(1, new Product(1, Text.DEMO_NOTEBOOK.in(Language.CHINESE),
                Text.DEMO_NOTEBOOK_DESCRIPTION.in(Language.CHINESE), 1290, 50, true, "default-notebook.png"));
        data.products.put(2, new Product(2, Text.DEMO_MOUSE.in(Language.CHINESE),
                Text.DEMO_MOUSE_DESCRIPTION.in(Language.CHINESE), 5990, 20, true, "default-mouse.png"));
        data.products.put(3, new Product(3, Text.DEMO_PENS.in(Language.CHINESE),
                Text.DEMO_PENS_DESCRIPTION.in(Language.CHINESE), 1990, 60, true, "default-pens.png"));
        data.lastUserId = 2;
        data.lastProductId = 3;
        return data;
    }
}
