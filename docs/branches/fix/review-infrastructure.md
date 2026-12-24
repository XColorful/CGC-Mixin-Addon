# 分支处理记录：fix/review-infrastructure

> 本文件保存 `fix/review-infrastructure` 分支对 review 提交 `4b9d317` 中 24 项 `@NeedHumanReview(todo = ...)` 的处理结果、验证情况与未验证项。
> 游戏内手动测试主清单见根目录 [TESTING.md](../../../TESTING.md)。

## 基本信息

- 分支：`fix/review-infrastructure`
- PR：https://github.com/XColorful/CGC-Mixin-Addon/pull/3（待审查）
- 基线：`core1.20.1`（`4b9d317 review: Inspect cross-version infrastructure usage`）
- 参考：`D:\Github\CGC-Tactical-Addon`、`D:\Github\Custom-Gun-Continued`（`core1.20.1`）、`.claude/skills/ai-generation-convention/SKILL.md`、CGC `resource-location-usage-convention`
- 范围：24 项 review todo、同类全局问题清理、基础设施收口
- 构建验证：`JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`，退出码 `0`，输出 `BUILD SUCCESSFUL`
- 运行时验证：**未执行**（仅编译、reobf 与静态检查）

## 24 项 review todo 处理结果

| # | 位置 | 处理结果 |
| --- | --- | --- |
| 1 | `CgcmAddon` | 已修：补充 `MOD_ID_OLD1 = "taczaddon"`；主类 `init` 对齐 Tactical/CGC 结构，接收 `McSide` 与 `INetworkAdapter`，初始化 `NetworkHandler`、配置与 `CoreEventHandlers`。 |
| 2 | `ClientSyncedConfigEvents` | 已修：core 仅保留纯逻辑静态方法；新增 `forgeclient/init/ForgeClientModEvent` 在 Forge `ClientPlayerNetworkEvent.LoggingOut` 上调用，core 不再含 Forge 注解。 |
| 3 | `AttachmentTooltipDiffService` | 已修：新增 `core.api.text.tooltip.AttachmentTooltipTag`，全部引用 CGC `GunModifierTypeTag` 常量；语言键改为 `weight_modifier`、`armor_ignore_percent`；同时把 `OptionalDouble` 改为 `@Nullable Double`。 |
| 4 | `GunSwitchInput` | 已修：`storedGunIds` 改 `storedGunLocations`，删除 `Optional` 用 `@Nullable`；`MeleeGunService` 的 `gunId` 同步改为直接比较 `gunLocation`；全仓 `gunStack`/`candidateStack`/`ammoBoxStack`/`gunId` 清理完成。 |
| 5 | `KeyBindings` | 已修：删除旧 Forge `KeyBindings`；新增 `CustomInputKey`/`CustomInputCategory`、`SwitchGunKey extends InputKey implements IEventHandler`、`ClientKeyMappingRegistry` 与 `forgeclient/init/ForgeClientKeyMappingRegistry`，结构与 Tactical Addon 一致；语言键为 `key.category.cgcmaddon.player`、`key.cgcmaddon.switch_gun`。 |
| 6 | `InventoryScreenMixin` | 已修：新增 addon `core.util.SendUtils`（仿 Tactical），`InventoryScreenMixin` 与 `CreativeModeInventoryScreenMixin` 改用它发送 `AmmoBoxCollectPacket`。 |
| 7 | `AddonDebugCommand` | 已修：改用 CGC `CommandArgument`/`CommandLevel`，新增 `CommandArg` 集中参数名与权限判断；`ServerCommand`/`ClientCommand` 与 `CommandRegistry`/`ClientCommandRegistry` 对齐 CGC 结构。 |
| 8 | `CuriosCompatInner` | 已修：core 删除 Forge/Curios import；`CuriosCompat` 改为 backend 接口，新增 `forge/compat/curios/ForgeCuriosCompatBackend` 与 `ForgeCuriosCompatInner`（链接 Curios API），通过 `ForgeItemHandlerCapability` 适配为 `IInventoryCapability`。 |
| 9 | `CgcmConfig` | 已修：改用 CGC `CustomGun.getModConfigSpecBuilder()` 与 `IModConfigSpec`；配置路径/注释集中到 `core.api.config.ModConfigTag`、`ClientModConfigTag`；`CgcmClientConfig` 同步改造，移除了 Forge `registerConfig` 调用。 |
| 10 | `ServerConfigSyncEvents` | 已修：core 类改为纯逻辑 `onLoadingConfig/onReloadingConfig(ModConfigType)`；新增 `forge/init/ForgeModConfigEvent` 监听 `ModConfigEvent.Loading/Reloading`，按 CGC 模式校验 `modId` 并用 `ModConfigTypeHelper.convert` 转发。 |
| 11 | `SophisticatedBackpackSyncEvents` | 已修：改为 `IEventHandler` 并通过 `CoreEventHandlers` 注册到 `SERVER_PLAYER_TICK_EVENT`；登出清理改由 `forge/init/ForgeServerEvent` 调用；发送改用 addon `SendUtils`。 |
| 12 | `ExternalAmmoService` | 已修：全仓 `LogUtils.getLogger()` 清理，日志统一走 `CgcmAddon.LOGGER`；仅主类 `CgcmAddon` 保留 logger 创建。 |
| 13 | `ItemRelationHelper` | 已修：所有 `IGunGetter`/`IAmmoBoxGetter`/`IAttachmentGetter`/`IAmmoGetter.fromItemStack` 结果均加 `@Nullable`；`ItemRelationHelper` 的 `gunStack`/`candidateStack`/`ammoBoxStack` 改名 `gunItem`/`candidateItem`/`ammoBoxItem`，并同步 `AmmoBoxCollectService`、`ShootWhileReloadService` 等同类命名。 |
| 14 | `LiberateAttachmentService` | 已修：局部 `ResourceLocation` 统一用 `var`，参数/变量统一 `location` 后缀，`installFromId` 参数改 `attachmentLocation`，补 `@Nullable`。 |
| 15 | `RefitExternalCandidate` | 已修：record 组件改为 `displayAttachmentItem`、`attachmentLocation`；同步 `RefitExternalSourceService`、`ClientRefitExternalState`、`GunRefitScreenLiberateMixin`、`RefitSourceSnapshotPacket` 等全部调用方。 |
| 16 | `RefitExternalSourceService` | 已修：移除全部 Forge `IItemHandler`/`InvWrapper`/`ForgeCapabilities` import，改为 `IInventoryCapability`；新增 core `RefitContainerResolver` 与 forge `ForgeRefitContainerResolver`（由 `ForgeCompatBootstrap` 注册）；发送与刷新改用 addon `SendUtils`（CGC `S2CMessageShooterRefit_refresh` 用全限定名避免冲突）。 |
| 17 | `SlideShootService` | 已修：新增 `core.api.entity.SlideShootTag`，删除服务内裸字符串常量；新增 `core.api.text.tooltip.AmmoBoxTooltipTag` 消除 `ClientEvent` 裸 Tooltip 键。 |
| 18 | `AmmoBoxCollectPacket` | 已修：全部网络包迁移到 `core.network.message.{config,player,refit,backpack}` 子包并改为 `record implements IMessage<T>`；旧根包网络类与 `CgcmNetwork` 全部删除。 |
| 19 | `CgcmNetwork` | 已修：新增 `core.network.NetworkHandler extends dev.xcolorful.customgun.core.network.NetworkHandler`（`protocol_version = 5`）， forge 入口使用 `ForgeNetworkAdapter` 初始化；新增 addon `SendUtils`，与 Tactical Addon 结构一致。 |
| 20 | `RefitExternalInstallPacket` | 已修：所有网络包 ResourceLocation、UTF 字符串、ItemStack 读写改用 CGC `NetworkUtils`；`LiberateAttachmentInstallPacket`、`RefitExternalInstallPacket`、`RefitSourceSnapshotPacket`、`SophisticatedBackpackSyncPacket` 已覆盖。 |
| 21 | `SwitchGunPacket` | 已修：改为 record 实现 `IMessage`；服务端槽位读取改 `InventoryUtils.getSelectedSlot(inventory)`；全仓已无 `inventory.selected`。 |
| 22 | `RuleRegistry` | 已修：`CgcmAddon.init` 不再触发规则注册；新增 `core.init.CommonSetup` 与 `forge.init.ForgeCommonSetup`，在 `FMLCommonSetupEvent` 中 `enqueueWork` 调用 `RuleRegistry.bootstrap()` 并注册网络消息。 |
| 23 | `forge/ForgeCommandRegistry` | 已修：迁移到 `forge/init/ForgeCommandRegistry`，委托 core `CommandRegistry`；`ServerCommand` 同时注册 `cgcmaddon` 与旧 `taczaddon` 两个根指令。 |
| 24 | `forgeclient/ForgeClientCommandRegistry` | 已修：迁移到 `forgeclient/init/ForgeClientCommandRegistry`，委托 core `ClientCommandRegistry`；`ClientCommand` 保持根指令 `cgcmaddonclient`。 |

