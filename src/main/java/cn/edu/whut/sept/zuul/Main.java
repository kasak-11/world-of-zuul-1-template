package cn.edu.whut.sept.zuul;

/**
 * 游戏程序入口。
 *
 * @author Michael Kölling and David J. Barnes
 * @author 胡奕
 * @version 2.0
 */
public final class Main {
    private Main() {
        // 工具类不允许实例化
    }

    /**
     * 创建游戏并开始主循环。
     *
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
