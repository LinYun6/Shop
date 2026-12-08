package mall.dao;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import mall.model.Order;
import mall.model.OrderItem;
import mall.model.Product;
import mall.util.DemoProduct;

public class CatalogDao {
    public Product find(ShopData data, int id) {
        return data.deletedProducts.contains(id) ? null : data.products.get(id);
    }

    public List<Product> search(ShopData data, String keyword, boolean all) {
        List<Product> list = new ArrayList<>();
        for (Product product : data.products.values()) {
            if (!data.deletedProducts.contains(product.getId()) && (all || product.isActive())
                    && DemoProduct.matches(product, keyword)) {
                list.add(product);
            }
        }
        return list;
    }

    public void setActive(ShopData data, int id, boolean active) {
        Product product = data.products.get(id);
        updateStockAndStatus(data, product, product.getStock(), active);
    }

    /** 保留被删除商品的记录，以便未支付订单在取消时退回库存。 */
    public void delete(ShopData data, int id) {
        setActive(data, id, false);
        data.deletedProducts.add(id);
        for (Map<Integer, Integer> cart : data.carts.values()) cart.remove(id);
    }

    public void saveProduct(ShopData data, int id, String name, String description, long price,
            int stock, boolean active, String imagePath) {
        if (id == 0) id = data.lastProductId = Math.incrementExact(data.lastProductId);
        data.products.put(id, new Product(id, name, description, price, stock, active, imagePath));
    }

    private void updateStockAndStatus(ShopData data, Product p, int stock, boolean active) {
        data.products.put(p.getId(), new Product(p.getId(), p.getName(), p.getDescription(),
                p.getPrice(), stock, active, p.getImagePath()));
    }

    public void setStock(ShopData data, int id, int stock) {
        Product product = data.products.get(id);
        updateStockAndStatus(data, product, stock, product.isActive());
    }

    public int deductStock(ShopData data, int id, int quantity) {
        Product product = find(data, id);
        if (product == null || !product.isActive() || product.getStock() < quantity) return 0;
        setStock(data, id, product.getStock() - quantity);
        return 1;
    }

    public void restoreStock(ShopData data, int id, int quantity) {
        setStock(data, id, data.products.get(id).getStock() + quantity);
    }

    /** 管理员编辑库存时为未支付订单保留退库空间。 */
    public long reserved(ShopData data, int productId) {
        long total = 0;
        for (Map.Entry<Integer, List<OrderItem>> entry : data.orderItems.entrySet()) {
            Order order = data.orders.get(entry.getKey());
            if (!"待支付".equals(order.getStatus())) continue;
            for (OrderItem item : entry.getValue()) {
                if (item.getProductId() == productId) total += item.getQuantity();
            }
        }
        return total;
    }
}
