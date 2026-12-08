# 软件工程实践一报告

## World of Zuul 文本冒险游戏的设计改进与功能扩充

| 项目 | 内容 |
| --- | --- |
| 课程 | 软件工程实践 1（2026 秋季） |
| 姓名 | 胡奕 |
| 学号 | 1024005219 |
| GitHub | `kasak-11` |
| 模板仓库 | `wutaise/world-of-zuul-1-template` |
| 个人仓库 | `https://github.com/kasak-11/world-of-zuul-1-template` |
| 完成日期 | 2026-12-08 |
| 版本 | v2.0.0 |

---

## 摘要

本项目以课程提供的 World of Zuul 文本冒险游戏模板为基础，完成了从“能运行的小程序”
到“结构清晰、可测试、可扩展的个人软件项目”的改造。主要工作包括：

1. 分析原工程的六个类及其职责，识别命令分发、房间建模和玩家状态三方面的设计缺陷；
2. 使用“命令枚举 + 函数式处理器 + `EnumMap`”重构命令分发，消除 `Game.processCommand`
   中的 `if-else` 长链；
3. 新增 `Item`、`Player`、`World` 等领域类，实现房间物品、玩家背包与负重、逐层返回、
   传送房间、魔法饼干五项功能；
4. 为全部公开 API 编写 Javadoc，统一编码规范；
5. 编写 55 个 JUnit 5 测试，覆盖领域模型、命令交互和端到端流程，全部通过；
6. 配置 Maven 构建与 GitHub Actions，持续验证代码质量；
7. 使用 Git 分支、语义化提交和版本标签记录个人软件过程，并建立 PSP 时间、缺陷、
   规模和测试记录。

项目最终形成了一个职责分层、可扩展、可回归测试的 Java 17 工程，为后续增加存档、
网络多人或图形界面留下了清晰的扩展点。

---

## 1. 任务概述

### 1.1 课程要求

课程要求个人完成以下工作：

- 阅读并描述样例工程，绘制 UML 类图；
- 基于 Javadoc 规范标注代码；
- 分析设计缺陷，完成约三项功能扩充；
- 编写单元测试；
- 在项目根目录编写 `REPORT.md`；
- 通过 Git 记录开发过程，并同步到个人 GitHub 仓库。

### 1.2 本项目的完成范围

| 要求 | 完成情况 |
| --- | --- |
| 样例工程结构分析 | 完成，见第 2 节 |
| UML 类图 | 完成，见第 3.1 节与 `docs/design/architecture.md` |
| 命令模式重构 | 完成 |
| 功能扩充 | 完成 5 项：房间物品、玩家背包与负重、`back`、传送房间、魔法饼干 |
| Javadoc | 全部包、公开类、接口、枚举、公开方法、参数和返回值 |
| 单元测试 | 55 个 JUnit 5 测试，全部通过 |
| Git 过程 | 功能分支、语义化提交、版本标签、远程同步 |
| 报告 | 本文件，以及 PSP 与设计文档 |

---

## 2. 原工程分析

### 2.1 原工程结构

模板工程只有六个 Java 类，均位于 `cn.edu.whut.sept.zuul` 包：

| 类 | 职责 | 主要问题 |
| --- | --- | --- |
| `Main` | 创建 `Game` 并调用 `play()` | 职责单一，问题不大 |
| `Game` | 创建房间、解析命令、执行命令、维护主循环 | 职责过多；`processCommand` 使用 `if-else` 链；直接依赖 `System.out` |
| `Parser` | 从 `System.in` 读取一行并转换为 `Command` | 直接依赖 `System.in` 和 `System.out`，难以测试 |
| `CommandWords` | 保存 `go/quit/help` 三个字符串 | 命令字分散在字符串数组中，新增命令需多处修改 |
| `Command` | 保存命令字和第二个单词 | 使用可空字符串，缺少类型约束 |
| `Room` | 保存描述和出口 | 不能存放物品；没有传送等特殊行为 |

原工程的类关系可以概括为：

```mermaid
classDiagram
    class Main
    class Game {
        -Parser parser
        -Room currentRoom
        +play()
        -processCommand(Command)
        -createRooms()
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +getCommand()
    }
    class CommandWords {
        -String[] validCommands
        +isCommand()
        +showAll()
    }
    class Command {
        -String commandWord
        -String secondWord
    }
    class Room {
        -String description
        -HashMap~String, Room~ exits
        +setExit()
        +getExit()
        +getLongDescription()
    }
    Main --> Game
    Game --> Parser
    Game --> Room
    Parser --> CommandWords
    Parser --> Command
```

### 2.2 原工程的主要缺陷

