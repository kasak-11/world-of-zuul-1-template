package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * {@link Game} 的交互行为测试。
 *
 * <p>测试通过 {@link GameHarness} 注入脚本化输入，并捕获所有输出，
 * 覆盖正常流程、错误输入、负重边界、返回栈和传送房间。</p>
 */
class GameTest {

    private static void assertContains(String expected, String actual) {
        assertTrue(actual.contains(expected), "输出应包含：" + expected + "\n实际输出：\n" + actual);
    }

    @Test
    @DisplayName("启动游戏输出欢迎语和全部命令")
    void printsWelcomeAndCommands() {
        try (GameHarness harness = GameHarness.create("help\nquit\n", 1L)) {
            harness.game.play();
            String output = harness.output();
            assertContains("Welcome to the World of Zuul!", output);
            assertContains("Your command words are:", output);
            assertContains("look", output);
            assertContains("take", output);
            assertContains("eat", output);
            assertContains("Thank you for playing.", output);
        }
    }

    @Test
    @DisplayName("未知命令给出提示但游戏继续")
    void handlesUnknownCommand() {
        try (GameHarness harness = GameHarness.create()) {
            assertFalse(harness.execute(null, null));
            assertContains("I don't know what you mean", harness.output());
        }
    }

    @Test
    @DisplayName("help 输出帮助和命令列表")
    void helpPrintsCommands() {
        try (GameHarness harness = GameHarness.create()) {
            harness.execute(CommandWord.HELP, null);
            String output = harness.output();
            assertContains("You are lost. You are alone.", output);
            assertContains("go  quit  help  look  back  take  drop  items  eat", output);
        }
    }

    @Test
    @DisplayName("go 不带方向或方向不存在时给出提示")
    void reportsInvalidGo() {
        try (GameHarness harness = GameHarness.create()) {
            harness.execute(CommandWord.GO, null);
            harness.execute(CommandWord.GO, "north");
            String output = harness.output();
            assertContains("Go where?", output);
            assertContains("There is no door!", output);
        }
    }

    @Test
    @DisplayName("go 成功进入相邻房间并记录返回历史")
    void movesToNeighborAndRecordsHistory() {
        try (GameHarness harness = GameHarness.create()) {
            harness.execute(CommandWord.GO, "east");
            assertEquals("in a lecture theater", harness.game.getCurrentRoom().getShortDescription());
            assertEquals(1, harness.game.getHistorySize());
            assertContains("in a lecture theater", harness.output());
        }
    }

    @Test
    @DisplayName("look 重复显示当前房间")
    void lookShowsCurrentRoom() {
        try (GameHarness harness = GameHarness.create()) {
            harness.execute(CommandWord.GO, "east");
            harness.execute(CommandWord.LOOK, null);
            assertContains("in a lecture theater", harness.output());
        }
    }

    @Test
    @DisplayName("back 逐层返回起点，起点再返回时给出提示")
    void backWalksHistory() {
        try (GameHarness harness = GameHarness.create()) {
            harness.execute(CommandWord.GO, "south");
            harness.execute(CommandWord.GO, "east");
            assertEquals(2, harness.game.getHistorySize());

            harness.execute(CommandWord.BACK, null);
            assertEquals("in a computing lab", harness.game.getCurrentRoom().getShortDescription());
            harness.execute(CommandWord.BACK, null);
            assertEquals("outside the main entrance of the university",
                    harness.game.getCurrentRoom().getShortDescription());
            harness.execute(CommandWord.BACK, null);
            assertContains("already at the beginning", harness.output());
        }
    }

    @Test
    @DisplayName("take 成功拾取后房间中不再有该物品")
    void takesItemFromRoom() {
        try (GameHarness harness = GameHarness.create()) {
            harness.execute(CommandWord.TAKE, "coin");
            assertTrue(harness.game.getPlayer().hasItem("coin"));
            assertNull(harness.game.getCurrentRoom().findItem("coin"));
            assertContains("You take the coin (0.2 kg).", harness.output());
        }
    }

    @Test
    @DisplayName("take 不存在的物品给出提示")
    void reportsMissingItem() {
        try (GameHarness harness = GameHarness.create()) {
            harness.execute(CommandWord.TAKE, "book");
            assertContains("There is no book here.", harness.output());
        }
    }

    @Test
    @DisplayName("超重物品无法拾取，且仍留在房间中")
    void rejectsOverweightItem() {
        try (GameHarness harness = GameHarness.create()) {
            harness.execute(CommandWord.GO, "south");
            harness.execute(CommandWord.TAKE, "book");
            harness.execute(CommandWord.TAKE, "cookie");
            harness.execute(CommandWord.GO, "east");
            harness.execute(CommandWord.TAKE, "printer");

            String output = harness.output();
            assertContains("You cannot carry the printer", output);
            assertNotNull(harness.game.getCurrentRoom().findItem("printer"));
            assertEquals(3.0, harness.game.getPlayer().getCurrentWeight(), 0.0001);
        }
    }