## 同类架构整理

- 兼容层全部改为 core facade + backend 接口：`CuriosCompat`、`CreateStorageCompat`、`SophisticatedBackpacksCompat`、`SophisticatedStorageClientCompat`；Forge/客户端实现分别迁入 `forge/.../forge/compat` 与 `forgeclient/.../forgeclient/compat`，Core 无任何 `net.minecraftforge`/第三方模组 API import。
- 新增 `forge/compat/ForgeCompatBootstrap`、`forgeclient/init/ForgeClientCompatBootstrap` 在模组初始化时注册 backend 与 `RefitContainerResolver`。
- 服务器/客户端 Forge 事件监听迁至 `forge/init`、`forgeclient/init`：`ForgeModConfigEvent`、`ForgeServerEvent`、`ForgeClientModEvent`、`ForgeClientEvent`（Sophisticated Storage 高亮）。
- 弹药来源（Create Storage / Curios / Sophisticated Backpacks）全部改用 `IInventoryCapability`，消耗流程采用 `extractItem → consumeAmmo → insertItem`，不再依赖 `IItemHandler`/`setStackInSlot`。
- 删除旧文件：`core/network` 根包 8 个网络包与 `CgcmNetwork`、`client/input/KeyBindings`、core 4 个 `*CompatInner`、旧根包 `ForgeCommandRegistry`/`ForgeClientCommandRegistry`。

