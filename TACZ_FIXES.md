# TaCZ 问题修复与开关补齐清单

> 用途：供 CGC 统一集中修复/查看上游 TaCZ 缺陷与缺失开关。仅收录「修复 TaCZ 问题」与「为 TaCZ 无法禁用/缺少开关的行为添加开关」两类功能；全新功能不在本清单内。

## 一、修复 TaCZ 问题 / Bug

### 1. 滑铲开火
- **配置项**：无配置项。触发方式：射手实体带有计分板标签 `slide` 时生效（通常由外部滑铲模组/数据包添加；测试可用 `/cgcmaddon debug slide <true|false>`）。
- **TaCZ 问题**：TaCZ 射击校验在 `sprintTimeS > 0` 时直接返回 `ShootResult.IS_SPRINTING`（服务端 `LivingEntityShoot#shoot`、客户端 `LocalPlayerShoot#shoot`；CGC 对应 `LivingShooterShoot#_shouldForceDisableShoot` / `LocalShooterShoot#_shouldForceDisableShoot`），且没有按实体标签豁免的开关或 API。滑铲模组在滑铲期间通常仍保留冲刺状态，玩家会被 TaCZ 误判为“冲刺中”而无法开火。本功能在射击前对带 `slide` 标签的实体清零服务端与客户端同步的冲刺时间，使本次射击通过校验。
- **实现方式**：Mixin 2 个（`core/src/main/java/dev/xcolorful/cgcmixin/addon/core/mixin/shooter/LivingShooterShootMixin.java`、`core/src/main/java/dev/xcolorful/cgcmixin/addon/client/mixin/shooter/LocalShooterShootMixin.java`，分别在服务端/客户端 `shoot` 入口调用 `SlideShootService`）；CGC API：使用 `ILivingShooterGetter` / `ShooterProperty.sprintTimeS` 与 `LivingShooterSyncKey.SPRINT_TIME_KEY` 等公开状态字段清零冲刺时间，射击入口注入依赖 Mixin。

## 二、为 TaCZ 无法禁用 / 缺少开关的行为添加开关

### 1. liberateAttachment 游戏规则
- **配置项**：游戏规则 `liberateAttachment`（布尔，默认 `false`），通过 `/gamerule liberateAttachment true` 开启；规则变化及玩家登录/重生时由服务端同步到客户端。
- **TaCZ 缺失开关**：TaCZ 改装界面 `GunRefitScreen#addInventoryAttachmentButtons` 只从玩家物品栏与虚拟原厂配件构建候选，服务端 `ClientMessageRefitGun` / `ClientMessageUnloadAttachment` 也只按玩家物品栏槽位处理，且 `GunRefitScreen` 在 `inventory.getFreeSlot() == -1` 时阻止卸载；TaCZ 没有关闭“必须持有配件才能安装”限制的开关。本功能开启后允许任何枪械与公共配件索引中的全部适用配件交互、无视玩家物品栏，服务端仍校验配件锁、可改装状态与配件适用性。
- **实现方式**：Mixin 3 个（`core/src/main/java/dev/xcolorful/cgcmixin/addon/core/mixin/refit/RefitInstallMessageMixin.java`、`core/src/main/java/dev/xcolorful/cgcmixin/addon/core/mixin/refit/RefitUnloadMessageMixin.java`、`core/src/main/java/dev/xcolorful/cgcmixin/addon/client/mixin/gui/GunRefitScreenLiberateMixin.java`；其中 `GunRefitScreenLiberateMixin` 与“改装界面外部配件来源”（F10，全新功能，未列入本清单）共用，不重复计入其他条目）；CGC API：通过 `IGun`（`installAttachment` / `removeAttachment` / `getAttachment` / `canInstallAttachment` / `hasAttachmentLock` / `unloadAmmo`）、`IAttachment`、`ResourceApi`、`AttachmentBuilder`、`ILivingShooter.cgc$canRefit`、`ShooterGunModifierManager`、`S2CMessageShooterRefit_refresh` 等公开 API 与消息实现。

### 2. 换弹时开火
- **配置项**：服务端 `cgcmaddon-common.toml` `[Gameplay] enableShootWhileReloading`（布尔，默认 `true`，同步到客户端）+ 客户端 `cgcmaddon-client.toml` `["Gun Setting"] enableShootWhileReloading`（布尔，默认 `true`）；两端均开启时生效。
- **TaCZ 缺失开关**：TaCZ 在换弹状态中直接禁止开火，服务端 `LivingEntityShoot#shoot` 检查 `reloadStateType.isReloading()` 返回 `IS_RELOADING`，客户端 `LocalPlayerShoot#preCheck` 同样检查同步换弹状态，且没有“换弹中可中断开火”的开关。本功能在枪械仍有可立即发射弹药（弹匣与枪膛，限非背包直读枪械）时允许开火打断换弹，其余原版射击校验保持不变。
- **实现方式**：Mixin 2 个（`core/src/main/java/dev/xcolorful/cgcmixin/addon/core/mixin/shooter/LivingShooterShootReloadMixin.java`、`core/src/main/java/dev/xcolorful/cgcmixin/addon/client/mixin/shooter/LocalShooterShootReloadMixin.java`）；CGC API：配置使用 `IModConfigSpecBuilder`，逻辑使用 `ILivingShooter`、`ShooterProperty`、`ReloadState`、`ILivingShooter.cgc$cancelReload`、`LivingShooterSyncKey`、`IGun`、`ClientResourceApi` 与 `GunAnimationState.INPUT_CANCEL_RELOAD` 等公开 API/状态；绕过换弹状态锁与取消本地换弹动画的注入点依赖 Mixin。

### 3. 取消收枪后摇（Fast Swap）
- **配置项**：服务端 `cgcmaddon-common.toml` `[Gameplay] enableFastSwapGun`（布尔，默认 `true`，作为服务端权威策略同步到客户端）。
- **TaCZ 缺失开关**：TaCZ 切枪时按枪械数据 `GunData#getPutAwayTime`（默认 0.4s）播放收枪动画与等待，`AnimateGeoItemRenderer#getPutAwayTime` / `tryExit`、`LocalPlayerDraw#getDrawTime`、`LivingEntityDrawGun#getDrawCoolDown` 使用该时长计算切枪冷却，且没有关闭收枪动画/后摇的开关。本功能开启后把收枪时长与切枪冷却置零并直接结束收枪动画状态机。
- **实现方式**：Mixin 4 个（`core/src/main/java/dev/xcolorful/cgcmixin/addon/core/mixin/shooter/LivingShooterDrawMixin.java`、`core/src/main/java/dev/xcolorful/cgcmixin/addon/client/mixin/shooter/LocalShooterDrawMixin.java`、`core/src/main/java/dev/xcolorful/cgcmixin/addon/client/mixin/renderer/AnimateGeoItemRendererMixin.java`、`core/src/main/java/dev/xcolorful/cgcmixin/addon/client/mixin/renderer/GunItemRendererMixin.java`）；CGC API：配置使用 `IModConfigSpecBuilder`，动画状态机使用 `LuaAnimStateMachine` / `ItemAnimStateContext`，切枪时间字段使用 `ShooterProperty.drawFinishTimestamp` 与 `LocalShooterProperty.clientDrawFinishTimestamp`；切枪入口与渲染器计时/退出的注入点依赖 Mixin。
