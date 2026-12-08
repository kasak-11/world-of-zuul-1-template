package cn.edu.whut.sept.zuul;

import java.io.PrintStream;

/**
 * 负责维护游戏支持的命令字集合。
 *
 * <p>该类只做“字符串到命令枚举”的转换以及帮助信息输出，不执行任何游戏命令。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 胡奕
 * @version 2.0
 */
public final class CommandWords {
    /**
     * 判断给定文本是否为合法命令字。
     *
     * @param text 待判断的文本，可以为 {@code null}
     * @return 是合法命令字时返回 {@code true}
     */
    public boolean isCommand(String text) {
        return CommandWord.fromString(text) != null;
    }

    /**
     * 将文本转换为命令枚举。
     *
     * @param text 用户输入的命令字
     * @return 匹配的命令；无法识别时返回 {@code null}
     */
    public CommandWord getCommandWord(String text) {
        return CommandWord.fromString(text);
    }

    /**
     * 将所有合法命令输出到指定流，命令之间以两个空格分隔。
     *
     * @param out 输出流
     */
    public void showAll(PrintStream out) {
        out.println(String.join("  ", CommandWord.allWords()));
    }
}
