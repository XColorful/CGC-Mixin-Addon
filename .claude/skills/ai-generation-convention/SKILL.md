---
name: ai-generation-convention
description: 涉及 CGC Mixin Addon 仓库的任何修改都必须先阅读的规范：AI 生成代码标记与汇报、core/平台模块边界、复用 CGC 基础设施、Mixin 目录约定、审核反馈响应、提交署名
---

## 目的

- 本模组基本全部由 AI 生成，通过标记追踪代码的审查状态
- 让任务的更新内容、测试方式与待审查代码规模可追踪
- 用户审核与 Agent 修改的迭代协作

## 背景

- README 已说明项目代码有相当一部分由 AI 生成，本仓库代码统一视为 AI 生成，人工预计不编写代码
- 缺少标记时，维护者难以区分哪些代码经过人工审查、哪些代码不能作为稳定 API 或标准示范
- 用户提出审核意见后，Agent 执行修改流程

## AI 标记与审查

- 保留 `PureAiGenerated` 与 `NeedHumanReview` 两个注解
- `PureAiGenerated` 标记 AI 生成的代码，`NeedHumanReview` 标记其中待人工审查的部分
- 审核意见可通过 `NeedHumanReview#todo`（需要执行修改的内容）、`NeedHumanReview#comments`（注释说明）与 `PureAiGenerated#comments`（注释说明）标注
- 审查进度通过移除标记体现：移除 `NeedHumanReview` 仅表示维护者审查过代码，移除 `PureAiGenerated` 表示维护者已完全浏览并认可其设计实现
- 包含 `PureAiGenerated` 的代码默认不作为稳定 API 与标准示范，同构模仿其生成的代码仍需继续添加标记
- 具体标记规则以 `dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated` 与 `dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview` 注解文档为准

## 模块边界与平台隔离

- `core` 模块只放跨平台逻辑、CGC API 与 Minecraft 原版 API 调用，**禁止平台侧 import**（Forge：`net.minecraftforge.*`；NeoForge：`net.neoforged.*`；以及其他加载器/运行时专属 API）
- 配置注册、事件订阅、网络通道、KeyMapping、Capability/`IItemHandler`、加载器入口等平台相关实现放到平台侧适配包：
  - Forge 通用：`forge-compat/src/main/java/dev/xcolorful/cgcmixin/addon/forge/`
  - Forge 客户端：`forge-compat/src/main/java/dev/xcolorful/cgcmixin/addon/forgeclient/`
- 平台能力通过接口/适配器暴露给 `core`，不把平台类型泄漏到 `core` 的字段、方法签名或公开 API
- 新增平台 API 用法时按项目规则报告，由用户决定是否需要兼容封装

## 基础设施复用

- 基础设施优先复用 CGC 已有抽象与入口，不要在 Addon 内平行重造：
  - 网络：新增消息实现 CGC `IMessage<T>`，注册与发送复用 CGC `INetworkAdapter` / `NetworkHandler` / `SendUtils` 等通道；不要自建 `SimpleChannel`、`NetworkRegistry`、独立协议号或平行网络注册表
  - 配置：优先复用 CGC `IModConfigSpecBuilder` / `IModConfigSpec` 或现有配置入口，再考虑平台层实现
  - 其他：模组加载检测、事件/注册、兼容访问等先查 CGC 公开 API 与兼容封装
- 只有 CGC 没有等价能力时才在平台层实现适配器；若 CGC 抽象缺失或与需求冲突，先记录并询问，不要自行在 core 或 Addon 内另建一套基础设施

## Mixin 目录约定

- Forge 侧 Mixin 类必须放在平台侧包内：
  - 通用 Mixin：`forge-compat/src/main/java/dev/xcolorful/cgcmixin/addon/forge/mixin/`
  - 客户端 Mixin：`forge-compat/src/main/java/dev/xcolorful/cgcmixin/addon/forgeclient/mixin/`
- 不要把 Mixin 放在 `core` 模块，也不要放在 `dev.xcolorful.cgcmixin.addon.mixin` / `dev.xcolorful.cgcmixin.addon.client.mixin` 等裸包路径
- Mixin 配置（`*.mixins.json`）归平台模块管理，`package` 与上述目录对应（`dev.xcolorful.cgcmixin.addon.forge.mixin` / `dev.xcolorful.cgcmixin.addon.forgeclient.mixin`）
- Mixin 内只保留注入与转发，业务逻辑放在 `core`，通过参数或接口调用

## 工作规范

生成或修改代码时：
- 新增类型或方法添加 `PureAiGenerated`，并配套添加 `NeedHumanReview`；对已有代码的修补遵循注解内的标记规则
- 所有代码均按 AI 生成处理，统一添加 AI 标记
- 开工前按需加载项目既有 convention skill/文档
- 提交前自查：core 是否引入平台 import、是否重复造 CGC 已有基础设施、平台 Mixin 目录与配置 package 是否正确

任务完成后：
- 说明更新内容
- 说明测试方式（未做运行时验证需明确说明）
- 说明本次新增 `PureAiGenerated` 与 `NeedHumanReview` 数量
- 逐项汇报 TODO/需求状态与未完成/暂缓项

用户提出审核意见后：
- 阅读用户最近的 `review:` 提交与代码中的 `NeedHumanReview#todo` / `comments` / `PureAiGenerated#comments` 标注
- 按 `todo` 逐项执行修改，参考 `comments` 说明
- 说明本次修改内容与测试方式

提交时：
- 本仓库的所有提交都添加 `Co-Authored-By` 尾注，署名统一写 `Claude Code`，不使用具体 Claude 模型名（如 `Claude Sonnet`、`Claude Opus`）
