package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * {@link Command} 与 {@link CommandWord} 的单元测试。
 */
class CommandTest {

    @Test
    @DisplayName("未知命令的 commandWord 为空")
    void unknownCommandHasNullWord() {
        Command command = new Command(null, null);
        assertTrue(command.isUnknown());
        assertNull(command.getCommandWord());
        assertFalse(command.hasSecondWord());
    }

    @Test
    @DisplayName("命令可以保存第二个单词")
    void commandKeepsSecondWord() {
        Command command = new Command(CommandWord.GO, "east");
        assertFalse(command.isUnknown());
        assertTrue(command.hasSecondWord());
        assertEquals("east", command.getSecondWord());
        assertSame(CommandWord.GO, command.getCommandWord());
    }

    @Test
    @DisplayName("命令字大小写不敏感")
    void commandWordIsCaseInsensitive() {
        assertSame(CommandWord.GO, CommandWord.fromString("GO"));
        assertSame(CommandWord.TAKE, CommandWord.fromString("  Take  "));
        assertNull(CommandWord.fromString("fly"));
        assertNull(CommandWord.fromString(null));
    }

    @Test
    @DisplayName("所有命令字都能被列出")
    void allWordsContainsEveryCommand() {
        String[] words = CommandWord.allWords();
        assertEquals(CommandWord.values().length, words.length);
        for (CommandWord word : CommandWord.values()) {
            assertEquals(word.getWord(), words[word.ordinal()]);
        }
    }
}