    @Test
    @DisplayName("吃掉魔法饼干后可以搬动打印机")
    void cookieIncreasesCapacity() {
        try (GameHarness harness = GameHarness.create()) {
            harness.execute(CommandWord.GO, "south");
            harness.execute(CommandWord.TAKE, "cookie");
            harness.execute(CommandWord.EAT, "cookie");
            assertEquals(14.0, harness.game.getPlayer().getMaxWeight(), 0.0001);
            assertFalse(harness.game.getPlayer().hasItem("cookie"));

            harness.execute(CommandWord.GO, "east");
            harness.execute(CommandWord.TAKE, "printer");
            assertTrue(harness.game.getPlayer().hasItem("printer"));
            assertContains("capacity increases to 14.0 kg", harness.output());
        }
    }

    @Test
    @DisplayName("eat 只接受魔法饼干，且必须先在背包中")
    void eatRejectsOtherItemsAndMissingCookie() {
        try (GameHarness harness = GameHarness.create()) {
            harness.execute(CommandWord.EAT, null);
            harness.execute(CommandWord.EAT, "book");
            harness.execute(CommandWord.EAT, "cookie");
            String output = harness.output();
            assertContains("Eat what?", output);
            assertContains("You can only eat the magic cookie.", output);
            assertContains("You don't have a magic cookie.", output);
        }
    }

    @Test
    @DisplayName("drop 将物品放回当前房间")
    void dropsItemIntoRoom() {
        try (GameHarness harness = GameHarness.create()) {
            harness.execute(CommandWord.TAKE, "coin");
            harness.execute(CommandWord.DROP, "coin");
            assertFalse(harness.game.getPlayer().hasItem("coin"));
            assertNotNull(harness.game.getCurrentRoom().findItem("coin"));
            assertContains("You drop the coin (0.2 kg).", harness.output());
        }
    }

    @Test
    @DisplayName("drop all 丢弃全部物品")
    void dropsAllItems() {
        try (GameHarness harness = GameHarness.create()) {
            harness.execute(CommandWord.TAKE, "coin");
            harness.execute(CommandWord.DROP, "all");
            assertTrue(harness.game.getPlayer().getInventory().isEmpty());
            assertContains("You drop everything", harness.output());
            harness.execute(CommandWord.DROP, "all");
            assertContains("You are not carrying anything.", harness.output());
        }
    }

    @Test
    @DisplayName("drop 不存在或未携带的物品给出提示")
    void reportsMissingDrop() {
        try (GameHarness harness = GameHarness.create()) {
            harness.execute(CommandWord.DROP, null);
            harness.execute(CommandWord.DROP, "book");
            String output = harness.output();
            assertContains("Drop what?", output);
            assertContains("You are not carrying a book.", output);
        }
    }

    @Test
    @DisplayName("items 同时显示房间物品、背包物品和总重量")
    void itemsShowsBothInventories() {
        try (GameHarness harness = GameHarness.create()) {
            harness.execute(CommandWord.TAKE, "coin");
            harness.execute(CommandWord.ITEMS, null);
            String output = harness.output();
            assertContains("In this room:", output);
            assertContains("Room total: 0.0 kg", output);
            assertContains("You are carrying:", output);
            assertContains("coin (0.2 kg)", output);
            assertContains("Carried: 0.2 / 4.0 kg", output);
        }
    }

    @Test
    @DisplayName("传送房间会随机传送到其他房间，back 可回到进入前的房间")
    void transporterMovesPlayerRandomly() {
        try (GameHarness harness = GameHarness.create("", 7L)) {
            harness.execute(CommandWord.GO, "south");
            harness.execute(CommandWord.GO, "up");
            assertNotEquals("in a humming transporter room",
                    harness.game.getCurrentRoom().getShortDescription());
            assertEquals(2, harness.game.getHistorySize());
            assertContains("A transporter beam grabs you", harness.output());

            harness.execute(CommandWord.BACK, null);
            assertEquals("in a computing lab", harness.game.getCurrentRoom().getShortDescription());
        }
    }

    @Test
    @DisplayName("quit 携带参数时取消退出，确认后结束游戏")
    void quitNeedsNoArgument() {
        try (GameHarness harness = GameHarness.create()) {
            assertFalse(harness.execute(CommandWord.QUIT, "now"));
            assertContains("Quit what?", harness.output());
            assertTrue(harness.execute(CommandWord.QUIT, null));
        }
    }

    @Test
    @DisplayName("输入结束时游戏正常退出")
    void eofEndsGame() {
        try (GameHarness harness = GameHarness.create("", 1L)) {
            harness.game.play();
            assertContains("Thank you for playing.", harness.output());
        }
    }
}
