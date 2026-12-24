# 分支处理记录：fix/mixin-config-audit

> 本文件保存 `fix/mixin-config-audit` 分支的审计结论、处理内容与验证结果。
> 测试主清单仍见根目录 [TESTING.md](../../TESTING.md)；本分支未新增游戏内测试项。

## 基本信息

- 分支：`fix/mixin-config-audit`（基于 `core1.20.1` 最新 `bd47a88 docs: clarify agent commit rule in ai-generation skill`）
- PR：https://github.com/XColorful/CGC-Mixin-Addon/pull/2（已合并）
- 基线：`core1.20.1`（`bd47a88`）；CGC 参考 `core1.20.1`（`f0991ebbb`）；同类修复参考 `CGC-Mixin-Mesh` 的 `fix/mixin-config-audit`（`8f5e76c`）
- 范围：Mixin 放置与 Mixin 配置审计修复、`TODO.md` 只读核对
- 运行时验证：**未执行**（仅编译与 jar 内容校验）

## 仓库结构与 Mixin 清单审计

- 本仓库分为 `core` 与 `forge-compat` 两个模块；通用/客户端代码位于 `core`，Forge 入口与适配位于 `forge-compat`。
- 审计前共有 21 个 `@Mixin` 类，全部位于 `forge-compat`：
  - 通用 Mixin 8 个：`forge/.../forge/mixin/{ammo,refit,shooter}`（`DefaultGunActionMixin`、`DefaultGunAttackMixin`、`DefaultGunFireMixin`、`RefitInstallMessageMixin`、`RefitUnloadMessageMixin`、`LivingShooterDrawMixin`、`LivingShooterShootMixin`、`LivingShooterShootReloadMixin`）。
  - 客户端 Mixin 13 个：`forge-compat/.../forgeclient/mixin/{ammo,gui,gui/tooltip,renderer,shooter}`（`GunHudBuilderMixin`、`LocalShooterShootAmmoMixin`、`AbstractContainerScreenMixin`、`CreativeModeInventoryScreenMixin`、`GunRefitScreenLiberateMixin`、`InventoryScreenMixin`、`ClientAttachmentTooltipMixin`、`AnimateGeoItemRendererMixin`、`GunItemRendererMixin`、`LocalShooterDrawMixin`、`LocalShooterShootMeleeMixin`、`LocalShooterShootMixin`、`LocalShooterShootReloadMixin`）。
- 全部 21 个 Mixin 均**没有** `net.minecraftforge.*` import，不使用 Forge 事件、`Dist`/`OnlyIn`、Capability 或其他 Forge 扩展接口；目标类均为 CGC `core` 模块中的类（`customgun.core.*`、`customgun.client.*` 在 CGC 中位于 `core` 模块）或 Minecraft 原版类；引用的 Addon 类也全部位于本仓库 `core` 模块（`addon.core.*`、`addon.client.*`）。按 CGC 与 Mesh 的放置规则，它们全部属于 Forge 无关的通用/客户端 Mixin，应放在 `core` 侧。
- 其余核对正常：
  - `cgcmaddon.mixins.json` 的 8 个 `mixins` 条目与 8 个通用 Mixin 文件一一对应；`cgcmaddonclient.mixins.json` 的 13 个 `client` 条目与 13 个客户端 Mixin 文件一一对应；无遗漏、无重复、无 `server` 条目；
  - 两份配置的 `minVersion`（0.8）、`compatibilityLevel`（`JAVA_17`）、`refmap`（`cgcmaddon.refmap.json`）、`injectors.defaultRequire`（1）齐全；
  - `forge-compat/build.gradle` 已启用 Mixin Gradle 插件并 `add sourceSets.main, "cgcmaddon.refmap.json"`，`annotationProcessor` 使用 `org.spongepowered:mixin:0.8.5:processor`；`sourceSets.main.java.srcDirs` 合并 `core` 源码，`ProcessResources` 与 `jar` 均汇总 `core` 的资源/输出；`core/build.gradle` 不配置 Mixin 注解处理器，与 CGC 一致；
  - 目标为 CGC 类的 Mixin 均标注 `remap = false`；仅 3 个以原版类为目标的客户端 Mixin 需要 refmap，编译后映射正常生成。

## 审计发现的问题

1. **21 个 Mixin 全部放在 `forge-compat` 的 `forge` / `forgeclient` 包下，但均不依赖 Forge。**
   `forge-compat/src/main/java/dev/xcolorful/cgcmixin/addon/forge/mixin/`（8 个）与 `forge-compat/src/main/java/dev/xcolorful/cgcmixin/addon/forgeclient/mixin/`（13 个）中的 Mixin 只使用 Minecraft / CGC / Addon core 与 Mixin API；按放置规则属于 `core` 侧通用与客户端 Mixin。
2. **`core` 资源中的两份 Mixin 配置 `package` 指向 `forge-compat` 包。**
   `core/src/main/resources/cgcmaddon.mixins.json` 原 `package` 为 `dev.xcolorful.cgcmixin.addon.forge.mixin`，`core/src/main/resources/cgcmaddonclient.mixins.json` 原 `package` 为 `dev.xcolorful.cgcmixin.addon.forgeclient.mixin`；两份配置位于 `core` 资源中，却引用 `forge-compat` 中的类，`core` 侧没有对应的通用/客户端 Mixin 包。
3. **`forge-compat` 缺少自己的 Mixin 配置。**
   `forge-compat/src/main/resources/` 下没有 `cgcmaddonforge.mixins.json` / `cgcmaddonforgeclient.mixins.json`；`gradle.properties` 没有 `mixin_config_file_forge`；`forge-compat/build.gradle` 的 manifest `MixinConfigs` 只写 `mixin_config_file`。

## 修改内容

