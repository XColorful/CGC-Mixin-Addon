# F23 Create Storage 兼容

## 功能

- Create Storage（`fxntstorage`）支持：
  - 玩家物品栏与 Curios 槽位中的随身背包（及其胸甲槽变体）作为弹药来源，参与 HUD 统计与实际消耗。
  - 随身背包可作为工作台（F05）与改装界面（F10）的材料 / 配件来源。
  - 附近方块暴露的存储控制器 / 存储接口网络（`StorageControllerEntity` / `StorageInterfaceEntity`）作为取料与配件来源；支持过滤接口的槽位映射。
- 仅支持指定版本 `1.2.7`（版本字符串严格匹配）；同时校验 API 结构，不匹配则禁用整个兼容。
- 背包内容通过复制出的 `BackpackContainer` 读取 / 变更，变更后把 `saveItemsToStack()` 合并回物品 `BlockEntityTag`，保留无关设置；查询与上游构造器副作用不会改动真实物品。
- 附近网络方块绑定会校验控制器 / 网络 / 方块实体仍在线且映射未变，防止使用过期网络。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/compat/createstorage/CreateStorageCompat.java`：门面与版本 / 结构校验、`visitBackpacks` / `mutateBackpacks` / `bind`。
- `src/main/java/com/mafuyu404/taczaddon/compat/createstorage/CreateStorageBackpacksCompatInner.java`：遍历玩家物品栏与 Curios 中的背包物品，构造 `BackpackContainer` 访问物品段，变更后写回 NBT。
- `src/main/java/com/mafuyu404/taczaddon/compat/createstorage/CreateStorageBlocksCompatInner.java`：存储控制器 / 接口网络绑定与过滤槽位映射。
- `src/main/java/com/mafuyu404/taczaddon/ammo/BackpackAmmoService.java`、`client/ammo/BackpackHudState.java`：弹药查询 / 消耗 / HUD 虚拟物品栏集成。
- `src/main/java/com/mafuyu404/taczaddon/storage/ContainerItemSource.java`：附近方块来源绑定。
- 弹药链路 Mixin 同 F22。

## 当前状态

- TaCZ addon 1.2.0 已实现（提交 `b100803` 扩展存储兼容与 1.1.8.3 弹药支持），双端功能。
- 可选依赖 `fxntstorage`（`mods.toml` 声明为可选依赖，实际版本不在 `1.2.7` 或结构不符时禁用）。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：Mixin CGC 弹药查询 / 扣除 / HUD 链路 + Addon 自行适配 Create Storage）：

- CGC 未内置 Create Storage 兼容。
- 弹药查询 / 扣除 / HUD 的 CGC 接入点与 F22 相同：`GunDataAccessor.getInventoryAmmoCount` / `hasInventoryAmmo`、`IGun.consumeAmmoOnce`、`_DefaultGunInventory.findAndExtractInventoryAmmo`、`_GunHudBuilder`、`LocalShooterShoot`。CGC 没有公开的弹药来源扩展口，需要 Mixin。
- 取料 / 配件来源的附近方块绑定（`ContainerItemSource` 思路）与背包物品访问可在 Addon 侧实现，只需 Forge `IItemHandler` 与 Create Storage API；CGC 侧不阻塞。