## 构建与静态检查

- Gradle 构建：`:forge-compat:compileJava :forge-compat:reobfJar` 退出码 `0`，`BUILD SUCCESSFUL`。
- 剩余 `@NeedHumanReview(todo = ...)`：`0` 处（`grep -rn "@NeedHumanReview(todo"` 无结果）。
- core 平台 import 检查：`grep -rn "^import .*\\(net\\.minecraftforge\\|net\\.neoforged\\|top\\.theillusivec4\\|net\\.p3pp3rf1y\\|net\\.fxnt\\)" core/src/main/java` 无结果。
- 全局命名/Optional/logger 检查：`LogUtils` 仅保留在 `CgcmAddon`；`inventory.selected`、`Optional`、`gunStack`/`candidateStack`/`ammoBoxStack`/`displayStack`/`attachmentId`/`gunId` 均为 `0` 处。
- 资源变更：仅修改 `core/src/main/resources/assets/cgcmaddon/lang/{en_us,zh_cn}.json` 的键名；未新增贴图/模型/音频资源。
- 新增 AI 标记统计（相对 `HEAD` 的新增行）：`@PureAiGenerated` +209 处，`@NeedHumanReview` +208 处（`CgcmAddon` 原类注解已存在 `NeedHumanReview`，仅补 `PureAiGenerated`）；当前源码合计各 413 处。

## 未验证项

- 未启动游戏客户端/专用服务端实机验证：网络握手（`ForgeNetworkAdapter`/`NetworkHandler`）、配置加载与重载、命令根别名、键位注册与 TAB+滚轮切枪、Sophisticated Storage 高亮、外部配件安装、三种外部弹药来源的扣除/写回。
- 兼容模组（Curios、Sophisticated Backpacks/Core、Create Storage `1.2.7`）运行时链接与 UI/物品栏交互未验证；需结合实际 mod 包回归。
- `ForgeModConfigEvent` 沿用 CGC 的 `getLogicalSide().isServer()` 判断；CGC 已知单人集成服在部分线程上逻辑侧可能判定为 CLIENT，配置重载同步需在单人/专用服分别确认。
- 网络协议号仍为 `5`，但底层通道已从旧 `SimpleChannel` 切到 CGC `ForgeNetworkAdapter`；客户端与服务端需同时更新，旧版单侧兼容性不作保证。
