package mall.model;

/** 简单数据对象：构造方法赋值，使用 getter 读取。金额单位：分。 */
public class Address {
    private final int id;
    private final int userId;
    private final String receiver;
    private final String phone;
    private final String detail;

    public Address(int id, int userId, String receiver, String phone, String detail) {
        this.id = id;
        this.userId = userId;
        this.receiver = receiver;
        this.phone = phone;
        this.detail = detail;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getReceiver() {
        return receiver;
    }

    public String getPhone() {
        return phone;
    }

    public String getDetail() {
        return detail;
    }

    @Override
    public String toString() { return receiver + " / " + phone + " / " + detail; }
}
