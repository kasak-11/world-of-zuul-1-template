package cn.edu.whut.sept.zuul;

import java.io.PrintStream;
import java.util.Locale;
import java.util.Scanner;

/**
 * 命令解析器。
 *
 * <p>从输入流读取一行文本，按空白切分，将第一个单词转换为 {@link CommandWord}。
 * 解析器不判断命令是否能在当前上下文中执行，也不产生游戏业务输出，
 * 只负责生成 {@link Command} 对象。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 胡奕
 * @version 2.0
 */
public final class Parser {
    private final CommandWords commands;
    private final Scanner reader;
    private final PrintStream out;

    /**
     * 创建解析器。
     *
     * @param reader 输入扫描器
     * @param commands 命令字集合
     * @param out 用于输出命令提示符的流
     */
    public Parser(Scanner reader, CommandWords commands, PrintStream out) {
        this.reader = reader;
        this.commands = commands;
        this.out = out;
    }

    /**
     * 读取并解析下一条命令。
     *
     * <p>输入结束（EOF）时返回 {@code quit} 命令，保证游戏循环能够正常退出。
     * 多余的空格会被忽略，第三个及之后的单词不会进入命令对象。</p>
     *
     * @return 解析后的命令
     */
    public Command getCommand() {
        out.print("> ");
        if (!reader.hasNextLine()) {
            return new Command(CommandWord.QUIT, null);
        }
        String inputLine = reader.nextLine().trim();
        if (inputLine.isEmpty()) {
            return new Command(null, null);
        }
        String[] tokens = inputLine.split("\\s+");
        CommandWord word = commands.getCommandWord(tokens[0].toLowerCase(Locale.ROOT));
        String secondWord = tokens.length > 1 ? tokens[1] : null;
        return new Command(word, secondWord);
    }

    /**
     * 输出所有可用命令。
     */
    public void showCommands() {
        commands.showAll(out);
    }
}
