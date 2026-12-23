# F18 弹药盒批量收集

## 功能

- 在玩家物品栏界面中，对弹药盒槽位按 SHIFT 并右键，自动把物品栏中所有可用于该弹药盒的弹药收集进弹药盒。
- 客户端拦截该点击组合，取消原版点击处理并发送槽位索引包；服务端遍历玩家物品栏 `inventoryMenu` 的全部槽位，调用 TaCZ `AmmoBoxItem.overrideStackedOnOther(..., ClickAction.SECONDARY, player)` 逐个尝试收集。
- 弹药盒 Tooltip 提示“Shift+右键收集全部弹药”。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/mixin/InventoryScreenMixin.java`：拦截 `InventoryScreen#slotClicked`，检测 SHIFT + 右键 + 弹药盒后发送收集包并取消原点击。
- `src/main/java/com/mafuyu404/taczaddon/network/AmmoBoxCollectPacket.java`、`network/server/AmmoBoxCollectHandler.java`：收集请求与服务端遍历收集。
- 语言文件：`tooltip.taczaddon.ammo_box`。

## 当前状态

- TaCZ addon 1.2.0 已实现，双端功能；依赖 TaCZ `AmmoBoxItem` 的右键堆叠逻辑。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：Addon Mixin 原版界面 + 自有网络包 + CGC 物品 API）：

- CGC 的 `core/item/ammobox/AmmoBoxItem.java` / `core/api/item/IAmmoBox.java` / `IAmmo`（`core/api/item/ammo/*`）以及 `AmmoBoxDataAccessor` 提供弹药盒弹药类型、数量、消耗/填充等数据访问；CGC 本身没有“批量收集”功能或右键堆叠收集行为。
- 界面部分是原版 `InventoryScreen`，Addon 可自行 Mixin 并在服务端遍历玩家物品栏，按弹药匹配关系把弹药移入弹药盒。
- 网络包可用 CGC `INetworkAdapter` / `IMessage` 或 Addon 自有通道；不需要 Mixin CGC 内部实现。
- 注意 CGC 的弹药盒数据结构与 TaCZ 不同（`AmmoBoxProperty` / `AmmoBoxDataAccessor` 等），收集实现需按 CGC API 编写。
