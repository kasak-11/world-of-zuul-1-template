# 变更记录

本文件记录课程项目的阶段性版本，与 Git 标签对应。

## v1.0.0 - 2026-12-08

### 新增

- 命令模式重构：`CommandWord` 枚举、`CommandHandler` 函数式接口、`EnumMap` 分发；
- 房间物品：`Item`、`Room` 物品列表、`look` 命令；
- 玩家系统：`Player` 背包、负重上限、`take` / `drop` / `items` 命令；
- 返回栈：`back` 命令，支持逐层回退；
- 传送房间：进入后随机传送，`back` 可回到进入前位置；
- 魔法饼干：`eat cookie` 增加 10 kg 负重上限；
- 55 个 JUnit 5 单元与集成测试；
- Maven 构建与 GitHub Actions 持续集成；
- 架构设计、UML 类图、PSP 记录与课程报告。

### 变更

- 源码目录迁移到 Maven 标准布局 `src/main/java`；
- 移除模板中过时的 super-linter 工作流，改为构建与测试工作流；
- 原 `Game` 中的 if-else 分发改为主控制器 + 处理器注册表。

### 修复

- 超重拾取时物品不会被错误地从房间移除；
- 输入流结束时游戏不会陷入死循环；
- 起点执行 `back` 时给出友好提示而不是异常。

## v0.5.0 - 2026-12-08

### 新增

- 领域模型 `World`、`Room`、`Item`、`Player`；
- 五项核心功能与测试辅助工具 `GameHarness`。

## v0.1.0 - 2026-12-08

### 新增

- 模板工程导入与 Maven 目录结构；
- 命令枚举与处理器接口；
- 原始 `go` / `help` / `quit` 行为的回归测试。

[返回 README](../README.md)