#### 缺陷一：命令分发违反开闭原则

`Game.processCommand` 通过字符串比较和 `if-else if` 分派命令：

```java
if (commandWord.equals("help")) {
    printHelp();
} else if (commandWord.equals("go")) {
    goRoom(command);
} else if (commandWord.equals("quit")) {
    wantToQuit = quit(command);
}
```

每增加一个命令都要修改这个方法，方法会随命令数量增长而膨胀；字符串拼写错误只能在运行时发现；
命令解析、命令执行和退出控制耦合在一起。

#### 缺陷二：房间模型过于贫乏

`Room` 只有描述和出口，无法表达“房间里有物品”。原模板的探险体验因此只剩下移动，
没有拾取、查看物品等冒险游戏的基本要素。

#### 缺陷三：玩家状态散落在 Game 中

`Game` 直接用 `currentRoom` 字段表示玩家位置，没有独立的 `Player` 对象。随着背包、姓名、
负重等需求出现，`Game` 会继续膨胀，且无法单独测试玩家行为。

#### 缺陷四：不可测试

`Parser` 在构造函数中直接创建 `new Scanner(System.in)`，`Game` 直接调用 `System.out.println`。
测试只能启动真实控制台，无法注入脚本输入，也无法稳定断言输出。

#### 缺陷五：缺少返回机制

玩家只能前进，不能退回上一个房间。对于有多条分支的地图，这会显著降低探索体验。

---

## 3. 需求与设计

### 3.1 目标架构

重构后的系统分为四层：

```mermaid
flowchart TD
    A[Main 入口] --> B[Game 控制器]
    B --> C[Parser / Command 命令层]
    B --> D[CommandHandler 处理器]
    B --> E[Player 玩家]
    B --> F[World 世界]
    F --> G[Room 房间]
    G --> H[Item 物品]
    E --> G
    E --> H
```

- **入口层**：`Main` 只负责启动；
- **控制层**：`Game` 维护主循环、返回栈、命令处理器表和游戏规则；
- **命令层**：`CommandWord`、`Command`、`CommandWords`、`Parser`、`CommandHandler`；
- **领域层**：`World`、`Room`、`Item`、`Player`。

### 3.2 UML 类图

```mermaid
classDiagram
    class Main
    class Game {
        -Parser parser
        -PrintStream out
        -World world
        -Player player
        -Random random
        -Map~CommandWord, CommandHandler~ handlers
        -Deque~Room~ history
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
    }
    class Command {
        -CommandWord commandWord
        -String secondWord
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
        +getTotalWeight() double
        +getLongDescription() String
    }
    class Item {
        -String name
        -String description
        -double weight
        +matches(String) boolean
    }
    class Player {
        -String name
        -Room currentRoom
        -List~Item~ inventory
        -double maxWeight
        +take(Item) boolean
        +drop(String) Item
        +dropAll() List
        +canCarry(Item) boolean
        +increaseCapacity(double)
    }
    Main --> Game
    Game --> Parser
    Game --> Player
    Game --> World
    Game o-- CommandHandler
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

### 3.3 命令模式设计

核心改动是用 `EnumMap` 建立命令到处理器的映射：

```java
private final Map<CommandWord, CommandHandler> handlers =
        new EnumMap<>(CommandWord.class);

