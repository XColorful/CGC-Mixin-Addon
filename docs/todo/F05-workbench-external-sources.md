# F05 工作台附近容器 / 存储网络取料

## 功能

- 枪械工作台制作时可从工作台周围的已加载容器取料，包括普通容器，以及通过附近方块暴露可访问库存的存储网络（精妙系列 3.26 链接存储、Create Storage 存储控制器 / 接口）。
- 服务端以工作台方块根位置为锚点扫描：水平半径 `containerScanRadius`（默认 3，范围 1–16），垂直范围 Y-1 到 Y+1；不加载区块；附近方块统一走 Forge 通用物品接口并回退原版 `Container`，不按存储模组或方块类型特判。
- 总开关 `enableContainerReader`（默认开启）同时控制工作台取料与改装界面附近容器来源；关闭后玩家随身物品栏来源仍可用。
- 客户端在界面中显示材料总数时会计入外部来源数量；服务端返回每项材料的总数快照（不受展示截断影响），外部展示物品最多 256 个。
- 制作时由服务端事务从真实来源抽取材料，并在失败时回滚。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/gunsmith/GunSmithCraftingSources.java`：按锚点解析玩家物品栏 + 附近容器来源，去重并聚合展示物品。
- `src/main/java/com/mafuyu404/taczaddon/storage/NearbyInventorySourceResolver.java`：共享服务端附近方块库存扫描（不强制加载区块，处理源去重与物理槽位）。
- `src/main/java/com/mafuyu404/taczaddon/storage/ContainerItemSource.java`：方块 / 实体容器来源封装，兼容 Forge `IItemHandler` 与原版 `Container`，含精妙链接存储与 Create Storage 网络绑定。
- `src/main/java/com/mafuyu404/taczaddon/storage/PlayerInventorySource.java`：玩家物品栏来源（仅 `Inventory#items`）。
- `src/main/java/com/mafuyu404/taczaddon/storage/SafeSourceInsert.java`：安全插入与结果判定。
- `src/main/java/com/mafuyu404/taczaddon/storage/WorkbenchAnchorRegistry.java`、`storage/api/*`：工作台锚点注册与来源抽象。
- `src/main/java/com/mafuyu404/taczaddon/gunsmith/TaczWorkbenchAnchorProvider.java`：TaCZ 工作台锚点适配。
- `src/main/java/com/mafuyu404/taczaddon/event/ServerEvent.java`：右键工作台方块时记录根位置与方块实体，打开菜单时建立会话。
- `src/main/java/com/mafuyu404/taczaddon/network/GunSmithSourceRefreshRequestPacket.java`、`GunSmithSourceSnapshotPacket.java`、`network/server/GunSmithSourceRefreshRequestHandler.java`：材料来源快照请求与下发。
- `src/main/java/com/mafuyu404/taczaddon/client/gunsmith/GunSmithExternalSourceState.java`：客户端外部来源快照、授权与请求节流。
- `src/main/java/com/mafuyu404/taczaddon/client/gunsmith/GunSmithDisplayInventory.java`、`GunSmithCompatibilityService.java`：合并后的材料数量计算。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/GunSmithTableSourceViewMixin.java`：拦截 `getPlayerIngredientCount` 使用服务端聚合数量。
- `src/main/java/com/mafuyu404/taczaddon/mixin/AbstractContainerScreenMixin.java`：驱动工作台来源刷新 tick。
- `src/main/java/com/mafuyu404/taczaddon/config/CommonConfig.java`：`enableContainerReader`、`containerScanRadius`。
- `src/main/java/com/mafuyu404/taczaddon/compat/sophisticated/*`、`compat/createstorage/*`：存储网络方块绑定（详见 F22、F23）。

## 当前状态

- TaCZ addon 1.2.0 已实现，双端功能。
- 依赖 TaCZ `GunSmithTableMenu` / `GunSmithTableBlockEntity`，以及可选的精妙系列、Create Storage 模组（运行时结构探测，不满足则跳过）。

## 能否接到 CGC

**结论：无法直接接入 CGC（阻塞）。**

- 工作台锚点收集依赖 TaCZ `AbstractGunSmithTableBlock` / `GunSmithTableBlockEntity` / `GunSmithTableMenu`；CGC 本体已移除枪械工作台方块与界面（`GunSmithTableMenu` 为空壳，注释注明方块内容拆到单独的模组），CGC 侧不存在工作台容器会话或取料入口。
- CGC 的 `TableRecipe` / `TableIngredient` 只是数据层配方，不含任何取料 / 组织菜单流程。
- 因此本功能无法直接接入 CGC；是否面向承载工作台的扩展模组另议，暂不研究适配方式。
