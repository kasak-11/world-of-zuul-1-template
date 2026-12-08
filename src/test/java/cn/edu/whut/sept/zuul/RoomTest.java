package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * {@link Room} 的单元测试。
 */
class RoomTest {

    @Test
    @DisplayName("出口方向大小写不敏感")
    void exitsAreCaseInsensitive() {
        Room outside = new Room("outside");
        Room lab = new Room("lab");
        outside.setExit("South", lab);
        assertSame(lab, outside.getExit("south"));
        assertSame(lab, outside.getExit(" SOUTH "));
        assertTrue(outside.hasExit("south"));
        assertFalse(outside.hasExit("north"));
        assertNull(outside.getExit(null));
    }

    @Test
    @DisplayName("物品可以添加、查找和移除")
    void managesItems() {
        Room room = new Room("lab");
        Item book = new Item("book", "a book", 2.5);
        Item cookie = new Item("cookie", "a cookie", 0.5);
        room.addItem(book);
        room.addItem(cookie);

        assertEquals(2, room.getItems().size());
        assertEquals(3.0, room.getTotalWeight(), 0.0001);
        assertSame(book, room.findItem("BOOK"));
        assertSame(book, room.removeItem("book"));
        assertNull(room.findItem("book"));
        assertNull(room.removeItem("book"));
        assertEquals(1, room.getItems().size());
    }

    @Test
    @DisplayName("完整描述包含出口和物品")
    void longDescriptionContainsExitsAndItems() {
        Room room = new Room("in a lab");
        room.setExit("north", new Room("outside"));
        room.addItem(new Item("book", "a book", 2.5));
        String description = room.getLongDescription();
        assertTrue(description.contains("You are in a lab."));
        assertTrue(description.contains("Exits: north"));
        assertTrue(description.contains("book (2.5 kg)"));
    }

    @Test
    @DisplayName("空房间显示 none")
    void emptyRoomShowsNone() {
        Room room = new Room("empty");
        assertTrue(room.getExitString().contains("none"));
        assertTrue(room.getItemString().contains("none"));
    }

    @Test
    @DisplayName("传送房间标记正确")
    void marksTransportRoom() {
        assertTrue(new Room("transporter", true).isTransport());
        assertFalse(new Room("normal").isTransport());
    }

    @Test
    @DisplayName("非法房间参数被拒绝")
    void rejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> new Room(""));
        assertThrows(IllegalArgumentException.class, () -> new Room("x").setExit("", new Room("y")));
        assertThrows(NullPointerException.class, () -> new Room("x").setExit("north", null));
        assertThrows(NullPointerException.class, () -> new Room("x").addItem(null));
    }
}
