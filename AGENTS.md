# ai-interview-river Agent Rules

## 项目身份

- 这是 River 的后端学习项目，项目所有者、作者是 **River**。
- 目标项目统一使用 `River` / `river` 命名；技术标识用 `river`，面向人的署名用 `River`。
- 当前 Java 包名是 `interview.river`，应用名是 `ai-interview-river`，项目名是 `ai-interview-river`。
- `interview-guide` 是只读参考项目。不要把它的项目名、包名、配置默认值、旧品牌注释或作者信息带进 River 项目。

## 命名规则

- River 自己的源码、资源、配置、文档、示例、容器和数据库标识中，不使用 `guide` 作为项目名、品牌名、包名、类名、方法名、字段名、表名、桶名、容器名或默认值。
- 从参考项目搬代码时，必须同步改包名和 `import`：`interview.guide.*` → `interview.river.*`，并清理旧的平台名称和注释。
- 仅为标明参考来源而在学习记录、文件路径、出处链接或许可证说明中出现 `interview-guide` 是允许的；不要把这些来源字符串当成运行时标识。
- 新写的作者信息使用 `River`，不要写成 `viewer`。不要给直接复制的代码伪造作者，也不要删除许可证和版权声明。

## 学习记录和文档

- 阶段学习内容持续维护在 `docs/learning/01-stage1-migration-checklist.md` 这一份文档中，不每个阶段新建文档。
- 敏感数据审计和运行参数记录维护在 `docs/learning/security.md`。
- 没有明确要求时，不新增第三份学习文档。
- `docs/learning/` 已被 `.gitignore` 忽略，只保存在本地。

## 提交和敏感信息

- 真实数据库密码、API Key、Token 只放在本地 `.env` 或运行环境中，不写入公共配置，不提交。
- `.env.example` 只能放占位符；`.env`、`.env.*`、本地 profile 配置和 `docs/learning/` 保持被忽略。
- 在完成改动前检查 `git status`，确认没有把本机敏感文件加到待提交列表。
