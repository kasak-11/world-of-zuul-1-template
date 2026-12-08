# Git 工作流与提交规范

## 1. 分支模型

本项目为个人项目，采用简化的 GitHub Flow：

- `master`：稳定分支，始终保持可构建、测试通过；
- `feature/*`：功能分支，完成后合并回 `master`；
- `docs/*`：文档分支，可与功能开发并行。

示例：

```bash
git switch -c feature/player-inventory
# 开发、测试
git add .
git commit -m "feat: 增加玩家背包和负重限制"
git switch master
git merge --no-ff feature/player-inventory
git push origin master
```

## 2. 提交信息规范

采用 Conventional Commits 风格：

| 前缀 | 用途 | 示例 |
| --- | --- | --- |
| `feat` | 新功能 | `feat: 增加 back 命令和返回栈` |
| `fix` | 缺陷修复 | `fix: 修复超重时物品仍被移除的问题` |
| `refactor` | 不改变行为的重构 | `refactor: 用命令处理器替换 if-else 分发` |
| `test` | 测试 | `test: 增加负重边界测试` |
| `docs` | 文档 | `docs: 完成 UML 类图和实训报告` |
| `build` | 构建/依赖 | `build: 配置 Maven 和 GitHub Actions` |
| `chore` | 杂项 | `chore: 更新 .gitignore` |

提交信息使用祈使句，首行不超过 50 个字符；正文说明“为什么改”和“影响范围”。

## 3. 每日工作流

```bash
git pull --rebase origin master
git switch -c feature/xxx
# 小步开发，至少完成一个可测试的增量
mvn test
git add <相关文件>
git commit -m "feat: ..."
git push -u origin feature/xxx
# 在 GitHub 发起 Pull Request，自我审查后合并
```

## 4. 版本标签

| 标签 | 含义 |
| --- | --- |
| `v0.1.0` | 完成命令模式重构，原有功能不回归 |
| `v0.5.0` | 完成物品、背包、返回、传送、饼干 |
| `v1.0.0` | 完成测试、CI、文档，提交课程成果 |

```bash
git tag -a v1.0.0 -m "软件工程实践一：最终提交"
git push origin v1.0.0
```

## 5. 过程痕迹检查清单

- [ ] 提交历史按功能拆分，而不是一次性提交全部代码；
- [ ] 每个提交信息能说明改动目的；
- [ ] 至少使用过一个功能分支并合并；
- [ ] 至少有一个带注释的版本标签；
- [ ] README、REPORT、PSP 文档与代码同步更新；
- [ ] GitHub Actions 最近一次运行通过；
- [ ] 远程仓库地址已登记到课程腾讯文档。

## 6. 远程仓库

个人 Fork 地址格式：

```text
https://github.com/<GitHub 用户名>/world-of-zuul-1-template
```

请勿向模板仓库 `wutaise/world-of-zuul-1-template` 直接推送。