handlers.put(CommandWord.TAKE, (game, command) -> {
    game.takeItem(command.getSecondWord());
    return false;
});
```

分发方法变为：

```java
CommandHandler handler = handlers.get(command.getCommandWord());
return handler != null && handler.execute(this, command);
```

新增命令只需：

1. 在 `CommandWord` 增加枚举值；
2. 在 `Game.registerHandlers()` 注册处理器；
3. 在 `Game` 中实现业务方法；
4. 增加测试。

不需要修改 `processCommand`，也不需要修改解析器的切分逻辑。

### 3.4 可测试性设计

- `Game` 构造函数接收 `Scanner`、`PrintStream`、`Random`；
- `Parser` 接收 `Scanner` 和 `PrintStream`；
- `World` 独立构建，可在测试中直接访问任意房间；
- `Player` 不依赖输入输出，可单独测试负重边界；
- `GameHarness` 用 `ByteArrayOutputStream` 捕获输出，用固定随机种子稳定测试传送。

---

## 4. 功能实现

### 4.1 房间物品与 `look`

`Room` 增加 `List<Item> items`，并提供：

- `addItem`、`removeItem`、`findItem`；
- `getItems` 返回只读视图；
- `getTotalWeight` 计算房间物品总重量；
- `getLongDescription` 同时输出描述、出口和物品。

`look` 直接输出当前房间的完整描述。示例：

```text
You are in a computing lab.
Exits: north east up
Items: book (2.5 kg), cookie (0.5 kg)
```

### 4.2 玩家、背包与负重

`Player` 保存姓名、当前房间、背包和最大负重，初始负重上限为 4.0 kg。核心不变量：

```text
背包总重量 <= 最大负重
```

`take` 先调用 `canCarry`，成功后才从房间移除物品；失败时房间和背包都不变。
`items` 同时打印房间物品、房间总重量、背包物品和当前负重/上限。

拾取打印机失败时的输出示例：

```text
You cannot carry the printer. It weighs 8.0 kg, but you can carry at most 4.0 kg.
```

### 4.3 `back` 与返回栈

`Game` 使用 `Deque<Room> history` 保存走过的房间。每次进入新房间前：

```java
history.push(previousRoom);
```

`back` 从栈顶弹出房间并移动：

```java
Room previousRoom = history.pop();
player.moveTo(previousRoom);
```

因此可以连续回退多层，直到起点；起点再执行 `back` 会给出提示，而不是抛出异常。

### 4.4 传送房间

实验室上方（`up`）连接一个传送房间。进入时：

1. 将进入前的房间压入返回栈；
2. 从“非传送房且非进入前房间”的集合中随机选择一个目的地；
3. 输出传送提示并显示目的地描述。

```java
if (nextRoom.isTransport()) {
    destination = candidates.get(random.nextInt(candidates.size()));
    out.println("A transporter beam grabs you and drops you somewhere else!");
}
```

由于压栈发生在传送之前，玩家传送后执行 `back` 仍能回到实验室，而不是回到传送房。

### 4.5 魔法饼干

实验室中放置 `cookie`（0.5 kg）。执行 `eat cookie` 需要满足：

- 参数必须是 `cookie`；
- 饼干必须在玩家背包中，而不是只放在房间里。

食用后移除饼干，并调用 `player.increaseCapacity(10.0)`，负重上限从 4.0 kg 变为 14.0 kg。
这样玩家可以先搬书本和饼干，吃掉饼干后再搬办公室的 8.0 kg 打印机。

### 4.6 地图与物品

```text
                    theater
                       |
        pub —— outside —— lab —— office
                       |       |
                     (start)  up
                              |
                         transporter
```

| 房间 | 出口 | 物品 |
| --- | --- | --- |
| outside | east/theater, south/lab, west/pub | coin 0.2 kg |
| theater | west/outside | ticket 0.1 kg |
| pub | east/outside | mug 1.0 kg |
| lab | north/outside, east/office, up/transporter | book 2.5 kg, cookie 0.5 kg |
| office | west/lab | printer 8.0 kg |
| transporter | 进入后随机传送 | leaflet 0.1 kg |

---

## 5. 编码规范与注释

### 5.1 Javadoc

所有包、公开类、接口、枚举、公开方法、参数和返回值均使用 Javadoc。示例：

```java
/**
 * 尝试拾取物品。超重时不会修改背包。
 *
 * @param item 物品
 * @return 拾取成功返回 {@code true}；超重返回 {@code false}
 */
