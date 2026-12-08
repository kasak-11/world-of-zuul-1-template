# World of Zuul

软件工程实践一（2026 秋季）个人项目。本仓库在课程模板
[world-of-zuul-1-template](https://github.com/wutaise/world-of-zuul-1-template) 的基础上，
完成了命令模式重构、物品与背包、返回栈、传送房间、魔法饼干等五项功能扩充，并补充了
Javadoc、单元测试、持续集成和 PSP 过程记录。

- 作者：胡奕（学号 1024005219）
- 课程：软件工程实践 1（2026 秋季）
- 版本：v2.0.0
- 详细报告：[REPORT.md](REPORT.md)

## 功能概览

| 功能 | 说明 |
| --- | --- |
| 命令模式 | `EnumMap<CommandWord, CommandHandler>` 替代 `if-else` 长链，新增命令只需注册处理器 |
| 房间物品 | 每个房间可以存放任意数量物品，`look` 查看描述、出口和物品 |
| 玩家与负重 | `Player` 保存当前位置、背包和负重上限；`take` / `drop` / `items` 管理物品 |
| 逐层返回 | `back` 使用栈保存走过的房间，可逐层退回起点 |
| 传送房间 | 实验室楼上有一间传送房，进入后被随机传送到地图中的其他房间 |
| 魔法饼干 | 实验室中的 `cookie` 可通过 `eat cookie` 食用，负重上限增加 10 kg |

## 命令

| 命令 | 示例 | 作用 |
| --- | --- | --- |
| `go` | `go east` | 沿出口移动 |
| `look` | `look` | 查看当前房间、出口和物品 |
| `back` | `back` | 返回上一个房间，可连续使用 |
| `take` | `take cookie` | 拾取房间中的物品，超重会失败 |
| `drop` | `drop cookie` / `drop all` | 丢弃一件或全部物品 |
| `items` | `items` | 查看房间和背包中的物品及总重量 |
| `eat` | `eat cookie` | 吃掉魔法饼干，增加负重 |
| `help` | `help` | 查看帮助和命令列表 |
| `quit` | `quit` | 退出游戏 |

## 构建与运行

要求：JDK 17、Maven 3.9+。

```bash
mvn clean test
mvn package
java -jar target/world-of-zuul-2.0.0.jar
```

也可以在 IntelliJ IDEA 中直接运行
`src/main/java/cn/edu/whut/sept/zuul/Main.java`。

## 测试

测试使用 JUnit 5，共 55 个测试，覆盖命令解析、领域模型、负重边界、返回栈、
传送逻辑和端到端游戏脚本。

```bash
mvn test
```

GitHub Actions 会在每次 push 和 pull request 时执行 `mvn clean verify`，
工作流定义见 [.github/workflows/build.yml](.github/workflows/build.yml)。

## 目录结构

```text
.
├── src/main/java/cn/edu/whut/sept/zuul/   # 游戏源代码
├── src/test/java/cn/edu/whut/sept/zuul/   # JUnit 5 测试
├── docs/
│   ├── design/                            # 架构与 UML 说明
│   └── PSP/                               # PSP 计划、时间、缺陷、规模与测试记录
├── .github/workflows/build.yml            # GitHub Actions 持续集成
├── REPORT.md                              # 课程实训报告
└── pom.xml                                # Maven 构建配置
```

## 设计说明

原模板把房间创建、命令分发和输入输出都集中在 `Game` 中，且只支持 `go/help/quit`。
重构后主要类职责如下：

- `Game`：组装对象、维护主循环、实现游戏规则；
- `Parser` / `CommandWords` / `CommandWord` / `Command`：输入解析与命令值对象；
- `CommandHandler`：命令处理器接口，配合 `EnumMap` 实现可扩展分发；
- `World` / `Room` / `Item`：地图、房间与物品；
- `Player`：位置、背包和负重；
- `Main`：程序入口。

完整的 UML 类图、时序说明和设计决策见 [docs/design/architecture.md](docs/design/architecture.md)。

## 编码规范

- 所有包、公开类、接口、枚举、公开方法、参数和返回值均使用 Javadoc 注释；
- 使用 4 空格缩进、UTF-8 编码、LF 换行；
- 领域类尽量设计为不可变对象（`Item`、`Command`）或封装良好的可变对象（`Player`、`Room`）；
- 通过构造参数注入 `Scanner`、`PrintStream` 和 `Random`，保证可测试性；
- 测试命名采用“行为 + 预期”的描述方式，并使用 `@DisplayName` 标注中文场景。

## PSP 与过程记录

- [PSP 计划](docs/PSP/plan.md)
- [时间记录](docs/PSP/time-log.csv)
- [缺陷记录](docs/PSP/defect-log.csv)
- [规模记录](docs/PSP/size-log.csv)
- [测试报告](docs/PSP/test-report.md)
- [Git 工作流](docs/git-workflow.md)

## 学术诚信

本项目按照课程要求由个人独立完成。模板来源、参考文档和外部工具均在报告与提交说明中注明；
所有功能实现、测试与文档均可在 Git 提交历史中追溯。
