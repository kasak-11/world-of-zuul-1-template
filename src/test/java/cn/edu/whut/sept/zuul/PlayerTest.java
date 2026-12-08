package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * {@link Player} 的单元测试，重点覆盖负重边界。
 */
class PlayerTest {
    private Room start;
    private Player player;

    @BeforeEach
    void setUp() {
        start = new Room("start");
        player = new Player("Explorer", start, 4.0);
    }

    @Test
    @DisplayName("新玩家没有物品且负重为 0")
    void startsEmpty() {
        assertEquals("Explorer", player.getName());
        assertSame(start, player.getCurrentRoom());
        assertEquals(0.0, player.getCurrentWeight(), 0.0001);
        assertTrue(player.getInventory().isEmpty());
        assertEquals(4.0, player.getMaxWeight(), 0.0001);
    }

    @Test
    @DisplayName("负重未超过上限时可以拾取")
    void takesItemWithinCapacity() {
        assertTrue(player.take(new Item("book", "a book", 2.5)));
        assertTrue(player.take(new Item("cookie", "a cookie", 0.5)));
        assertEquals(3.0, player.getCurrentWeight(), 0.0001);
        assertTrue(player.hasItem("COOKIE"));
    }

    @Test
    @DisplayName("超重时拒绝拾取且背包不变")
    void rejectsOverweightItem() {
        assertTrue(player.take(new Item("book", "a book", 2.5)));
        assertTrue(player.take(new Item("cookie", "a cookie", 0.5)));
        Item printer = new Item("printer", "a printer", 8.0);
        assertFalse(player.canCarry(printer));
        assertFalse(player.take(printer));
        assertEquals(2, player.getInventory().size());
        assertEquals(3.0, player.getCurrentWeight(), 0.0001);
    }

    @Test
    @DisplayName("恰好达到负重上限时允许拾取")
    void acceptsExactCapacity() {
        assertTrue(player.take(new Item("heavy", "exactly four kilos", 4.0)));
        assertEquals(4.0, player.getCurrentWeight(), 0.0001);
    }

    @Test
    @DisplayName("可以按名称丢弃物品")
    void dropsItemByName() {
        Item coin = new Item("coin", "a coin", 0.2);
        player.take(coin);
        assertSame(coin, player.drop("COIN"));
        assertTrue(player.getInventory().isEmpty());
        assertNull(player.drop("coin"));
    }

    @Test
    @DisplayName("dropAll 返回全部物品并清空背包")
    void dropsAllItems() {
        player.take(new Item("coin", "a coin", 0.2));
        player.take(new Item("ticket", "a ticket", 0.1));
        assertEquals(2, player.dropAll().size());
        assertTrue(player.getInventory().isEmpty());
        assertEquals(0.0, player.getCurrentWeight(), 0.0001);
    }

    @Test
    @DisplayName("吃掉饼干后负重上限增加")
    void increasesCapacity() {
        player.increaseCapacity(10.0);
        assertEquals(14.0, player.getMaxWeight(), 0.0001);
        assertTrue(player.take(new Item("printer", "a printer", 8.0)));
    }

    @Test
    @DisplayName("非法构造参数和负重增量被拒绝")
    void rejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> new Player("", start, 4.0));
        assertThrows(IllegalArgumentException.class, () -> new Player("x", start, 0));
        assertThrows(NullPointerException.class, () -> new Player("x", null, 4.0));
        assertThrows(IllegalArgumentException.class, () -> player.increaseCapacity(0));
        assertThrows(IllegalArgumentException.class, () -> player.increaseCapacity(Double.NaN));
    }
}
