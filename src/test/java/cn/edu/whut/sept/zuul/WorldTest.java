package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * {@link World} 的单元测试，验证地图连通性和物品放置。
 */
class WorldTest {

    @Test
    @DisplayName("地图包含六个房间且从起点可达工作区")
    void buildsConnectedMap() {
        World world = new World();
        assertEquals(6, world.getRooms().size());
        Room outside = world.getStartRoom();
        Room lab = outside.getExit("south");
        assertNotNull(lab);
        assertEquals("in a computing lab", lab.getShortDescription());
        assertNotNull(lab.getExit("north"));
        assertNotNull(lab.getExit("east"));
        assertNotNull(lab.getExit("up"));
        assertSame(outside, lab.getExit("north"));
        assertTrue(lab.getExit("up").isTransport());
    }

    @Test
    @DisplayName("实验室放有书本和魔法饼干")
    void placesLabItems() {
        World world = new World();
        Room lab = world.getRoom("lab");
        assertNotNull(lab.findItem("book"));
        assertNotNull(lab.findItem("cookie"));
        assertEquals(3.0, lab.getTotalWeight(), 0.0001);
    }

    @Test
    @DisplayName("办公室放有测试超重用的打印机")
    void placesHeavyPrinter() {
        World world = new World();
        Item printer = world.getRoom("office").findItem("printer");
        assertNotNull(printer);
        assertEquals(8.0, printer.getWeight(), 0.0001);
    }

    @Test
    @DisplayName("房间映射为只读视图")
    void roomsAreUnmodifiable() {
        World world = new World();
        try {
            world.getRooms().clear();
            throw new AssertionError("房间映射不应被外部修改");
        } catch (UnsupportedOperationException expected) {
            // 预期行为
        }
    }
}
