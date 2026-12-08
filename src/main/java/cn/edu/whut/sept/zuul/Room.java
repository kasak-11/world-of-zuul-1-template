package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * 游戏中的一个房间。
 *
 * <p>房间保存描述、出口和地面上的物品。出口使用 {@link LinkedHashMap} 保存，
 * 以保证帮助信息和测试输出的顺序稳定。房间还可以标记为传送房间，
 * 玩家进入后会被随机传送到地图中的另一个房间。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 胡奕
 * @version 2.0
 */
public final class Room {
    private final String description;
    private final Map<String, Room> exits;
    private final List<Item> items;
    private final boolean transport;

    /**
     * 创建一个普通房间。
     *
     * @param description 房间描述
     */
    public Room(String description) {
        this(description, false);
    }

    /**
     * 创建一个房间。
     *
     * @param description 房间描述，不能为空
     * @param transport 是否为传送房间
     */
    public Room(String description, boolean transport) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("房间描述不能为空");
        }
        this.description = description.trim();
        this.transport = transport;
        this.exits = new LinkedHashMap<>();
        this.items = new ArrayList<>();
    }

    /**
     * 设置一个出口。方向会被规范化为小写。
     *
     * @param direction 方向名称
     * @param neighbor 相邻房间
     */
    public void setExit(String direction, Room neighbor) {
        if (direction == null || direction.isBlank()) {
            throw new IllegalArgumentException("出口方向不能为空");
        }
        exits.put(direction.trim().toLowerCase(Locale.ROOT), Objects.requireNonNull(neighbor, "相邻房间不能为空"));
    }

    /**
     * 返回房间的简短描述。
     *
     * @return 房间描述
     */
    public String getShortDescription() {
        return description;
    }

    /**
     * 返回包含出口和物品信息的完整描述。
     *
     * @return 多行房间描述
     */
    public String getLongDescription() {
        return "You are " + description + ".\n" + getExitString() + "\n" + getItemString();
    }

    /**
     * 返回出口描述。
     *
     * @return 以 {@code Exits:} 开头的字符串
     */
    public String getExitString() {
        if (exits.isEmpty()) {
            return "Exits: none";
        }
        return "Exits: " + String.join(" ", exits.keySet());
    }

    /**
     * 返回房间内物品描述。
     *
     * @return 以 {@code Items:} 开头的字符串
     */
    public String getItemString() {
        if (items.isEmpty()) {
            return "Items: none";
        }
        List<String> names = new ArrayList<>();
        for (Item item : items) {
            names.add(item.getName() + " (" + item.getWeight() + " kg)");
        }
        return "Items: " + String.join(", ", names);
    }

    /**
     * 根据方向查找出口。
     *
     * @param direction 方向，大小写不敏感
     * @return 相邻房间；没有出口时返回 {@code null}
     */
    public Room getExit(String direction) {
        if (direction == null) {
            return null;
        }
        return exits.get(direction.trim().toLowerCase(Locale.ROOT));
    }

    /**
     * 判断房间是否有指定方向的出口。
     *
     * @param direction 方向
     * @return 存在出口时返回 {@code true}
     */
    public boolean hasExit(String direction) {
        return getExit(direction) != null;
    }

    /**
     * 向房间添加物品。
     *
     * @param item 物品
     */
    public void addItem(Item item) {
        items.add(Objects.requireNonNull(item, "物品不能为空"));
    }

    /**
     * 按名称移除物品。
     *
     * @param name 物品名称，大小写不敏感
     * @return 被移除的物品；不存在时返回 {@code null}
     */
    public Item removeItem(String name) {
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            if (item.matches(name)) {
                items.remove(i);
                return item;
            }
        }
        return null;
    }

    /**
     * 按名称查找物品，但不会移除。
     *
     * @param name 物品名称
     * @return 找到的物品；不存在时返回 {@code null}
     */
    public Item findItem(String name) {
        for (Item item : items) {
            if (item.matches(name)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 返回房间内物品的只读视图。
     *
     * @return 不可修改的物品列表
     */
    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * 计算房间内所有物品的总重量。
     *
     * @return 总重量（千克）
     */
    public double getTotalWeight() {
        double total = 0;
        for (Item item : items) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 判断是否为传送房间。
     *
     * @return 是传送房间时返回 {@code true}
     */
    public boolean isTransport() {
        return transport;
    }
}
