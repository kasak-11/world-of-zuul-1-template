package cn.edu.whut.sept.zuul;

/**
 * 游戏命令处理器。
 *
 * <p>每种命令对应一个处理器。{@link Game} 使用 {@link java.util.EnumMap} 保存命令到处理器的映射，
 * 代替原先的 {@code if-else if} 长链。新增命令时只需注册新的处理器，不必修改命令分发逻辑，
 * 符合开闭原则。</p>
 *
 * @author 胡奕
 * @version 2.0
 */
@FunctionalInterface
public interface CommandHandler {
    /**
     * 执行命令。
     *
     * @param game 当前游戏对象
     * @param command 待执行的命令
     * @return 如果命令要求结束游戏则返回 {@code true}
     */
    boolean execute(Game game, Command command);
}
