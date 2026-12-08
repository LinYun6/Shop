package mall.service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import mall.dao.AccountDao;
import mall.dao.CartDao;
import mall.dao.CatalogDao;
import mall.dao.OrderDao;
import mall.dao.ShopData;
import mall.dao.TextStore;
import mall.model.Address;
import mall.model.CartItem;
import mall.model.Order;
import mall.model.OrderItem;
import mall.model.Product;
import mall.model.User;
import mall.util.DemoProduct;
import mall.util.Money;
import mall.util.Text;
import mall.util.ProductImages;

import static mall.util.Text.*;

/** 两种角色共同调用的业务层。DAO 处理集合中的数据，界面调用业务方法。 */
public class ShopService {
    private final TextStore store;
    private final ProductImages images;
    private final AccountDao accounts = new AccountDao();
    private final CatalogDao catalog = new CatalogDao();
    private final CartDao carts = new CartDao();
    private final OrderDao orders = new OrderDao();

    public ShopService(TextStore store) {
        this.store = store;
        this.images = new ProductImages(store.getPath());
    }

    private String text(String value, String label, int max) {
        if (value == null || value.trim().length() == 0 || value.trim().length() > max) {
            throw new BusinessException(FIELD_LENGTH.text(label, max));
        }
        return value.trim();
    }

    private User require(ShopData data, Session session, String role) {
        if (session == null) throw new BusinessException(LOGIN_FIRST.text());
        User user = accounts.find(data, session.getUserId());
        if (user == null) throw new BusinessException(USER_NOT_FOUND.text());
        if (role != null && !role.equals(user.getRole())) throw new BusinessException(FORBIDDEN.text());
        return user;
    }

    private String accountName(String value) {
        if (value==null || value.trim().isEmpty()) throw new BusinessException(USERNAME_REQUIRED.text());
        return value.trim();
    }

    private void newPassword(String value) {
        if (value==null || value.trim().isEmpty() || value.codePointCount(0,value.length())>20) throw new BusinessException(PASSWORD_LENGTH.text());
    }

    private void quantity(int n) {
        if (n < 1 || n > 1000000) throw new BusinessException(QUANTITY_RANGE.text());
    }

    private void stock(ShopData data, int id, int stock) {
        if (stock < 0 || stock > 1000000) throw new BusinessException(STOCK_RANGE.text());
        if (stock + catalog.reserved(data,id) > 1000000L) throw new BusinessException(RESERVED_STOCK_LIMIT.text());
    }

    private Product existingProduct(ShopData data, int id) {
        Product p = catalog.find(data,id);
        if (p == null) throw new BusinessException(PRODUCT_NOT_FOUND.text());
        return p;
    }

    private Order accessibleOrder(ShopData data, Session session, int id) {
        User user = require(data,session,null);
        Order order = orders.find(data,id);
        if (order == null) throw new BusinessException(ORDER_NOT_FOUND.text());
        if (!"ADMIN".equals(user.getRole()) && order.getUserId() != user.getId()) throw new BusinessException(ORDER_FORBIDDEN.text());
        return order;
    }

