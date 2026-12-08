package mall.dao;

import java.util.ArrayList;
import java.util.List;
import mall.model.Address;
import mall.model.User;

public class AccountDao {
    public User find(ShopData data, int id) {
        ShopData.Account account = data.accounts.get(id);
        return account == null ? null : account.user;
    }

    private ShopData.Account byName(ShopData data, String name) {
        for (ShopData.Account account : data.accounts.values()) {
            if (account.user.getUsername().equals(name)) return account;
        }
        return null;
    }

    public User login(ShopData data, String name, String password) {
        ShopData.Account account = byName(data, name);
        return account != null && account.password.equals(password) ? account.user : null;
    }

    public boolean nameExists(ShopData data, String name) {
        return byName(data, name) != null;
    }

    public void register(ShopData data, String name, String password) {
        int id = data.lastUserId = Math.incrementExact(data.lastUserId);
        data.accounts.put(id, new ShopData.Account(new User(id, name, "BUYER", 0), password));
    }

    public List<User> buyers(ShopData data) {
        List<User> list = new ArrayList<>();
        for (ShopData.Account account : data.accounts.values()) {
            if ("BUYER".equals(account.user.getRole())) list.add(account.user);
        }
        return list;
    }

    private ShopData.Account buyer(ShopData data, int id) {
        ShopData.Account account = data.accounts.get(id);
        return account != null && "BUYER".equals(account.user.getRole()) ? account : null;
    }

    public int setBalance(ShopData data, int id, long balance) {
        ShopData.Account account = buyer(data, id);
        if (account == null) return 0;
        account.setBalance(balance);
        return 1;
    }

    public int deduct(ShopData data, int id, long amount) {
        ShopData.Account account = buyer(data, id);
        if (account == null || account.user.getBalance() < amount) return 0;
        account.setBalance(account.user.getBalance() - amount);
        return 1;
    }

    public int recharge(ShopData data, int id, long amount, long maximum) {
        ShopData.Account account = buyer(data, id);
        if (account == null || account.user.getBalance() > maximum - amount) return 0;
        account.setBalance(account.user.getBalance() + amount);
        return 1;
    }

    public int changePassword(ShopData data, int id, String oldPassword, String newPassword) {
        ShopData.Account account = data.accounts.get(id);
        if (account == null || !account.password.equals(oldPassword)) return 0;
        account.password = newPassword;
        return 1;
    }

    public List<Address> addresses(ShopData data, int userId) {
        List<Address> list = new ArrayList<>();
        for (Address address : data.addresses.values()) {
            if (address.getUserId() == userId) list.add(address);
        }
        return list;
    }

    public Address address(ShopData data, int id, int userId) {
        Address address = data.addresses.get(id);
        return address != null && address.getUserId() == userId ? address : null;
    }

    public void saveAddress(ShopData data, int id, int userId, String receiver, String phone, String detail) {
        if (id == 0) id = data.lastAddressId = Math.incrementExact(data.lastAddressId);
        data.addresses.put(id, new Address(id, userId, receiver, phone, detail));
    }

    public void deleteAddress(ShopData data, int id) {
        data.addresses.remove(id);
    }
}
