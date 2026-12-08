package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 游戏玩家。
 *
 * <p>玩家拥有姓名、当前位置、背包和最大负重。背包中的物品总重量不能超过最大负重；
 * 吃掉魔法饼干可以永久增加负重上限。该类不负责输入输出，便于独立进行单元测试。</p>
 *
 * @author 胡奕
 * @version 2.0
 */
public final class Player {
    private final String name;
    private final List<Item> inventory;
    private Room currentRoom;
    private double maxWeight;

    /**
     * 创建玩家。
     *
     * @param name 玩家姓名
     * @param startRoom 初始房间
     * @param maxWeight 最大负重，必须大于 0
     */
    public Player(String name, Room startRoom, double maxWeight) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("玩家姓名不能为空");
        }
        if (!Double.isFinite(maxWeight) || maxWeight <= 0) {
            throw new IllegalArgumentException("最大负重必须是正数");
        }
        this.name = name.trim();
        this.currentRoom = Objects.requireNonNull(startRoom, "初始房间不能为空");
        this.maxWeight = maxWeight;
        this.inventory = new ArrayList<>();
    }

    /**
     * 返回玩家姓名。
     *
     * @return 姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 返回玩家当前所在房间。
     *
     * @return 当前房间
     */
    public Room getCurrentRoom() {
        return currentRoom;
    }

    /**
     * 将玩家移动到指定房间。
     *
     * @param room 目标房间
     */
    public void moveTo(Room room) {
        currentRoom = Objects.requireNonNull(room, "目标房间不能为空");
    }

    /**
     * 返回最大负重。
     *
     * @return 最大负重（千克）
     */
    public double getMaxWeight() {
        return maxWeight;
    }

    /**
     * 返回背包中物品的只读视图。
     *
     * @return 不可修改的物品列表
     */
    public List<Item> getInventory() {
        return Collections.unmodifiableList(inventory);
    }

    /**
     * 计算背包中物品的总重量。
     *
     * @return 当前负重（千克）
     */
    public double getCurrentWeight() {
        double total = 0;
        for (Item item : inventory) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 判断玩家能否再携带指定物品。
     *
     * @param item 物品
     * @return 不超过负重上限时返回 {@code true}
     */
    public boolean canCarry(Item item) {
        Objects.requireNonNull(item, "物品不能为空");
        return getCurrentWeight() + item.getWeight() <= maxWeight + 1e-9;
    }

    /**
     * 尝试拾取物品。超重时不会修改背包。
     *
     * @param item 物品
     * @return 拾取成功返回 {@code true}；超重返回 {@code false}
     */
    public boolean take(Item item) {
        if (!canCarry(item)) {
            return false;
        }
        inventory.add(item);
        return true;
    }

    /**
     * 按名称丢弃一件物品。
     *
     * @param name 物品名称，大小写不敏感
     * @return 被丢弃的物品；背包中没有该物品时返回 {@code null}
     */
    public Item drop(String name) {
        for (int i = 0; i < inventory.size(); i++) {
            Item item = inventory.get(i);
            if (item.matches(name)) {
                inventory.remove(i);
                return item;
            }
        }
        return null;
    }

    /**
     * 丢弃背包中的全部物品。
     *
     * @return 被丢弃的物品列表
     */
    public List<Item> dropAll() {
        List<Item> dropped = new ArrayList<>(inventory);
        inventory.clear();
        return dropped;
    }

    /**
     * 判断背包中是否有指定名称的物品。
     *
     * @param name 物品名称
     * @return 存在时返回 {@code true}
     */
    public boolean hasItem(String name) {
        for (Item item : inventory) {
            if (item.matches(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 增加负重上限。
     *
     * @param amount 增加量，必须大于 0
     */
    public void increaseCapacity(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("负重增加量必须是正数");
        }
        maxWeight += amount;
    }
}