- 将 8 个通用 Mixin 从 `forge-compat/src/main/java/dev/xcolorful/cgcmixin/addon/forge/mixin/` 迁移到 `core/src/main/java/dev/xcolorful/cgcmixin/addon/core/mixin/`，package 改为 `dev.xcolorful.cgcmixin.addon.core.mixin`（保留 `ammo` / `refit` / `shooter` 子包）。
- 将 13 个客户端 Mixin 从 `forge-compat/src/main/java/dev/xcolorful/cgcmixin/addon/forgeclient/mixin/` 迁移到 `core/src/main/java/dev/xcolorful/cgcmixin/addon/client/mixin/`，package 改为 `dev.xcolorful.cgcmixin.addon.client.mixin`（保留 `ammo` / `gui` / `gui.tooltip` / `renderer` / `shooter` 子包）。
- 保留原有 `@PureAiGenerated` 与 `@NeedHumanReview` 标记，未改动任何方法实现，未新增类型或方法。
- `core/src/main/resources/cgcmaddon.mixins.json`：`package` 改为 `dev.xcolorful.cgcmixin.addon.core.mixin`；条目顺序与内容不变。
- `core/src/main/resources/cgcmaddonclient.mixins.json`：`package` 改为 `dev.xcolorful.cgcmixin.addon.client.mixin`；条目顺序与内容不变。
- 新增 `forge-compat/src/main/resources/cgcmaddonforge.mixins.json`（`package: dev.xcolorful.cgcmixin.addon.forge.mixin`，`mixins: []`，作为后续 Forge 通用 Mixin 的配置入口）。
- 新增 `forge-compat/src/main/resources/cgcmaddonforgeclient.mixins.json`（`package: dev.xcolorful.cgcmixin.addon.forgeclient.mixin`，`client: []`，作为后续 Forge 客户端 Mixin 的配置入口）。
- `gradle.properties`：新增 `mixin_config_file_forge=cgcmaddonforge.mixins.json,cgcmaddonforgeclient.mixins.json`。
- `forge-compat/build.gradle`：jar manifest `MixinConfigs` 改为 `mixin_config_file + "," + mixin_config_file_forge`，与 CGC 对齐。

## 验证结果

- 先执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :core:clean :forge-compat:clean --offline`：退出码 0，`BUILD SUCCESSFUL in 25s`，避免迁移后残留旧构建产物。
- 执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :core:compileJava :forge-compat:compileJava :forge-compat:reobfJar --offline`：退出码 0，`BUILD SUCCESSFUL in 1m 14s`，12 个 task 全部执行并通过；Mixin 注解处理器生成 `cgcmaddon.refmap.json`。
- 检查 `forge-compat/build/libs/cgcmaddon-0.0.0-forge-1.20.1.jar`：
  - `META-INF/MANIFEST.MF` 的 `MixinConfigs` 包含四个配置：`cgcmaddon.mixins.json`、`cgcmaddonclient.mixins.json`、`cgcmaddonforge.mixins.json`、`cgcmaddonforgeclient.mixins.json`（manifest 按规范折行）；
  - jar 根目录包含四份 mixin json 与 `cgcmaddon.refmap.json`；refmap 为 3 个原版目标类（`InventoryScreenMixin`、`CreativeModeInventoryScreenMixin`、`AbstractContainerScreenMixin`）生成 searge 映射，其余 `remap = false` 的 CGC 目标类映射为空；
  - 8 个通用 Mixin 类位于 `dev/xcolorful/cgcmixin/addon/core/mixin/`，13 个客户端 Mixin 类位于 `dev/xcolorful/cgcmixin/addon/client/mixin/`；`dev/xcolorful/cgcmixin/addon/forge/mixin/` 与 `dev/xcolorful/cgcmixin/addon/forgeclient/mixin/` 无任何 class 残留；jar 内无重复条目；
  - 所有源码 package 声明与目录路径一致，class 输出路径与两份 core mixin 配置的 `package` + 条目一致。
- `core/build/libs/cgcmaddon-0.0.0-core.jar` 也包含迁移后的全部 21 个 Mixin 类与更新后的 `cgcmaddon.mixins.json` / `cgcmaddonclient.mixins.json`。

## 未验证项与后续注意

- 未启动游戏/专用服务端验证 Mixin 在 Forge 运行时实际应用、客户端专用加载与功能行为；`TESTING.md` 中所有手动项仍未执行。
- `cgcmaddonforge.mixins.json` / `cgcmaddonforgeclient.mixins.json` 当前为空数组占位；后续新增引用 Forge 的 Mixin 时必须放入 `forge-compat/.../forge` 或 `forgeclient` 并登记到对应配置，不要放回 `core`。
- 约定文档冲突（未在本次范围内改动，需人工确认）：`.claude/skills/ai-generation-convention/SKILL.md` 仍把 Mixin 列入 `forge` / `forgeclient` 平台包，`docs/branches/feat-todo-batch.md` 记录了上一轮人工要求将所有 Mixin 整理到平台包的结论；本次按 CGC 与 Mesh 修复方式将 Forge 无关 Mixin 归入 `core`，建议后续同步更新该约定描述，明确“仅引用平台 API 的 Mixin 放 `forge`/`forgeclient`，其余放 `core`/`client`”。
- `TODO.md` 只读核对结论：所有标记 `✅ 已完成` 的功能（F09–F11、F13–F16、F18–F20、F22–F24）均有对应实现文件；`❌ 阻塞` / `❌ 不适用` 项状态合理；无遗留 `⚠️ 待办` 可做项。旁支发现：`README.md` 英文段落仍写基于 `TaCZ addon 1.1.8`，中文段落与 `TODO.md` 为 `1.2.0-hotfix2`，属文档陈旧但不影响功能，未在本次修改。
