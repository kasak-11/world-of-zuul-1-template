package cn.edu.whut.sept.zuul;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Scanner;

/**
 * 游戏主控制器。
 *
 * <p>负责组装世界、解析器和命令处理器，并维护游戏主循环。命令分发使用
 * {@link EnumMap} 保存“命令字到处理器”的映射，取代了原先冗长的
 * {@code if-else if} 链。新增命令时只需要增加枚举值和注册处理器，
 * 不需要修改 {@link #processCommand(Command)}。</p>
 *
 * <p>本类通过构造函数注入输入流、输出流和随机数生成器，因此可以在单元测试中
 * 使用脚本化输入和固定随机种子，稳定地验证交互行为。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 胡奕
 * @version 2.0
 */
public final class Game {
    private static final double INITIAL_CAPACITY = 4.0;
    private static final double COOKIE_CAPACITY_BONUS = 10.0;

    private final Parser parser;
    private final PrintStream out;
    private final World world;
    private final Player player;
    private final Random random;
    private final Map<CommandWord, CommandHandler> handlers;
    private final Deque<Room> history;

    /**
     * 使用标准输入输出创建一个新游戏。
     */
    public Game() {
        this(System.in, System.out);
    }

    /**
     * 使用指定输入输出流创建一个新游戏。
     *
     * @param input 输入流
     * @param out 输出流
     */
    public Game(InputStream input, PrintStream out) {
        this(new Scanner(input), out, new Random());
    }

    /**
     * 使用脚本化输入和固定随机种子创建游戏，便于测试。
     *
     * @param scanner 输入扫描器
     * @param out 输出流
     * @param random 随机数生成器
     */
    public Game(Scanner scanner, PrintStream out, Random random) {
        this(new World(), scanner, out, random);
    }

    /**
     * 使用自定义世界创建游戏。
     *
     * @param world 游戏世界
     * @param scanner 输入扫描器
     * @param out 输出流
     * @param random 随机数生成器
     */
    Game(World world, Scanner scanner, PrintStream out, Random random) {
        this.world = Objects.requireNonNull(world, "游戏世界不能为空");
        this.out = Objects.requireNonNull(out, "输出流不能为空");
        this.random = Objects.requireNonNull(random, "随机数生成器不能为空");
        this.parser = new Parser(Objects.requireNonNull(scanner, "输入扫描器不能为空"),
                new CommandWords(), out);
        this.player = new Player("Explorer", world.getStartRoom(), INITIAL_CAPACITY);
        this.history = new ArrayDeque<>();
        this.handlers = new EnumMap<>(CommandWord.class);
        registerHandlers();
    }

    private void registerHandlers() {
        handlers.put(CommandWord.GO, (game, command) -> {
            game.goRoom(command.getSecondWord());
            return false;
        });
        handlers.put(CommandWord.HELP, (game, command) -> {
            game.printHelp();
            return false;
        });
        handlers.put(CommandWord.QUIT, (game, command) -> game.quit(command));
        handlers.put(CommandWord.LOOK, (game, command) -> {
            game.look();
            return false;
        });
        handlers.put(CommandWord.BACK, (game, command) -> {
            game.goBack();
            return false;
        });
        handlers.put(CommandWord.TAKE, (game, command) -> {
            game.takeItem(command.getSecondWord());
            return false;
        });
        handlers.put(CommandWord.DROP, (game, command) -> {
            game.dropItem(command.getSecondWord());
            return false;
        });
        handlers.put(CommandWord.ITEMS, (game, command) -> {
            game.showItems();
            return false;
        });
        handlers.put(CommandWord.EAT, (game, command) -> {
            game.eat(command.getSecondWord());
            return false;
        });
    }

