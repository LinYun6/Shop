package mall.model;

/** 简单数据对象：构造方法赋值，使用 getter 读取。金额单位：分。 */
public class Order {
    private final int id;
    private final int userId;
    private final String username;
    private final long total;
    private final String status;
    private final String receiver;
    private final String phone;
    private final String address;
    private final String createdAt;
    private final String tracking;
    private final String productSummary;

    public Order(int id, int userId, String username, long total, String status, String receiver, String phone, String address, String createdAt, String tracking) {
        this(id,userId,username,total,status,receiver,phone,address,createdAt,tracking,"");
    }

    public Order(int id, int userId, String username, long total, String status, String receiver, String phone, String address, String createdAt, String tracking, String productSummary) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.total = total;
        this.status = status;
        this.receiver = receiver;
        this.phone = phone;
        this.address = address;
        this.createdAt = createdAt;
        this.tracking = tracking;
        this.productSummary = productSummary;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public long getTotal() {
        return total;
    }

    public String getStatus() {
        return status;
    }

    public String getReceiver() {
        return receiver;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getTracking() {
        return tracking;
    }

    public String getProductSummary() { return productSummary; }
}
