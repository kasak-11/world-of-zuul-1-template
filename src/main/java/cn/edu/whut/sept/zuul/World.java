package cn.edu.whut.sept.zuul;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 游戏世界的地图构建器。
 *
 * <p>将房间、出口和物品的创建从 {@link Game} 中分离出来，使游戏主循环只关注流程控制。
 * 地图包含教学楼外的广场、剧场、酒吧、实验室、办公室和一个传送房间。</p>
 *
 * @author 胡奕
 * @version 2.0
 */
public final class World {
    private final Map<String, Room> rooms;
    private final Room startRoom;

    /**
     * 创建一个完整的游戏世界。
     */
    public World() {
        rooms = new LinkedHashMap<>();

        Room outside = addRoom("outside", "outside the main entrance of the university");
        Room theater = addRoom("theater", "in a lecture theater");
        Room pub = addRoom("pub", "in the campus pub");
        Room lab = addRoom("lab", "in a computing lab");
        Room office = addRoom("office", "in the computing admin office");
        Room transporter = addRoom("transporter", "in a humming transporter room", true);

        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);
        lab.setExit("up", transporter);

        office.setExit("west", lab);

        outside.addItem(new Item("coin", "a tarnished coin", 0.2));
        theater.addItem(new Item("ticket", "a used theater ticket", 0.1));
        pub.addItem(new Item("mug", "a heavy beer mug", 1.0));
        lab.addItem(new Item("book", "a thick programming book", 2.5));
        lab.addItem(new Item("cookie", "a magic cookie that increases your strength", 0.5));
        office.addItem(new Item("printer", "an old office printer", 8.0));
        transporter.addItem(new Item("leaflet", "a leaflet about teleportation", 0.1));

        startRoom = outside;
    }

    private Room addRoom(String key, String description) {
        return addRoom(key, description, false);
    }

    private Room addRoom(String key, String description, boolean transport) {
        Room room = new Room(description, transport);
        rooms.put(key, room);
        return room;
    }

    /**
     * 返回游戏起始房间。
     *
     * @return 起始房间
     */
    public Room getStartRoom() {
        return startRoom;
    }

    /**
     * 按内部键查找房间，主要用于测试和传送逻辑。
     *
     * @param key 房间键
     * @return 房间；不存在时返回 {@code null}
     */
    public Room getRoom(String key) {
        return rooms.get(key);
    }

    /**
     * 返回全部房间的只读映射。
     *
     * @return 房间映射
     */
    public Map<String, Room> getRooms() {
        return Collections.unmodifiableMap(rooms);
    }
}
