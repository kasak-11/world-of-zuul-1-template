# 架构与设计说明

## 1. 分层结构

```mermaid
flowchart TD
    UI[Main / 控制台] --> G[Game 游戏控制器]
    G --> P[Parser 解析器]
    P --> CW[CommandWords]
    P --> C[Command 命令值对象]
    G --> H[CommandHandler 命令处理器]
    G --> PL[Player 玩家]
    G --> W[World 世界]
    W --> R[Room 房间]
    R --> I[Item 物品]
    PL --> R
    PL --> I
    H --> G
```

- **表现层**：`Main` 只负责创建 `Game` 并调用 `play()`；
- **控制层**：`Game` 维护主循环、命令处理器注册表、返回栈和游戏规则；
- **解析层**：`Parser`、`CommandWords`、`CommandWord`、`Command` 把文本转换为命令对象；
- **领域层**：`World`、`Room`、`Item`、`Player` 表达游戏世界和玩家状态。

## 2. UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }

    class Game {
        -Parser parser
        -PrintStream out
        -World world
        -Player player
        -Random random
        -Map~CommandWord, CommandHandler~ handlers
        -Deque~Room~ history
        +Game()
        +Game(InputStream, PrintStream)
        +Game(Scanner, PrintStream, Random)
        +play()
        ~processCommand(Command) boolean
        ~goRoom(String)
        ~goBack()
        ~look()
        ~takeItem(String)
        ~dropItem(String)
        ~showItems()
        ~eat(String)
    }

    class Parser {
        -Scanner reader
        -CommandWords commands
        -PrintStream out
        +getCommand() Command
        +showCommands()
    }

    class CommandWords {
        +isCommand(String) boolean
        +getCommandWord(String) CommandWord
        +showAll(PrintStream)
    }

    class CommandWord {
        <<enumeration>>
        GO
        QUIT
        HELP
        LOOK
        BACK
        TAKE
        DROP
        ITEMS
        EAT
        +getWord() String
        +fromString(String) CommandWord
        +allWords() String[]
    }

    class Command {
        -CommandWord commandWord
        -String secondWord
        +getCommandWord() CommandWord
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }

    class CommandHandler {
        <<interface>>
        +execute(Game, Command) boolean
    }

    class World {
        -Map~String, Room~ rooms
        -Room startRoom
        +getStartRoom() Room
        +getRoom(String) Room
        +getRooms() Map
    }

    class Room {
        -String description
        -Map~String, Room~ exits
        -List~Item~ items
        -boolean transport
        +setExit(String, Room)
        +getExit(String) Room
        +addItem(Item)
        +removeItem(String) Item
        +findItem(String) Item
        +getItems() List
        +getTotalWeight() double
        +getLongDescription() String
        +isTransport() boolean
    }

    class Item {
        -String name
        -String description
        -double weight
        +getName() String
        +getDescription() String
        +getWeight() double
        +matches(String) boolean
    }

    class Player {
        -String name
        -Room currentRoom
        -List~Item~ inventory
        -double maxWeight
        +moveTo(Room)
        +take(Item) boolean
        +drop(String) Item
        +dropAll() List
        +canCarry(Item) boolean
        +getCurrentWeight() double
        +increaseCapacity(double)
    }

    Main --> Game
    Game --> Parser
    Game --> Player
    Game --> World
    Game o-- CommandHandler
    Game --> Command
    Parser --> CommandWords
    Parser ..> Command
    Command --> CommandWord
    CommandHandler ..> Game
    CommandHandler ..> Command
    World o-- Room
    Room o-- Item
    Player --> Room
    Player o-- Item
```

## 3. 命令分发设计

原实现：

```java
if (commandWord.equals("help")) {
    printHelp();
} else if (commandWord.equals("go")) {
    goRoom(command);
} else if (commandWord.equals("quit")) {
    wantToQuit = quit(command);
}
```

问题：每增加一个命令都要修改 `processCommand`，违反开闭原则；字符串比较容易拼写错误；
命令解析与执行耦合在同一个方法中。

新实现使用“枚举 + 函数式处理器 + EnumMap”：

```java
private final Map<CommandWord, CommandHandler> handlers = new EnumMap<>(CommandWord.class);

handlers.put(CommandWord.TAKE, (game, command) -> {
    game.takeItem(command.getSecondWord());
    return false;
});
```

分发逻辑退化为一次查表：

```java
CommandHandler handler = handlers.get(command.getCommandWord());
return handler != null && handler.execute(this, command);
```

新增命令的步骤：

1. 在 `CommandWord` 中增加枚举值；
2. 在 `Game.registerHandlers()` 中注册处理器；
3. 在 `Game` 中实现对应业务方法；
4. 增加测试和帮助文档。

不需要修改 `processCommand`，也不需要修改 `Parser` 的解析算法。

## 4. 关键流程

### 4.1 移动与返回

```mermaid
sequenceDiagram
    participant U as 用户
    participant P as Parser
    participant G as Game
    participant R as Room
    participant H as 返回栈

    U->>P: go south
    P->>G: Command(GO, "south")
    G->>R: getExit("south")
    R-->>G: lab
    G->>H: push(outside)
    G->>G: 检查 lab 是否传送房间
    G->>R: getLongDescription()
    R-->>U: 输出房间描述
```

`back` 从栈顶弹出一个房间，将玩家移动回去。传送房间在压栈后再决定随机目的地，
因此返回栈记录的是“进入传送房之前”的房间，而不是传送房本身。

### 4.2 拾取与负重

```mermaid
sequenceDiagram
    participant U as 用户
    participant G as Game
    participant R as Room
    participant P as Player

    U->>G: take printer
    G->>R: findItem("printer")
    R-->>G: printer (8.0 kg)
    G->>P: take(printer)
    alt 未超重
        P-->>G: true
        G->>R: removeItem("printer")
        G-->>U: You take the printer.
    else 超重
        P-->>G: false
        G-->>U: You cannot carry the printer...
    end
```

先判断能否携带，成功后才从房间移除，保证失败时世界状态不变。

### 4.3 魔法饼干

`eat cookie` 要求饼干在玩家背包中，而不是只要求房间里有。食用后：

1. 从背包移除 `cookie`；
2. `Player.increaseCapacity(10.0)`；
3. 输出新的负重上限。

这个顺序保证“吃掉后立刻可以搬重物”，也避免饼干被重复食用。

## 5. 设计原则

| 原则 | 体现 |
| --- | --- |
| 单一职责 | `Parser` 只解析，`Game` 只控制流程，`Player` 只管理玩家状态 |
| 开闭原则 | 新命令通过注册处理器扩展，不修改分发方法 |
| 依赖倒置 | `Game` 依赖 `CommandHandler` 接口，而不是具体命令类 |
| 封装 | `Room` 的物品列表、`Player` 的背包只暴露只读视图 |
| 可测试性 | 注入 `Scanner`、`PrintStream`、`Random`，测试无需真实控制台 |
| 防御式编程 | 对空名称、负重量、空房间、非法方向进行校验 |

## 6. 已知取舍

- 为了保持命令行游戏的简洁性，没有引入 Spring 等依赖注入框架；
- 命令处理器使用 lambda 注册，减少 9 个只包含一行调用的类；如果命令逻辑继续增长，
  可以平滑地改为独立的 `GoCommand`、`TakeCommand` 等类；
- 物品名称只支持一个单词（如 `cookie`、`printer`），与模板的两词命令格式保持一致；
- 传送目的地从“非传送房且非进入前房间”的集合中随机选择，避免原地打转。
