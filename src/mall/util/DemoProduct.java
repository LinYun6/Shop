package mall.util;

import mall.model.Product;
import mall.util.Text.Language;

import static mall.util.Text.*;

/** 只翻译内置商品的原始文案。用户修改的名称和介绍仍以原文显示。 */
public enum DemoProduct {
    NOTEBOOK(1, DEMO_NOTEBOOK, DEMO_NOTEBOOK_DESCRIPTION),
    MOUSE(2, DEMO_MOUSE, DEMO_MOUSE_DESCRIPTION),
    PENS(3, DEMO_PENS, DEMO_PENS_DESCRIPTION);

    private final int id;
    private final Text name;
    private final Text description;

    DemoProduct(int id, Text name, Text description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public static String name(int id, String stored) {
        return displayName(id, stored, false, Text.language());
    }

    public static String description(Product product) {
        return displayName(product.getId(), product.getDescription(), true, Text.language());
    }

    public static boolean matchesName(int id, String stored, String keyword) {
        return stored.contains(keyword) || displayName(id, stored, false, Language.KOREA).contains(keyword);
    }

    public static boolean matches(Product product, String keyword) {
        String description = product.getDescription();
        return matchesName(product.getId(), product.getName(), keyword) || description.contains(keyword)
                || displayName(product.getId(), description, true, Language.KOREA).contains(keyword);
    }

    private static String displayName(int id, String stored, boolean description, Language language) {
        for (DemoProduct demo : values()) {
            if (id == demo.id) {
                Text label = description ? demo.description : demo.name;
                if (stored.equals(label.in(Language.CHINESE))) return label.in(language);
                break;
            }
        }
        return stored;
    }
}

