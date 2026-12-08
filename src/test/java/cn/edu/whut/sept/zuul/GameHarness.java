package cn.edu.whut.sept.zuul;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.Scanner;

/**
 * 测试辅助工具：用脚本化输入和固定随机种子构造游戏，并捕获控制台输出。
 */
final class GameHarness implements AutoCloseable {
    private final ByteArrayOutputStream buffer;
    private final PrintStream out;
    final Game game;

    private GameHarness(String input, long seed) {
        buffer = new ByteArrayOutputStream();
        out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        game = new Game(new Scanner(input), out, new Random(seed));
    }

    static GameHarness create() {
        return create("", 20261208L);
    }

    static GameHarness create(String input, long seed) {
        return new GameHarness(input, seed);
    }

    String output() {
        out.flush();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    boolean execute(CommandWord word, String argument) {
        return game.processCommand(new Command(word, argument));
    }

    @Override
    public void close() {
        out.close();
    }
}
