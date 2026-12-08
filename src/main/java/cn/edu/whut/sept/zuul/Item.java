package cn.edu.whut.sept.zuul;

import java.util.Locale;
import java.util.Objects;

/**
 * 游戏中的可携带物品。
 *
 * <p>物品具有名称、描述和重量三个不可变属性。名称在比较时忽略大小写，
 * 重量使用 {@code double} 表示，单位由游戏统一约定为千克。</p>
 *
 * @author 胡奕
 * @version 2.0
 */
public final class Item {
    private final String name;
    private final String description;
    private final double weight;

    /**
     * 创建一个物品。
     *
     * @param name 物品名称，不能为空
     * @param description 物品描述，不能为空
     * @param weight 物品重量，必须大于等于 0
     * @throws IllegalArgumentException 参数不合法时抛出
     */
    public Item(String name, String description, double weight) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("物品名称不能为空");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("物品描述不能为空");
        }
        if (!Double.isFinite(weight) || weight < 0) {
            throw new IllegalArgumentException("物品重量必须是非负有限数");
        }
        this.name = name.trim();
        this.description = description.trim();
        this.weight = weight;
    }

    /**
     * 返回物品名称。
     *
     * @return 物品名称
     */
    public String getName() {
        return name;
    }

    /**
     * 返回物品描述。
     *
     * @return 物品描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 返回物品重量。
     *
     * @return 重量（千克）
     */
    public double getWeight() {
        return weight;
    }

    /**
     * 判断给定名称是否与物品名称匹配，忽略大小写和首尾空白。
     *
     * @param candidate 待比较的名称
     * @return 匹配时返回 {@code true}
     */
    public boolean matches(String candidate) {
        return candidate != null
                && name.toLowerCase(Locale.ROOT).equals(candidate.trim().toLowerCase(Locale.ROOT));
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Item)) {
            return false;
        }
        Item item = (Item) other;
        return Double.compare(item.weight, weight) == 0
                && name.equalsIgnoreCase(item.name)
                && description.equals(item.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase(Locale.ROOT), description, weight);
    }

    @Override
    public String toString() {
        return name + "（" + description + "，" + weight + " kg）";
    }
}
