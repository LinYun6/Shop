package mall.dao;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;
import mall.model.Address;
import mall.model.Order;
import mall.model.OrderItem;
import mall.model.Product;
import mall.model.User;
import mall.util.Money;

import static mall.util.Text.*;

/** UTF-8 文本每行一条记录，字段用制表符分隔。 */
final class TextFormat {
    private static final String HEADER = "SHOP-TXT\t1";

    static ShopData read(Path path) throws IOException {
        ShopData data = new ShopData();
        Set<String> usernames = new HashSet<>();
        int lineNumber = 1;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            check(HEADER.equals(header) || ("\uFEFF" + HEADER).equals(header), DATA_HEADER_INVALID.text());
            lineNumber++;
            String sequence = reader.readLine();
            check(sequence != null, DATA_MISSING_IDS.text());
            String[] seq = sequence.split("\t", -1);
            expectFields(seq, 5);
            check("IDS".equals(seq[0]), DATA_MISSING_IDS.text());
            data.lastUserId = Integer.parseInt(seq[1]);
            data.lastProductId = Integer.parseInt(seq[2]);
            data.lastAddressId = Integer.parseInt(seq[3]);
            data.lastOrderId = Integer.parseInt(seq[4]);

            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                lineNumber++;
                if ("END".equals(line)) {
                    check(reader.readLine() == null, DATA_AFTER_END.text());
                    checkSequence(data.accounts, data.lastUserId);
                    checkSequence(data.products, data.lastProductId);
                    checkSequence(data.addresses, data.lastAddressId);
                    checkSequence(data.orders, data.lastOrderId);
                    return data;
                }
                readRecord(data, usernames, line.split("\t", -1));
            }
            throw new IllegalArgumentException(DATA_MISSING_END.text());
        } catch (IllegalArgumentException e) {
            String detail = e instanceof NumberFormatException ? DATA_NUMBER_INVALID.text() : e.getMessage();
            throw new IOException(DATA_FORMAT_ERROR.text(lineNumber, detail, path), e);
        }
    }

    private static void readRecord(ShopData data, Set<String> usernames, String[] f) {
        switch (f[0]) {
            case "USER": {
                expectFields(f, 6);
                int id = userId(f[1]);
                String name = unescape(f[2]);
                String role = f[3];
                check("BUYER".equals(role) || "ADMIN".equals(role), DATA_ROLE_INVALID.text());
                check(usernames.add(name), DATA_USERNAME_DUPLICATE.text());
                long balance = amount(f[4], 0, Money.MAX_MONEY);
                putNew(data.accounts, id, new ShopData.Account(new User(id, name, role, balance), unescape(f[5])));
                break;
            }
            case "PRODUCT": {
                expectFields(f, 9);
                int id = number(f[1]);
                long price = amount(f[4], 1, 1000000000L);
                int stock = (int) amount(f[5], 0, 1000000);
                putNew(data.products, id, new Product(id, unescape(f[2]), unescape(f[3]), price, stock, flag(f[6]), unescape(f[8])));
                if (flag(f[7])) data.deletedProducts.add(id);
                break;
            }
            case "ADDRESS": {
                expectFields(f, 6);
                int id = number(f[1]);
                int userId = userId(f[2]);
                check(data.accounts.containsKey(userId), DATA_ADDRESS_OWNER_MISSING.text());
                putNew(data.addresses, id, new Address(id, userId, unescape(f[3]), unescape(f[4]), unescape(f[5])));
                break;
            }
            case "CART": {
                expectFields(f, 4);
                int userId = userId(f[1]);
                int productId = number(f[2]);
                check(data.accounts.containsKey(userId) && data.products.containsKey(productId), DATA_CART_REFERENCE_MISSING.text());
                int quantity = (int) amount(f[3], 1, 1000000);
                putNew(data.carts.computeIfAbsent(userId, key -> new TreeMap<>()), productId, quantity);
                break;
            }
            case "ORDER": {
                expectFields(f, 10);
                int id = number(f[1]);
                int userId = userId(f[2]);
                ShopData.Account account = data.accounts.get(userId);
                check(account != null, DATA_ORDER_OWNER_MISSING.text());
                long total = amount(f[3], 1, Money.MAX_MONEY);
                String status = f[4];
                check("待支付".equals(status) || "待发货".equals(status) || "已发货".equals(status)
                        || "已完成".equals(status) || "已取消".equals(status), DATA_STATUS_INVALID.text());
                putNew(data.orders, id, new Order(id, userId, account.user.getUsername(), total, status,
                        unescape(f[5]), unescape(f[6]), unescape(f[7]), unescape(f[8]), unescape(f[9])));
                break;
            }
            case "ITEM": {
                expectFields(f, 6);
                int orderId = number(f[1]);
                int productId = number(f[2]);
                check(data.orders.containsKey(orderId) && data.products.containsKey(productId), DATA_ITEM_REFERENCE_MISSING.text());
                long price = amount(f[4], 1, 1000000000L);
                int quantity = (int) amount(f[5], 1, 1000000);
                data.orderItems.computeIfAbsent(orderId, key -> new ArrayList<>())
                        .add(new OrderItem(productId, unescape(f[3]), price, quantity));
                break;
            }
            default:
                throw new IllegalArgumentException(DATA_RECORD_UNKNOWN.text());
        }
    }

    static void write(Path path, ShopData data) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(HEADER);
            writer.newLine();
            writeRow(writer, "IDS", data.lastUserId, data.lastProductId, data.lastAddressId, data.lastOrderId);
            for (ShopData.Account account : data.accounts.values()) {
                User u = account.user;
                writeRow(writer, "USER", u.getId(), u.getUsername(), u.getRole(), u.getBalance(), account.password);
            }
            for (Product p : data.products.values()) {
                writeRow(writer, "PRODUCT", p.getId(), p.getName(), p.getDescription(), p.getPrice(), p.getStock(),
                        p.isActive() ? 1 : 0, data.deletedProducts.contains(p.getId()) ? 1 : 0, p.getImagePath());
            }
            for (Address a : data.addresses.values()) {
                writeRow(writer, "ADDRESS", a.getId(), a.getUserId(), a.getReceiver(), a.getPhone(), a.getDetail());
            }
            for (Map.Entry<Integer, NavigableMap<Integer, Integer>> cart : data.carts.entrySet()) {
                for (Map.Entry<Integer, Integer> item : cart.getValue().entrySet()) {
                    writeRow(writer, "CART", cart.getKey(), item.getKey(), item.getValue());
                }
            }
            for (Order o : data.orders.values()) {
                writeRow(writer, "ORDER", o.getId(), o.getUserId(), o.getTotal(), o.getStatus(), o.getReceiver(),
                        o.getPhone(), o.getAddress(), o.getCreatedAt(), o.getTracking());
            }
            for (Map.Entry<Integer, List<OrderItem>> order : data.orderItems.entrySet()) {
                for (OrderItem item : order.getValue()) {
                    writeRow(writer, "ITEM", order.getKey(), item.getProductId(), item.getName(), item.getPrice(), item.getQuantity());
                }
            }
            writeRow(writer, "END");
        }
    }

    private static void writeRow(BufferedWriter writer, String kind, Object... fields) throws IOException {
        writer.write(kind);
        for (Object field : fields) {
            writer.write('\t');
            writer.write(field.toString().replace("\\", "\\\\").replace("\t", "\\t")
                    .replace("\n", "\\n").replace("\r", "\\r"));
        }
        writer.newLine();
    }

    private static String unescape(String field) {
        StringBuilder text = new StringBuilder(field.length());
        for (int i = 0; i < field.length(); i++) {
            char ch = field.charAt(i);
            if (ch == '\\') {
                check(++i < field.length(), DATA_ESCAPE_INCOMPLETE.text());
                switch (field.charAt(i)) {
                    case '\\': ch = '\\'; break;
                    case 't': ch = '\t'; break;
                    case 'n': ch = '\n'; break;
                    case 'r': ch = '\r'; break;
                    default: throw new IllegalArgumentException(DATA_ESCAPE_UNKNOWN.text());
                }
            }
            text.append(ch);
        }
        return text.toString();
    }

    private static void expectFields(String[] fields, int count) {
        check(fields.length == count, DATA_FIELD_COUNT.text());
    }

    private static int number(String field) {
        return (int) amount(field, 1, Integer.MAX_VALUE);
    }

    private static int userId(String field) {
        int id = Integer.parseInt(field);
        check(id >= 0, DATA_NEGATIVE_USER_ID.text());
        return id;
    }

    private static long amount(String field, long min, long max) {
        long value = Long.parseLong(field);
        check(value >= min && value <= max, DATA_RANGE.text());
        return value;
    }

    private static boolean flag(String field) {
        check("0".equals(field) || "1".equals(field), DATA_INVALID_FLAG.text());
        return "1".equals(field);
    }

    private static <T> void putNew(Map<Integer, T> records, int id, T value) {
        check(records.putIfAbsent(id, value) == null, DATA_DUPLICATE_ID.text());
    }

    private static void checkSequence(NavigableMap<Integer, ?> records, int lastId) {
        check(lastId >= (records.isEmpty() ? 0 : records.lastKey()), DATA_SEQUENCE_INVALID.text());
    }

    private static void check(boolean valid, String reason) {
        if (!valid) throw new IllegalArgumentException(reason);
    }

    private TextFormat() { }
}
