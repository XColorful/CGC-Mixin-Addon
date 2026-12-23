# F14 换弹时开火

## 功能

- 换弹过程中，只要枪械本身仍有可立即发射的弹药（弹匣内弹药 + 非开膛枪械的枪膛弹药 > 0），按开火即可直接打断换弹并射击。
- 仅对非“背包直读”枪械生效；背包备用弹药不计入可立即发射弹药。
- 客户端配置 `enableShootWhileReloading`（默认开启）与服务端配置同名项（默认开启）共同决定；服务端值同步到客户端，客户端预测只使用当前服务器同步值。
- 客户端只绕过换弹状态锁并播放本地取消换弹动画（触发 `INPUT_CANCEL_RELOAD` 并移除换弹动画轨道），不发送取消换弹包、不自行扣弹或生成射击。
- 服务端在同一发射击通过全部原版校验（冷却、切枪、拉栓、冲刺、充能、弹药、过热等）后、发送射击同步包前才结束权威换弹状态（调用 `cancelReload` 并清空换弹状态与同步数据）。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/config/Config.java`：`Gun Setting.enableShootWhileReloading`。
- `src/main/java/com/mafuyu404/taczaddon/config/CommonConfig.java`：`Gameplay.enableShootWhileReloading`。
- `src/main/java/com/mafuyu404/taczaddon/gun/ShootWhileReloadService.java`：服务端判定与换弹取消提交。
- `src/main/java/com/mafuyu404/taczaddon/client/gun/ShootWhenReload.java`、`ClientShootWhileReloadService.java`：客户端资格判断与本地取消换弹动画。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/LocalPlayerShootReloadInterruptMixin.java`：客户端绕过 `clientStateLock` 与 `isReloading` 检查。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/LivingEntityShootReloadInterruptMixin.java`：服务端本次射击临时忽略 `isReloading`，在发送射击包前提交换弹取消。
- `src/main/java/com/mafuyu404/taczaddon/network/ServerFeatureConfigSyncPacket.java`、`client/config/ClientSyncedConfig.java`：服务端开关同步。

## 当前状态

- TaCZ addon 1.2.0 已实现，双端功能；依赖 TaCZ `LocalPlayerShoot` / `LivingEntityShoot` 射击校验与换弹状态机。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：Mixin CGC 射手射击 / 换弹状态机）：

- CGC 存在对应拒绝位置：`client/entity/shooter/LocalShooterShoot.java` 的 `_shouldForceDisableShoot()` 检查 `iLivingShooter.cgc$getSynReloadState().getStateType().isReloading()`；`core/entity/shooter/LivingShooterShoot.java` 的 `_shouldForceDisableShoot()` 检查 `shooterProperty.reloadStateType.isReloading()`。
- CGC 公开 API 提供换弹取消与状态：`IGunOperator.cgc$cancelReload()`（服务端）、`ICommonGunOperator.cgc$reload()`、`ReloadState`（`core/api/entity/ReloadState`）、`ISynGunState`（`cgc$getSynReloadState`）与 `ShooterProperty.reloadStateType`；另有 `SHOOTER_RELOAD_EVENT`、`SHOOTER_RELOAD_FINISH_EVENT` 等可取消事件。
- CGC 没有“换弹中开火”的配置或脚本开关，需要 Mixin `LocalShooterShoot` 与 `LivingShooterShoot` 的射击前检查（以及客户端本地取消换弹动画，对应 CGC `client/animation/statemachine` 的 `GunAnimationState` 常量）并在服务端射击校验通过后取消换弹、同步状态。
- 配置与同步可用 CGC `IModConfigSpecBuilder` / `IMessage` / `INetworkAdapter` 或 Addon 自有实现。
