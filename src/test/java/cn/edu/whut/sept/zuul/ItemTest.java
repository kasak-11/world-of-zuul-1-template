package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * {@link Item} 的单元测试。
 */
class ItemTest {

    @Test
    @DisplayName("物品保存名称、描述和重量")
    void storesProperties() {
        Item item = new Item("book", "a thick book", 2.5);
        assertEquals("book", item.getName());
        assertEquals("a thick book", item.getDescription());
        assertEquals(2.5, item.getWeight());
    }

    @Test
    @DisplayName("名称匹配忽略大小写和首尾空白")
    void matchesNameCaseInsensitively() {
        Item item = new Item("Cookie", "magic", 0.5);
        assertTrue(item.matches("cookie"));
        assertTrue(item.matches("  COOKIE "));
        assertFalse(item.matches("book"));
        assertFalse(item.matches(null));
    }

    @Test
    @DisplayName("非法参数被拒绝")
    void rejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> new Item("", "x", 1));
        assertThrows(IllegalArgumentException.class, () -> new Item("x", "", 1));
        assertThrows(IllegalArgumentException.class, () -> new Item("x", "y", -1));
        assertThrows(IllegalArgumentException.class, () -> new Item("x", "y", Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new Item("x", "y", Double.POSITIVE_INFINITY));
    }

    @Test
    @DisplayName("值相等的物品具有相同哈希值")
    void implementsValueEquality() {
        Item first = new Item("book", "a thick book", 2.5);
        Item second = new Item("BOOK", "a thick book", 2.5);
        Item third = new Item("book", "a thin book", 2.5);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, third);
    }

    @Test
    @DisplayName("toString 包含重量信息")
    void hasReadableToString() {
        assertTrue(new Item("coin", "a coin", 0.2).toString().contains("0.2 kg"));
    }
}
