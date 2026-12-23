# F10 改装界面外部配件来源

## 功能

- 普通枪械改装界面除玩家物品栏外，还能读取玩家携带的精妙背包、附近容器，以及通过附近方块通用物品接口暴露的存储网络库存中的适用配件，并可直接安装、替换。
- 替换下来的旧配件返回玩家物品栏，放不下时掉落。
- 改装读取周边方块统一使用 Forge 通用物品接口，并回退原版 `Container`，不按存储模组或方块类型特判；沿用附近容器扫描范围与开关（`enableContainerReader`、`containerScanRadius`）；关闭周边读取不影响随身背包配件来源，不递归读取嵌套背包。
- 客户端界面分页展示外部候选（最多 256 个候选）；点击候选发送安装请求，服务端重新解析当前合法来源并校验精确物理槽位后再安装。
- 安装事务：先冻结来源身份快照再抽取；安装失败时仅在枪械确实回滚到快照后才归还抽取物品；无法确认的第三方状态只上报不声称回滚；提交后按顺序做事件、退弹、状态同步、刷新界面。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/refit/RefitSourceResolver.java`：服务端解析随身精妙背包与附近通用容器配件来源，生成候选与来源定位器。
- `src/main/java/com/mafuyu404/taczaddon/refit/RefitExternalInstallService.java`：服务端处理外部安装请求（来源重解析、槽位校验、事务执行）。
- `src/main/java/com/mafuyu404/taczaddon/refit/RefitExternalInstallTransaction.java`：抽取、安装、补偿规则。
- `src/main/java/com/mafuyu404/taczaddon/refit/RefitExternalInstallCommitSequence.java`：提交边界与提交后步骤。
- `src/main/java/com/mafuyu404/taczaddon/refit/RefitInstallRequest.java`：安装请求记录（定位器、预期配件 ID/类型、枪械槽位、快照请求 ID）。
- `src/main/java/com/mafuyu404/taczaddon/network/RefitExternalAttachmentInstallPacket.java`、`RefitSourceRefreshRequestPacket.java`、`RefitSourceSnapshotPacket.java`、`network/server/RefitExternalAttachmentInstallHandler.java`、`RefitSourceRefreshRequestHandler.java`：网络消息与服务端处理。
- `src/main/java/com/mafuyu404/taczaddon/client/refit/RefitExternalSourceState.java`：客户端快照接收与刷新节流。
- `src/main/java/com/mafuyu404/taczaddon/client/refit/RefitDisplayInventory.java`：改装界面展示物品栏（玩家槽位 + 外部候选，带来源映射）。
- `src/main/java/com/mafuyu404/taczaddon/client/refit/GunRefitScreenAccess.java`、`ClientRefitPacketHandler.java`：界面访问与包处理。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/GunRefitScreenMixin.java`：替换 TaCZ 改装界面候选物品栏、包装候选点击回调、处理快照与刷新。
- `src/main/java/com/mafuyu404/taczaddon/event/ClientEvent.java`：界面初始化与客户端 tick 驱动刷新。
- `src/main/java/com/mafuyu404/taczaddon/storage/NearbyInventorySourceResolver.java`、`ContainerItemSource.java`、`SafeSourceInsert.java`：附近容器 / 存储网络来源与插入。
- `src/main/java/com/mafuyu404/taczaddon/compat/sophisticated/SophisticatedBackpacksCompat.java`：随身精妙背包来源。
- `src/main/java/com/mafuyu404/taczaddon/config/CommonConfig.java`：`enableContainerReader`、`containerScanRadius`。

## 当前状态

- TaCZ addon 1.2.0 已实现，双端功能；依赖 TaCZ `GunRefitScreen` 与改装数据包。
- 可选依赖精妙背包、精妙存储（结构探测可用时才读取）。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：Mixin CGC 改装界面与服务端改装消息）：

- CGC 保留完整的枪械改装界面与消息：`client/gui/screen/GunRefitScreen.java`（`addInventoryAttachmentButtons` / `_addInventoryAttachmentButtons`、`InventoryAttachmentSlot`、`create()` 注入点）、`client/gui/screen/refit/InventoryAttachmentSlot.java`、服务端 `C2SMessageShooterRefit_install` / `C2SMessageShooterRefit_unload`、`core/entity/shooter/LivingShooterRefit.java`。
- 安装校验与枪械操作可通过 CGC 公开 API 完成：`IGun`（`canInstallAttachment`、配件读取 / 安装 / 卸载、`hasAttachmentLock`）、`IAttachment` / `AttachmentCategory`、`ResourceApi` 索引等；玩家物品栏与附近容器可用 Forge `IItemHandler` / 原版 `Container` 自行扫描，与 TACZ-addon 一致。
- 第三方背包与存储网络（精妙系列、Create Storage）CGC 未内置兼容，需要由 Addon 自行适配（见 F22、F23），不影响“可接入 CGC”的判断。
- 需要在 CGC 侧 Mixin 的点与 TACZ-addon 对应：改装界面候选列表 / 点击回调、服务端安装消息处理；网络与配置可使用 CGC `INetworkAdapter` / `IMessage` / `IModConfigSpecBuilder`（CGC 兼容框架允许扩展模组 Mixin 本体并按需提供兼容）。
