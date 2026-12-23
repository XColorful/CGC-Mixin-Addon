# F13 近战枪械

## 功能

- 客户端配置 `MeleeWeaponList` 指定若干 GunId（默认 `tacz:type_82`、`tacz:type_83`，与枪械物品 `GunId` NBT 对应，可用 F3+H 查看）。
- 这些枪械视为近战武器：主手持有且未瞄准时按下开火，开火动作被替换为近战动作（调用 TaCZ 客户端近战），不进入射击流程。
- 瞄准状态下仍保留正常开火/瞄准行为。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/config/Config.java`：`Melee Setting.MeleeWeaponList` 与 `isItemInBlacklist`（读取 `GunId` NBT）。
- `src/main/java/com/mafuyu404/taczaddon/client/gun/BetterMelee.java`：拦截射击，若命中列表且未瞄准则调用 `IClientPlayerGunOperator.melee()` 并返回 `ShootResult.ID_NOT_EXIST`。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/LocalPlayerBetterMeleeMixin.java`：注入 `LocalPlayerShoot.shoot` HEAD 并可取消。

## 当前状态

- TaCZ addon 1.2.0 已实现，客户端配置，作用在客户端射击入口；服务端近战由 TaCZ 正常近战流程处理。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：Mixin CGC 客户端射击入口 + CGC 近战 API/事件）：

- CGC 自带完整近战系统：`core/api/entity/shooter/ICommonGunOperator.cgc$melee()`、`client/api/entity/shooter/IClientGunOperator.cgc$melee()`、`client/entity/shooter/LocalShooterMelee.java`、`core/entity/shooter/LivingShooterMelee.java`；近战类型由枪械数据 `melee_data`（`MeleeType`：`BAYONET` / `STOCK` / `PUSH`）与配件修饰决定，默认近战按键为独立的 `MeleeKey`（V 键）。
- CGC 也提供自定义事件 `SHOOTER_PREPARE_MELEE_EVENT`、`SHOOTER_FIRE_EVENT`、`GUN_FIRE_EVENT`（`core/api/event/CustomEventType`），以及客户端本地射击入口 `LocalShooterShoot` / `IClientGunOperator.cgc$localShoot()`。
- CGC 没有“开火键直接当近战键”的配置或枪械数据字段，因此需由 Addon 拦截客户端射击入口（Mixin `LocalShooterShoot` 或对应的射击输入/事件），按配置的枪械 ID 改调 `cgc$melee()`；配置可使用 CGC `IModConfigSpecBuilder` / `ClientModConfigTag` 或 Addon 自有配置。
- 注意：CGC 的近战触发与 TaCZ 不同（独立按键 + 近战类型/前摇系统），接入时需核对 `cgc$melee()` 的前置检查与冷却语义。
