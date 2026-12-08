package mall.model;

/** 简单数据对象：构造方法赋值，使用 getter 读取。金额单位：分。 */
public class User {
    private final int id;
    private final String username;
    private final String role;
    private final long balance;

    public User(int id, String username, String role, long balance) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.balance = balance;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public long getBalance() {
        return balance;
    }
}