public boolean take(Item item) {
    ...
}
```

### 5.2 命名与格式

- 类名使用大驼峰，方法和变量使用小驼峰；
- 常量使用全大写加下划线；
- 4 空格缩进，UTF-8 编码，LF 换行；
- 每行尽量不超过 120 字符；
- 使用 `final` 修饰不可变字段和不可变类；
- 对空值、负数、空字符串进行参数校验。

### 5.3 防御式编程

| 位置 | 校验 |
| --- | --- |
| `Item` | 名称/描述非空，重量非负且有限 |
| `Room` | 描述非空，出口方向和相邻房间非空 |
| `Player` | 姓名非空，负重上限为正，增量正数 |
| `Game` | 空方向、无出口、空物品名、超重、未携带物品 |
| `Parser` | 空行、EOF、多余单词 |

---

## 6. 测试

### 6.1 测试策略

采用三层测试：

1. **领域模型单元测试**：`Item`、`Room`、`Player`、`World`；
2. **命令交互测试**：通过 `GameHarness` 注入脚本输入，断言游戏状态和输出；
3. **端到端测试**：从 `Game.play()` 执行完整命令序列。

### 6.2 测试结果

| 指标 | 结果 |
| --- | --- |
| 测试类 | 8 |
| 测试辅助类 | 1（`GameHarness`） |
| 测试方法 | 55 |
| 通过 | 55 |
| 失败 | 0 |
| 跳过 | 0 |
| 通过率 | 100% |

测试输出：

```text
[         9 containers successful ]
[        55 tests successful      ]
[         0 tests failed          ]
```

### 6.3 关键测试用例

| 用例 | 预期 |
| --- | --- |
| 空行/未知命令 | 提示未知，不崩溃 |
| `go` 无参数 | 输出 `Go where?` |
| `go north`（起点无北出口） | 输出 `There is no door!` |
| 负重恰好 4.0 kg | 拾取成功 |
| 背包 3.0 kg 时拾取 8.0 kg 打印机 | 失败，打印机仍在房间 |
| 吃掉饼干后拾取打印机 | 成功，负重上限 14.0 kg |
| 起点连续 `back` | 输出提示，不抛异常 |
| 传送后 `back` | 回到实验室 |
| EOF | 游戏正常退出 |
| 完整脚本 | 探索、拾取、吃饼干、搬重物、丢弃、返回均正确 |

### 6.4 测试代码示例

```java
@Test
@DisplayName("超重物品无法拾取，且仍留在房间中")
void rejectsOverweightItem() {
    try (GameHarness harness = GameHarness.create()) {
        harness.execute(CommandWord.GO, "south");
        harness.execute(CommandWord.TAKE, "book");
        harness.execute(CommandWord.TAKE, "cookie");
        harness.execute(CommandWord.GO, "east");
        harness.execute(CommandWord.TAKE, "printer");

        assertContains("You cannot carry the printer", harness.output());
        assertNotNull(harness.game.getCurrentRoom().findItem("printer"));
        assertEquals(3.0, harness.game.getPlayer().getCurrentWeight(), 0.0001);
    }
}
```

---

## 7. PSP 过程数据

### 7.1 时间记录

| 阶段 | 计划（分钟） | 实际（分钟） | 偏差 |
| --- | ---: | ---: | ---: |
| 需求与设计 | 100 | 95 | -5 |
| 编码 | 210 | 210 | 0 |
| 测试 | 90 | 85 | -5 |
| 构建 | 20 | 15 | -5 |
| 文档 | 120 | 110 | -10 |
| 版本管理 | 20 | 15 | -5 |
| **合计** | **560** | **530** | **-30** |

详细记录见 `docs/PSP/time-log.csv`。实际时间整体略低于计划，主要原因是命令模式重构后
领域类职责清晰，测试编写比预期顺利。

### 7.2 缺陷记录

| 编号 | 阶段 | 描述 | 类型 | 修复 |
| --- | --- | --- | --- | --- |
| D-001 | 测试 | 欢迎测试误期望启动时输出帮助命令 | 测试缺陷 | 修改脚本，先执行 `help` |
| D-002 | 测试 | 传送测试期望 `a computing admin office` | 测试缺陷 | 改为实际描述 `the computing admin office` |
| D-003 | 设计 | `processCommand` 的 `if-else` 链 | 设计缺陷 | 引入命令处理器表 |
| D-004 | 设计 | `Room` 不能存放物品 | 设计缺陷 | 增加物品列表 |
| D-005 | 设计 | 缺少 `Player`，状态散落 | 设计缺陷 | 新增 `Player` 领域类 |

完整记录见 `docs/PSP/defect-log.csv`。

### 7.3 规模记录

| 产物 | 文件数 | 行数 |
| --- | ---: | ---: |
| 主程序 Java | 11 | 1031 |
| 测试 Java | 9 | 719 |
| 测试方法 | — | 55 |
| 设计/PSP 文档 | 6 | — |

### 7.4 过程改进

- 先把“命令解析”和“命令执行”分离，再增加新命令，减少了回归；
- 先写领域模型测试，再写交互测试，失败时能快速定位是模型还是输出问题；
- 用固定随机种子测试传送，避免偶发失败；
- 用 `GameHarness` 统一捕获输出，避免每个测试重复创建流。

---

## 8. Git 版本管理

### 8.1 分支与提交

开发采用简化的 GitHub Flow。核心功能在 `master` 上按“领域模型 → 命令层 → 游戏流程”
小步提交；最终文档审查使用 `docs/final-review` 分支，完成后通过 `--no-ff` 合并，
保留分支与合并痕迹：

```text
master
  ├── feat: 重构命令分发并实现五项游戏功能
  ├── test: 增加 55 个 JUnit 5 单元与集成测试
  ├── build: 配置 Maven 构建和 GitHub Actions
  ├── docs: 完成 UML、PSP 记录与实训报告
  └── docs/final-review ──┐
                          └── merge: 合并最终文档审查
