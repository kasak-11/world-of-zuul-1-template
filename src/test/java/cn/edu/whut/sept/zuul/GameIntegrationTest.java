package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 端到端场景测试：从命令行输入完整游戏脚本，验证多项功能协作。
 */
class GameIntegrationTest {

    @Test
    @DisplayName("完整游戏脚本：探索、拾取、吃饼干、搬重物、丢弃和返回")
    void completeAdventureScenario() {
        String script = String.join("\n",
                "help",
                "go south",
                "take book",
                "take cookie",
                "eat cookie",
                "go east",
                "take printer",
                "items",
                "drop all",
                "back",
                "items",
                "quit") + "\n";

        try (GameHarness harness = GameHarness.create(script, 42L)) {
            harness.game.play();
            String output = harness.output();

            assertTrue(output.contains("You take the book (2.5 kg)."));
            assertTrue(output.contains("Your carrying capacity increases to 14.0 kg."));
            assertTrue(output.contains("You take the printer (8.0 kg)."));
            assertTrue(output.contains("Carried: 10.5 / 14.0 kg"));
            assertTrue(output.contains("You drop everything you are carrying."));
            assertTrue(output.contains("in a computing lab"));
            assertTrue(output.contains("Room total: 0.0 kg"));
            assertTrue(output.contains("Thank you for playing."));
        }
    }

    @Test
    @DisplayName("传送后继续探索不会破坏返回历史")
    void teleportThenContinueExploring() {
        String script = "go south\ngo up\nback\ngo east\nback\nquit\n";
        try (GameHarness harness = GameHarness.create(script, 3L)) {
            harness.game.play();
            String output = harness.output();
            assertTrue(output.contains("A transporter beam grabs you"));
            assertTrue(output.contains("You go back."));
            assertTrue(output.contains("in the computing admin office"));
            assertTrue(output.contains("Thank you for playing."));
        }
    }
}
