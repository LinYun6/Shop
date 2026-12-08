package mall.model;

/** 简单数据对象：构造方法赋值，使用 getter 读取。金额单位：分。 */
public class Product {
    private final int id;
    private final String name;
    private final String description;
    private final long price;
    private final int stock;
    private final boolean active;
    private final String imagePath;

    public Product(int id, String name, String description, long price, int stock, boolean active, String imagePath) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.active = active;
        this.imagePath = imagePath;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public long getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public boolean isActive() {
        return active;
    }

    public String getImagePath() { return imagePath; }
}
