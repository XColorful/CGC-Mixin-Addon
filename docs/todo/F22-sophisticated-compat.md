# F22 精妙系列兼容（精妙背包 / 精妙存储 / 链接存储）

## 功能

- 精妙背包（Sophisticated Backpacks）与精妙存储（Sophisticated Storage）作为弹药来源：参与弹药检测、HUD 备用弹药统计、客户端动画弹药判定与实际消耗。
- 玩家携带的精妙背包可作为改装界面（F10）的配件来源与弹药来源；附近方块暴露的精妙存储 / 链接存储网络库存可作为工作台（F05）材料来源与改装界面配件来源。
- 精妙背包 / 精妙存储界面参与相关物品高亮（F19）。
- 支持精妙系列 3.26 的链接存储（linked storage）网络：以结构化探测识别 API 代际，客户端按修订号请求 / 刷新快照，附近方块按链接组去重。
- 所有调用都有“已安装 / 结构支持 / 可用”三级判定与链接失败熔断；未知代际只禁用精妙兼容，不影响其他功能。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/ammo/BackpackAmmoService.java`：精妙背包弹药查询（`hasCompatibleAmmo`）、查询用能力包装（`createQueryHandler`）、从背包消耗弹药（`consumeBackpackAmmo`）。
- `src/main/java/com/mafuyu404/taczaddon/client/ammo/BackpackHudState.java`：客户端每 5 tick 同步 / 刷新背包内容并构建虚拟物品栏。
- `src/main/java/com/mafuyu404/taczaddon/compat/sophisticated/SophisticatedBackpacksCompat.java`、`SophisticatedBackpacksCompatInner.java`：普通背包 API 门面与唯一链接点（读取 / 变更 / 改装来源 / 同步）。
- `src/main/java/com/mafuyu404/taczaddon/compat/sophisticated/SophisticatedBackpackGeneration.java`、`SophisticatedBackpackClassifier.java`、`SophisticatedBackpackContentsRequest.java`：API 代际探测与背包内容请求。
- `src/main/java/com/mafuyu404/taczaddon/compat/sophisticated/SophisticatedLinkedStorageCompat.java`、`SophisticatedLinkedStorageCompat326.java`、`SophisticatedLinkedStorageCompatNetwork.java`、`LinkedStorageBridge.java`、`EndpointResolution.java`、`ResolutionKind.java`：3.26 链接存储桥接与端点解析。
- `src/main/java/com/mafuyu404/taczaddon/compat/sophisticated/SophisticatedBlockStorageCompat.java`、`SophisticatedBlockStorageCompatInner.java`：方块端点组 ID 解析。
- `src/main/java/com/mafuyu404/taczaddon/compat/sophisticated/SophisticatedStorageClientCompat.java`、`SophisticatedStorageClientCompatInner.java`：精妙存储界面识别与相关物品高亮。
- 弹药链路 Mixin：`mixin/tacz/v1_1_8/AbstractGunItemMixin.java`、`AbstractGunItemInventoryFeedMixin.java`、`ModernKineticGunScriptAPIHasAmmoMixin.java`、`ModernKineticGunScriptAPIMixin.java`、`GunAnimationStateContextMixin.java`、`GunHudOverlayMixin.java`、`mixin/tacz/v1_2_0/ClientAmmoCountMixin.java`、`client/gun/InventoryFeedShootGuard.java`。
- 取料 / 配件来源：`storage/ContainerItemSource.java`、`refit/RefitSourceResolver.java`。
- 消耗编排：`ammo/AmmoConsumptionOrchestrator.java`。

## 当前状态

- TaCZ addon 1.2.0 已实现（提交 `b100803`、`74a9e2a` 等扩展了背包与链接存储支持），双端功能。
- 可选依赖 `sophisticatedcore`、`sophisticatedbackpacks`、`sophisticatedstorage`；`mods.toml` 声明为可选依赖，可用性由运行时结构探测决定。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：Mixin CGC 弹药查询 / 扣除 / HUD 链路 + Addon 自行适配精妙模组）：

- CGC 未内置精妙系列兼容（`core/src/main/java`、`forge-compat/src/main/java` 中无 sophisticated 相关代码）。
- CGC 的弹药来源路径明确可定位：`core/api/item/gun/GunDataAccessor.java` 的 `getInventoryAmmoCount` / `hasInventoryAmmo`（默认实现，`IGun` 继承）、`core/api/item/IGun.java` 的 `consumeAmmoOnce`、`core/gun/inventory/_DefaultGunInventory.java` 的 `findAndExtractInventoryAmmo`、`core/api/gun/inventory/IGunInventoryRuntime.java`、客户端 HUD `client/gui/overlay/gunhud/_GunHudBuilder.java`（调用 `getInventoryAmmoCount`）、`client/entity/shooter/LocalShooterShoot.java` 的消耗判定。
- CGC 的 `GunManagerGroup` 默认组在 `GunManager` 构造时通过 `registerRuntimeGroup` 以 `putIfAbsent` 注册，外部无法覆盖默认组；因此补充弹药来源需要 Mixin 上述 CGC 路径（查询、扣除、HUD），并在 Addon 侧自行实现精妙模组适配（与 TACZ-addon 思路一致）。
- CGC 的兼容框架（`docs/wiki/developer/Mod compat framework.md`）允许扩展模组 Mixin 本体并提供第三方兼容，不构成阻塞。
