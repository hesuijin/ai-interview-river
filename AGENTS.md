# ai-interview-river Agent Rules

## 项目身份

- 这是 River 的后端学习项目，项目所有者、作者是 **River**。
- 目标项目统一使用 `River` / `river` 命名；技术标识用 `river`，面向人的署名用 `River`。
- 当前 Java 包名是 `interview.river`，应用名是 `ai-interview-river`，项目名是 `ai-interview-river`。

## 命名和注释

- 源码、资源、配置、文档、示例、容器和数据库标识统一使用 `River` / `river`，不沿用其他项目的名称或旧品牌。
- 新增或修改的 Java 类在类注释中标注 `@author River`。
- 代码注释只说明当前代码的用途、约束或原因。
- 保留依法必须保留的第三方许可证和版权声明。

## 学习记录和文档

- 阶段学习内容持续维护在 `docs/learning/01-stage1-migration-checklist.md` 这一份文档中，不每个阶段新建文档。
- 敏感数据审计和运行参数记录维护在 `docs/learning/security.md`。
- 没有明确要求时，不新增第三份学习文档。
- `docs/learning/` 已被 `.gitignore` 忽略，只保存在本地。

## 提交和敏感信息

- 真实数据库密码、API Key、Token 只放在本地 `.env` 或运行环境中，不写入公共配置，不提交。
- `.env.example` 只能放占位符；`.env`、`.env.*`、本地 profile 配置和 `docs/learning/` 保持被忽略。
- 在完成改动前检查 `git status`，确认没有把本机敏感文件加到待提交列表。
