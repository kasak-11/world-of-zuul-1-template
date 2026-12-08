package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Scanner;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * {@link CommandWords} 与 {@link Parser} 的单元测试。
 */
class ParserTest {

    private Command parse(String input) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        Parser parser = new Parser(new Scanner(input), new CommandWords(), out);
        return parser.getCommand();
    }

    @Test
    @DisplayName("解析器识别合法命令及参数")
    void parsesCommandAndArgument() {
        Command command = parse("GO east\n");
        assertSame(CommandWord.GO, command.getCommandWord());
        assertEquals("east", command.getSecondWord());
    }

    @Test
    @DisplayName("空行被解析为未知命令")
    void blankLineIsUnknown() {
        assertTrue(parse("\n").isUnknown());
        assertTrue(parse("   \n").isUnknown());
    }

    @Test
    @DisplayName("多余单词被忽略")
    void ignoresExtraWords() {
        Command command = parse("take magic cookie\n");
        assertSame(CommandWord.TAKE, command.getCommandWord());
        assertEquals("magic", command.getSecondWord());
    }

    @Test
    @DisplayName("输入结束时返回 quit，避免死循环")
    void eofReturnsQuit() {
        assertSame(CommandWord.QUIT, parse("").getCommandWord());
    }

    @Test
    @DisplayName("命令字集合可以判断并展示全部命令")
    void commandWordsCanValidateAndShow() {
        CommandWords words = new CommandWords();
        assertTrue(words.isCommand("look"));
        assertTrue(words.isCommand("EAT"));
        assertFalse(words.isCommand("dance"));
        assertNull(words.getCommandWord("dance"));

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        words.showAll(out);
        String text = buffer.toString(StandardCharsets.UTF_8);
        for (CommandWord word : CommandWord.values()) {
            assertTrue(text.contains(word.getWord()), "帮助信息应包含 " + word.getWord());
        }
        assertEquals(1, text.lines().count());
    }

    @Test
    @DisplayName("解析器输出命令提示符")
    void parserPrintsPrompt() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        Parser parser = new Parser(new Scanner("look\n"), new CommandWords(), out);
        parser.getCommand();
        out.flush();
        assertEquals("> ", buffer.toString(StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("大写命令字会被规范化")
    void normalizesLocaleIndependentCase() {
        Command command = parse("LOOK\n");
        assertSame(CommandWord.LOOK, command.getCommandWord());
        assertEquals("look", command.getCommandWord().getWord().toLowerCase(Locale.ROOT));
    }
}
