package mall.dao;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import mall.model.CartItem;
import mall.model.Product;

public class CartDao {
    public List<CartItem> list(ShopData data, int userId) {
        List<CartItem> list = new ArrayList<>();
        Map<Integer, Integer> cart = data.carts.get(userId);
        if (cart != null) {
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                int productId = entry.getKey();
                Product product = data.products.get(productId);
                if (!data.deletedProducts.contains(productId)) list.add(new CartItem(product, entry.getValue()));
            }
        }
        return list;
    }

    public int quantity(ShopData data, int userId, int productId) {
        Map<Integer, Integer> cart = data.carts.get(userId);
        return cart == null ? 0 : cart.getOrDefault(productId, 0);
    }

    public void put(ShopData data, int userId, int productId, int quantity) {
        data.carts.computeIfAbsent(userId, key -> new TreeMap<>()).put(productId, quantity);
    }

    public void remove(ShopData data, int userId, int productId) {
        Map<Integer, Integer> cart = data.carts.get(userId);
        if (cart != null) cart.remove(productId);
    }

    public void clear(ShopData data, int userId) {
        data.carts.remove(userId);
    }
}
