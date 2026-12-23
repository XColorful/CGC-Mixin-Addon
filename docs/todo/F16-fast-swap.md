# F16 取消收枪后摇（Fast Swap）

## 功能

- 服务端配置 `enableFastSwapGun`（默认开启）控制是否跳过 TaCZ 切枪时的收枪动画/后摇等待。
- 开启后：切枪开始时立即写入绘制时间戳（服务端与客户端预测），跳过切枪冷却；收枪时长与收枪时间返回 0；直接结束收枪动画状态机。
- 该策略归服务端所有：值同步到每个客户端，客户端预测只读取同步值；旧的客户端同名字段已废弃且不再生效。
- 服务端配置重载时重新同步给在线玩家。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/config/CommonConfig.java`：`Gameplay.enableFastSwapGun`（默认 `true`）。
- `src/main/java/com/mafuyu404/taczaddon/config/Config.java`：旧客户端选项 `enableFastSwapGun`，仅保留兼容旧配置文件，无实际作用。
- `src/main/java/com/mafuyu404/taczaddon/gun/FastSwapService.java`：服务端策略读取。
- `src/main/java/com/mafuyu404/taczaddon/client/config/ClientSyncedConfig.java`：客户端镜像服务端策略。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/LivingEntityDrawGunMixin.java`：服务端切枪开始时写入 `drawTimestamp`。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/LocalPlayerDrawMixin.java`：客户端切枪开始时写入 `clientDrawTimestamp`。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/AnimateGeoItemRendererMixin.java`：`getPutAwayDuration` / `getPutAwayTime` 返回 0，`tryExit` 跳过收枪动画。
- `src/main/java/com/mafuyu404/taczaddon/compat/tacz/TaczGunClock.java`：获取枪械时钟。
- `src/main/java/com/mafuyu404/taczaddon/network/ServerFeatureConfigSyncPacket.java`、`event/ServerConfigSyncEvents.java`：开关同步与配置重载重发。

## 当前状态

- TaCZ addon 1.2.0 已实现，双端功能，策略由服务端管理。
- 依赖 TaCZ `LivingEntityDrawGun` / `LocalPlayerDraw` / `AnimateGeoItemRenderer`。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：Mixin CGC 切枪 / 渲染计时 + Addon 配置与同步）：

- CGC 有完整的收枪时长与切枪冷却链路：`core/resource/data/data/GunData.java` 的 `putAwayTime`（默认 0.4s）、`client/renderer/item/GunItemRenderer.java` 的 `getPutAwayTime`、`client/renderer/item/AnimateGeoItemRenderer.java` 的 `getPutAwayTime` / `tryExit`、`client/entity/shooter/LocalShooterDraw.java`（`_doPutAway` / `_doDraw`）、`core/entity/shooter/LivingShooterDraw.java`，以及 `SHOOTER_DRAW_EVENT`。
- CGC 没有全局“跳过收枪”的配置或 API，需要 Mixin 上述 CGC 渲染器 / 切枪逻辑把收枪时长与冷却按配置置零；配置与同步可用 CGC `IModConfigSpecBuilder` / `IMessage`，或沿用 Addon 自有配置与数据包。
- 注意 CGC 切枪状态字段与 TaCZ 不同（`drawFinishTimestamp`、`sprintTimeS` 等），不能直接搬 TaCZ Mixin 目标。