    public Session login(String username, String password, boolean admin) throws IOException {
        username = accountName(username);
        if (password == null || password.length() == 0) throw new BusinessException(PASSWORD_REQUIRED.text());
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            User user = accounts.login(data,username,password);
            String role = admin ? "ADMIN" : "BUYER";
            if (user == null || !role.equals(user.getRole())) throw new BusinessException(LOGIN_INVALID.text());
            return new Session(user.getId());
        }
    }

    public void register(String username, String password) throws IOException {
        username = accountName(username);
        if (username.codePointCount(0,username.length())>10) throw new BusinessException(USERNAME_LENGTH.text());
        newPassword(password);
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            if (accounts.nameExists(data,username)) throw new BusinessException(USERNAME_EXISTS.text());
            accounts.register(data,username,password);
            access.save();
        }
    }

    public User currentUser(Session session) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            return require(data,session,null);
        }
    }

    public void changePassword(String username, String oldPassword, String newPassword, boolean admin) throws IOException {
        username=accountName(username);
        if (oldPassword==null || oldPassword.length()==0) throw new BusinessException(OLD_PASSWORD_REQUIRED.text());
        newPassword(newPassword);
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            User user=accounts.login(data,username,oldPassword);
            String role=admin ? "ADMIN" : "BUYER";
            if (user==null || !role.equals(user.getRole())) throw new BusinessException(PASSWORD_CHANGE_INVALID.text());
            if (accounts.changePassword(data,user.getId(),oldPassword,newPassword)!=1) throw new BusinessException(OLD_PASSWORD_INVALID.text());
            access.save();
        }
    }

    public void recharge(Session session, long amount) throws IOException {
        if (amount<=0 || amount>Money.MAX_MONEY) throw new BusinessException(RECHARGE_RANGE.text());
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            User user=require(data,session,"BUYER");
            if (accounts.recharge(data,user.getId(),amount,Money.MAX_MONEY)!=1) throw new BusinessException(RECHARGE_OVERFLOW.text());
            access.save();
        }
    }

    public List<Product> products(Session session, String keyword) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            User user = require(data,session,null);
            return catalog.search(data,keyword == null ? "" : keyword.trim(),"ADMIN".equals(user.getRole()));
        }
    }

    public Product product(Session session, int id) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            User user = require(data,session,null);
            Product p = existingProduct(data,id);
            if (!p.isActive() && !"ADMIN".equals(user.getRole())) throw new BusinessException(PRODUCT_UNLISTED.text());
            return p;
        }
    }

    public void saveProduct(Session session, int id, String name, String description, long price, int stock, boolean active) throws IOException {
        saveProduct(session,id,name,description,price,stock,active,null,false);
    }

    public void setActive(Session session, int id, boolean active) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            require(data,session,"ADMIN");
            existingProduct(data,id);
            catalog.setActive(data,id,active);
            access.save();
        }
    }

    public void deleteProduct(Session session, int id) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            require(data,session,"ADMIN"); existingProduct(data,id);
            catalog.delete(data,id);
            access.save();
        }
    }

    /** 无需选择分类的商品保存入口；照片由业务层检查权限后导入。 */
    public void saveProduct(Session session, int id, String name, String description, long price, int stock, boolean active, File photo, boolean removePhoto) throws IOException {
        name=text(name,PRODUCT_NAME.text(),80); description=text(description,DESCRIPTION.text(),2000);
        if (price<1 || price>1000000000L) throw new BusinessException(PRICE_RANGE.text());
        String imported=null;
        boolean committed=false;
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            require(data,session,"ADMIN");
            Product old=id==0 ? null : existingProduct(data,id);
            stock(data,id,stock);
            String imagePath=old==null || removePhoto ? "" : old.getImagePath();
            if (photo!=null) { imported=images.importFile(photo); imagePath=imported; }
            catalog.saveProduct(data,id,name,description,price,stock,active,imagePath);
            access.save();
            committed=true;
        } finally {
            if (!committed && imported!=null) images.discard(imported);
        }
    }

    public File productImage(Session session, int id) throws IOException {
        Product p=product(session,id);
        return images.resolve(p.getImagePath());
    }

    public void setStock(Session session, int id, int value) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            require(data,session,"ADMIN");
            existingProduct(data,id);
            stock(data,id,value);
            catalog.setStock(data,id,value);
            access.save();
        }
    }

    public List<User> buyers(Session session) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            require(data,session,"ADMIN");
            return accounts.buyers(data);
        }
    }

    public void setBalance(Session session, int id, long balance) throws IOException {
        if (balance < 0 || balance > Money.MAX_MONEY) throw new BusinessException(BALANCE_RANGE.text());
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            require(data,session,"ADMIN");
            if (accounts.setBalance(data,id,balance) != 1) throw new BusinessException(BUYER_NOT_FOUND.text());
            access.save();
        }
    }

    public List<Address> addresses(Session session) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            User u=require(data,session,"BUYER");
            return accounts.addresses(data,u.getId());
        }
    }

    public void saveAddress(Session session, int id, String receiver, String phone, String detail) throws IOException {
        receiver=text(receiver,RECEIVER.text(),40); detail=text(detail,ADDRESS_DETAIL.text(),200);
        if (phone==null || phone.trim().isEmpty()) throw new BusinessException(PHONE_REQUIRED.text());
        phone=phone.trim();
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            User u=require(data,session,"BUYER");
            if (id != 0 && accounts.address(data,id,u.getId()) == null) throw new BusinessException(ADDRESS_NOT_FOUND.text());
            accounts.saveAddress(data,id,u.getId(),receiver,phone,detail);
            access.save();
        }
    }

    public void deleteAddress(Session session, int id) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            User u=require(data,session,"BUYER");
            if (accounts.address(data,id,u.getId()) == null) throw new BusinessException(ADDRESS_NOT_FOUND.text());
            accounts.deleteAddress(data,id);
            access.save();
        }
    }

    public List<CartItem> cart(Session session) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            User u=require(data,session,"BUYER");
            return carts.list(data,u.getId());
        }
    }

    /** add=true表示在原数量上增加，false表示修改为指定数量。 */
    public void putCart(Session session, int productId, int number, boolean add) throws IOException {
        quantity(number);
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            User u=require(data,session,"BUYER");
            Product p=existingProduct(data,productId);
            if (!p.isActive()) throw new BusinessException(PRODUCT_UNLISTED.text());
            int total=number;
            if (add) total += carts.quantity(data,u.getId(),productId);
            quantity(total);
            if (total > p.getStock()) throw new BusinessException(LOW_STOCK_NUMBER.text(p.getStock()));
            carts.put(data,u.getId(),productId,total);
            access.save();
        }
    }

    public void removeCart(Session session, int productId) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            User u=require(data,session,"BUYER"); carts.remove(data,u.getId(),productId);
            access.save();
        }
    }

    /** 记录下单时的商品和地址，将订单、库存和购物车一并保存。 */
    public int checkout(Session session, int addressId) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            User u=require(data,session,"BUYER");
            Address address=accounts.address(data,addressId,u.getId());
            if (address == null) throw new BusinessException(SELECT_OWN_ADDRESS.text());
            List<CartItem> items=carts.list(data,u.getId());
            if (items.isEmpty()) throw new BusinessException(CART_EMPTY.text());
            long total=0;
            for (CartItem item : items) {
                Product p=item.getProduct();
                quantity(item.getQuantity());
                if (!p.isActive()) throw new BusinessException(NAMED_PRODUCT_UNLISTED.text(DemoProduct.name(p.getId(), p.getName())));
                if (p.getStock() < item.getQuantity()) throw new BusinessException(NAMED_PRODUCT_LOW_STOCK.text(DemoProduct.name(p.getId(), p.getName())));
                total += p.getPrice() * item.getQuantity();
                if (total > Money.MAX_MONEY) throw new BusinessException(ORDER_LIMIT.text());
            }
            String time=LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            int id=orders.create(data,u.getId(),total,address,time);
            for (CartItem item : items) {
                if (catalog.deductStock(data,item.getProduct().getId(),item.getQuantity()) != 1) throw new BusinessException(STOCK_CHANGED.text());
                orders.addItem(data,id,item.getProduct(),item.getQuantity());
            }
            carts.clear(data,u.getId());
            access.save();
            return id;
        }
    }

    public List<Order> orders(Session session, String keyword) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            User u=require(data,session,null);
            Integer buyerId = "ADMIN".equals(u.getRole()) ? null : u.getId();
            return orders.list(data, buyerId, keyword == null ? "" : keyword.trim());
        }
    }

    public String orderDetail(Session session, int id) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            Order o=accessibleOrder(data,session,id);
            StringBuilder b=new StringBuilder();
            b.append(ORDER_DETAIL_HEADER.text(id, Text.status(o.getStatus()), o.getUsername(),
                    o.getCreatedAt(), o.getReceiver(), o.getPhone(), o.getAddress(), o.getTracking()));
            for (OrderItem item : orders.items(data,id)) {
                b.append(DemoProduct.name(item.getProductId(), item.getName())).append("  ￥").append(Money.format(item.getPrice())).append(" × ").append(item.getQuantity()).append(" = ￥").append(Money.format(item.getPrice()*item.getQuantity())).append("\n");
            }
            b.append(ORDER_DETAIL_TOTAL.text(Money.format(o.getTotal())));
            return b.toString();
        }
    }

    public void pay(Session session, int id) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            User u=require(data,session,"BUYER");
            Order o=accessibleOrder(data,session,id);
            if (!"待支付".equals(o.getStatus())) throw new BusinessException(CANNOT_PAY.text());
            if (accounts.deduct(data,u.getId(),o.getTotal()) != 1) throw new BusinessException(INSUFFICIENT_BALANCE.text());
            if (orders.transition(data,id,"待支付","待发货","") != 1) throw new BusinessException(ORDER_STATUS_CHANGED.text());
            access.save();
        }
    }

    public void cancel(Session session, int id) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            require(data,session,"BUYER");
            Order o=accessibleOrder(data,session,id);
            if (!"待支付".equals(o.getStatus())) throw new BusinessException(CANNOT_CANCEL.text());
            if (orders.transition(data,id,"待支付","已取消","") != 1) throw new BusinessException(ORDER_STATUS_CHANGED.text());
            for (OrderItem item : orders.items(data,id)) catalog.restoreStock(data,item.getProductId(),item.getQuantity());
            access.save();
        }
    }

    private void requireShippable(ShopData data, Session session, int id) {
        require(data,session,"ADMIN");
        Order order=accessibleOrder(data,session,id);
        if (!"待发货".equals(order.getStatus())) throw new BusinessException(NOT_READY_TO_SHIP.text(Text.status(order.getStatus())));
    }

    /** 打开运单表单前检查订单，提交时加锁读出并再次检查。 */
    public void checkCanShip(Session session, int id) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            requireShippable(data,session,id);
        }
    }

    public void ship(Session session, int id, String tracking) throws IOException {
        tracking=text(tracking,TRACKING_NUMBER.text(),60);
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            requireShippable(data,session,id);
            if (orders.transition(data,id,"待发货","已发货",tracking) != 1) throw new BusinessException(CANNOT_SHIP.text());
            access.save();
        }
    }

    public void receive(Session session, int id) throws IOException {
        try (TextStore.Access access = store.open()) {
            ShopData data = access.data();
            require(data,session,"BUYER");
            Order o=accessibleOrder(data,session,id);
            if (orders.transition(data,id,"已发货","已完成",o.getTracking()) != 1) throw new BusinessException(CANNOT_RECEIVE.text());
            access.save();
        }
    }

}
