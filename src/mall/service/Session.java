package mall.service;

/** 登录结果；界面不能自行构造管理员身份。每次操作还会核对存储中的用户角色。 */
public final class Session {
    private final int userId;
    Session(int userId) { this.userId = userId; }
    public int getUserId() { return userId; }
}
