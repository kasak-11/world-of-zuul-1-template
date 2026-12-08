package cn.edu.whut.sept.zuul;

import java.util.Locale;

/**
 * 游戏支持的全部命令字。
 *
 * <p>使用枚举集中管理命令字，可以避免在命令解析和命令分发两处分别维护字符串常量。
 * 新增命令时只需在此增加一个枚举值，再在 {@link Game} 的命令处理器注册表中注册对应处理器。</p>
 *
 * @author 胡奕
 * @version 2.0
 */
public enum CommandWord {
    /** 向指定方向移动。 */
    GO("go"),
    /** 退出游戏。 */
    QUIT("quit"),
    /** 显示帮助信息。 */
    HELP("help"),
    /** 查看当前房间。 */
    LOOK("look"),
    /** 返回上一个房间。 */
    BACK("back"),
    /** 拾取物品。 */
    TAKE("take"),
    /** 丢弃物品。 */
    DROP("drop"),
    /** 查看房间和背包中的物品。 */
    ITEMS("items"),
    /** 吃掉魔法饼干。 */
    EAT("eat");

    private final String word;

    CommandWord(String word) {
        this.word = word;
    }

    /**
     * 返回命令字的英文拼写。
     *
     * @return 小写命令字
     */
    public String getWord() {
        return word;
    }

    /**
     * 将用户输入转换为命令枚举，大小写不敏感。
     *
     * @param text 用户输入的命令字，可以为 {@code null}
     * @return 匹配的枚举值；无法匹配时返回 {@code null}
     */
    public static CommandWord fromString(String text) {
        if (text == null) {
            return null;
        }
        String normalized = text.trim().toLowerCase(Locale.ROOT);
        for (CommandWord word : values()) {
            if (word.word.equals(normalized)) {
                return word;
            }
        }
        return null;
    }

    /**
     * 返回所有命令字，用于帮助信息展示。
     *
     * @return 命令字数组
     */
    public static String[] allWords() {
        CommandWord[] values = values();
        String[] words = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            words[i] = values[i].word;
        }
        return words;
    }
}
