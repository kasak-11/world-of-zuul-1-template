package cn.edu.whut.sept.zuul;

/**
 * 一次已经解析完成的用户命令。
 *
 * <p>命令对象只保存“做什么”和“对谁做”，不包含任何游戏业务逻辑。
 * 具体的执行工作由 {@link CommandHandler} 完成，从而把命令解析与命令执行解耦。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 胡奕
 * @version 2.0
 */
public final class Command {
    private final CommandWord commandWord;
    private final String secondWord;

    /**
     * 创建一个命令对象。
     *
     * @param commandWord 命令字；{@code null} 表示无法识别的命令
     * @param secondWord 命令参数，可以为 {@code null}
     */
    public Command(CommandWord commandWord, String secondWord) {
        this.commandWord = commandWord;
        this.secondWord = secondWord;
    }

    /**
     * 返回命令字。
     *
     * @return 命令枚举；未知命令返回 {@code null}
     */
    public CommandWord getCommandWord() {
        return commandWord;
    }

    /**
     * 返回命令的第二个单词（参数）。
     *
     * @return 第二个单词；没有参数时返回 {@code null}
     */
    public String getSecondWord() {
        return secondWord;
    }

    /**
     * 判断命令是否无法识别。
     *
     * @return 命令字为空时返回 {@code true}
     */
    public boolean isUnknown() {
        return commandWord == null;
    }

    /**
     * 判断命令是否带有第二个单词。
     *
     * @return 存在第二个单词时返回 {@code true}
     */
    public boolean hasSecondWord() {
        return secondWord != null;
    }
}