    /**
     * 运行游戏主循环，直到玩家退出或输入结束。
     */
    public void play() {
        printWelcome();
        boolean running = true;
        while (running) {
            Command command = parser.getCommand();
            running = !processCommand(command);
        }
        out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 执行一条命令。
     *
     * @param command 待执行命令
     * @return 命令要求退出游戏时返回 {@code true}
     */
    boolean processCommand(Command command) {
        if (command == null || command.isUnknown()) {
            out.println("I don't know what you mean...");
            return false;
        }
        CommandHandler handler = handlers.get(command.getCommandWord());
        if (handler == null) {
            out.println("I don't know what you mean...");
            return false;
        }
        return handler.execute(this, command);
    }

    private void printWelcome() {
        out.println();
        out.println("Welcome to the World of Zuul!");
        out.println("World of Zuul is a new, incredibly boring adventure game.");
        out.println("Type 'help' if you need help.");
        out.println();
        out.println(player.getCurrentRoom().getLongDescription());
    }

    private void printHelp() {
        out.println("You are lost. You are alone. You wander");
        out.println("around at the university.");
        out.println();
        out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 向指定方向移动。若目标房间是传送房间，则随机传送到其他房间。
     *
     * @param direction 方向
     */
    void goRoom(String direction) {
        if (direction == null || direction.isBlank()) {
            out.println("Go where?");
            return;
        }
        Room nextRoom = player.getCurrentRoom().getExit(direction);
        if (nextRoom == null) {
            out.println("There is no door!");
            return;
        }
        enterRoom(nextRoom);
    }

    private void enterRoom(Room nextRoom) {
        Room previousRoom = player.getCurrentRoom();
        history.push(previousRoom);

        Room destination = nextRoom;
        if (nextRoom.isTransport()) {
            List<Room> candidates = new ArrayList<>();
            for (Room room : world.getRooms().values()) {
                if (room != nextRoom && room != previousRoom) {
                    candidates.add(room);
                }
            }
            destination = candidates.get(random.nextInt(candidates.size()));
            out.println("A transporter beam grabs you and drops you somewhere else!");
        }
        player.moveTo(destination);
        out.println(destination.getLongDescription());
    }

    /**
     * 返回上一个房间。历史栈为空时给出提示。
     */
    void goBack() {
        if (history.isEmpty()) {
            out.println("You are already at the beginning. There is no way back.");
            return;
        }
        Room previousRoom = history.pop();
        player.moveTo(previousRoom);
        out.println("You go back.");
        out.println(previousRoom.getLongDescription());
    }

    /**
     * 查看当前房间。
     */
    void look() {
        out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 拾取当前房间中的物品。
     *
     * @param itemName 物品名称
     */
    void takeItem(String itemName) {
        if (itemName == null || itemName.isBlank()) {
            out.println("Take what?");
            return;
        }
        Room room = player.getCurrentRoom();
        Item item = room.findItem(itemName);
        if (item == null) {
            out.println("There is no " + itemName + " here.");
            return;
        }
        if (!player.take(item)) {
            out.printf(Locale.ROOT, "You cannot carry the %s. It weighs %.1f kg, but you can carry at most %.1f kg.%n",
                    item.getName(), item.getWeight(), player.getMaxWeight());
            return;
        }
        room.removeItem(item.getName());
        out.printf(Locale.ROOT, "You take the %s (%.1f kg).%n", item.getName(), item.getWeight());
    }

    /**
     * 丢弃背包中的物品。参数为 {@code all} 时丢弃全部物品。
     *
     * @param itemName 物品名称或 {@code all}
     */
    void dropItem(String itemName) {
        if (itemName == null || itemName.isBlank()) {
            out.println("Drop what?");
            return;
        }
        Room room = player.getCurrentRoom();
        if ("all".equalsIgnoreCase(itemName)) {
            List<Item> dropped = player.dropAll();
            if (dropped.isEmpty()) {
                out.println("You are not carrying anything.");
                return;
            }
            for (Item item : dropped) {
                room.addItem(item);
            }
            out.println("You drop everything you are carrying.");
            return;
        }
        Item item = player.drop(itemName);
        if (item == null) {
            out.println("You are not carrying a " + itemName + ".");
            return;
        }
        room.addItem(item);
        out.printf(Locale.ROOT, "You drop the %s (%.1f kg).%n", item.getName(), item.getWeight());
    }

    /**
     * 显示当前房间和玩家背包中的物品及总重量。
     */
    void showItems() {
        Room room = player.getCurrentRoom();
        out.println("In this room:");
        printItemList(room.getItems(), "  ");
        out.printf(Locale.ROOT, "Room total: %.1f kg%n", room.getTotalWeight());
        out.println();
        out.println("You are carrying:");
        printItemList(player.getInventory(), "  ");
        out.printf(Locale.ROOT, "Carried: %.1f / %.1f kg%n",
                player.getCurrentWeight(), player.getMaxWeight());
    }

    private void printItemList(List<Item> items, String indent) {
        if (items.isEmpty()) {
            out.println(indent + "(nothing)");
            return;
        }
        for (Item item : items) {
            out.printf(Locale.ROOT, "%s%s (%.1f kg): %s%n",
                    indent, item.getName(), item.getWeight(), item.getDescription());
        }
    }

    /**
     * 吃掉魔法饼干，永久增加负重上限。
     *
     * @param itemName 物品名称
     */
    void eat(String itemName) {
        if (itemName == null || itemName.isBlank()) {
            out.println("Eat what?");
            return;
        }
        if (!"cookie".equalsIgnoreCase(itemName)) {
            out.println("You can only eat the magic cookie.");
            return;
        }
        if (!player.hasItem("cookie")) {
            out.println("You don't have a magic cookie.");
            return;
        }
        player.drop("cookie");
        player.increaseCapacity(COOKIE_CAPACITY_BONUS);
        out.printf(Locale.ROOT, "You eat the magic cookie. Your carrying capacity increases to %.1f kg.%n",
                player.getMaxWeight());
    }

    private boolean quit(Command command) {
        if (command.hasSecondWord()) {
            out.println("Quit what?");
            return false;
        }
        return true;
    }

    /**
     * 返回当前玩家，供测试和扩展功能使用。
     *
     * @return 玩家对象
     */
    Player getPlayer() {
        return player;
    }

    /**
     * 返回当前房间。
     *
     * @return 当前房间
     */
    Room getCurrentRoom() {
        return player.getCurrentRoom();
    }

    /**
     * 返回返回历史栈的大小。
     *
     * @return 历史房间数量
     */
    int getHistorySize() {
        return history.size();
    }
}