```

提交信息采用 Conventional Commits：

```text
feat: 重构命令分发并实现五项游戏功能
test: 增加 55 个 JUnit 5 单元与集成测试
build: 配置 Maven 构建和 GitHub Actions
docs: 完成 UML、PSP 记录与实训报告
```

### 8.2 版本标签

| 标签 | 说明 |
| --- | --- |
| `v0.1.0` | 命令模式重构完成 |
| `v0.5.0` | 五项功能完成 |
| `v1.0.0` | 测试、CI、文档完成，课程最终版本 |

### 8.3 远程同步

- 个人 Fork：`https://github.com/kasak-11/world-of-zuul-1-template`
- 模板仓库仅用于 Fork，不在模板仓库直接开发；
- 每次完成一个可测试增量后执行 `git add`、`git commit`、`git push`；
- 在 GitHub Actions 页面确认最近一次构建通过。

---

## 9. 遇到的问题与解决

### 9.1 命令模式如何避免过度设计

最初考虑为每个命令建立独立类，但本项目命令逻辑较短，会产生大量只有一行调用的类。
最终采用“枚举 + 函数式接口 + `EnumMap`”：

- 保留了命令模式“查表分发、易扩展”的优点；
- 避免类爆炸；
- 如果后续命令逻辑变复杂，可以平滑地把 lambda 替换为独立类。

### 9.2 传送房间与返回栈的冲突

如果先传送再压栈，`back` 会回到传送房，玩家可能陷入“传送—返回—再传送”的循环。
解决方案是进入任何房间前先压入“进入前的房间”，再决定是否传送。这样 `back` 始终回到
玩家主动进入传送房之前的位置。

### 9.3 超重时状态一致性

最初容易写成“先从房间移除，再判断能否携带”，一旦超重，物品会凭空消失。
最终顺序是：

```text
findItem -> canCarry -> player.take -> room.removeItem
```

只有 `take` 成功后才移除房间物品，保证失败时世界状态不变。

### 9.4 测试输出的稳定性

直接使用 `System.out` 无法捕获输出，且传送随机性会导致测试不稳定。
解决方案：

- 构造函数注入 `PrintStream`；
- 用 `ByteArrayOutputStream` 捕获；
- 注入固定种子的 `Random`；
- 测试结束使用 try-with-resources 关闭流。

---

## 10. 总结与展望

本项目完成了课程要求的代码分析、Javadoc、功能扩充、单元测试、Git 版本管理和报告编写。
通过命令模式重构，`Game` 从“什么都做”的上帝类变成了流程控制器；通过引入 `Player`、
`Room`、`Item`、`World`，游戏世界有了清晰的领域模型；通过 55 个测试和 CI，后续修改可以
快速回归。

后续可以继续扩展：

- 增加 `save/load` 命令，把玩家位置、背包和房间物品序列化到 JSON；
- 增加更多物品和谜题，例如钥匙开门、食物恢复体力；
- 增加房间描述本地化；
- 使用 JaCoCo 统计覆盖率，设置覆盖率门槛；
- 将命令处理器拆分为独立类，进一步演示多态；
- 在软件工程实践二中迁移为团队协作项目，练习 Pull Request 评审和持续集成。

---

## 附录 A：运行方式

```bash
mvn clean test
mvn package
java -jar target/world-of-zuul-2.0.0.jar
```

## 附录 B：示例游戏过程

```text
> go south
You are in a computing lab.
Exits: north east up
Items: book (2.5 kg), cookie (0.5 kg)

> take book
You take the book (2.5 kg).

> take cookie
You take the cookie (0.5 kg).

> eat cookie
You eat the magic cookie. Your carrying capacity increases to 14.0 kg.

> go east
You are in the computing admin office.
Exits: west
Items: printer (8.0 kg)

> take printer
You take the printer (8.0 kg).

> items
In this room:
  (nothing)
Room total: 0.0 kg

You are carrying:
  book (2.5 kg): a thick programming book
  printer (8.0 kg): an old office printer
Carried: 10.5 / 14.0 kg
```

## 附录 C：主要文件

| 文件 | 说明 |
| --- | --- |
| `src/main/java/.../Game.java` | 游戏控制器与五项功能 |
| `src/main/java/.../CommandWord.java` | 命令枚举 |
| `src/main/java/.../CommandHandler.java` | 函数式命令处理器 |
| `src/main/java/.../Player.java` | 玩家、背包、负重 |
| `src/main/java/.../Room.java` | 房间、出口、物品、传送标记 |
| `src/main/java/.../World.java` | 地图与物品初始化 |
| `src/test/java/.../GameTest.java` | 游戏交互测试 |
| `docs/design/architecture.md` | 详细架构与 UML |
| `docs/PSP/` | PSP 计划、时间、缺陷、规模、测试记录 |
