# F20 滑铲开火

## 功能

- 当射手实体带有计分板标签 `slide`（通常由滑铲类模组添加）时，射击前把冲刺时间清零，使 TaCZ“仍在冲刺中”的射击拦截不生效，从而允许滑铲时开火。
- 服务端在 `LivingEntityShoot.shoot` HEAD 清零 `ShooterDataHolder.sprintTimeS`；客户端在 `LocalPlayerShoot.shoot` HEAD 清零同步的 `SPRINT_TIME_KEY`，保证客户端与服务端判定一致。
- 未在 README 中列出，属于隐藏的兼容 / 玩法功能，无配置开关。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/gun/SlideShootService.java`：服务端在射击前清零 `operator.getDataHolder().sprintTimeS`。
- `src/main/java/com/mafuyu404/taczaddon/client/gun/ClientSlideShootService.java`：客户端清零 `ModSyncedEntityData.SPRINT_TIME_KEY`。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/LivingEntityShootMixin.java`：注入 `LivingEntityShoot#shoot` HEAD。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/LocalPlayerSlideShootMixin.java`：注入 `LocalPlayerShoot#shoot` HEAD。

## 当前状态

- TaCZ addon 1.2.0 已实现，双端功能；依赖实体计分板标签 `slide`，无配置。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：Mixin CGC 射手射击前检查 / 冲刺时间字段）：

- CGC 有对应的冲刺拦截位置：`client/entity/shooter/LocalShooterShoot.java` 的 `_shouldForceDisableShoot()` 判断 `cgc$getSynSprintTime() > 0 && !SyncConfig.ENABLE_SPRINT_WHILE_SHOOTING`；`core/entity/shooter/LivingShooterShoot.java` 的 `_shouldForceDisableShoot()` 判断 `shooterProperty.sprintTimeS > 0 && !SyncConfig.ENABLE_SPRINT_WHILE_SHOOTING`。
- 对应状态字段公开：`core/api/entity/ShooterProperty.java` 的 `public float sprintTimeS`、`core/api/entity/shooter/ISynGunState.cgc$getSynSprintTime()`；服务端同步路径在 `core/mixin/entity/LivingEntityMixin.java`。
- CGC 的 `SyncConfig.ENABLE_SPRINT_WHILE_SHOOTING` 是全局服务端开关，不按实体标签区分；本功能需要在 CGC 射击入口前根据 `slide` 标签清零冲刺时间（服务端字段 + 客户端同步值），需 Mixin CGC 内部。
