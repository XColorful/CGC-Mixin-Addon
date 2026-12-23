# F04 工作台 SHIFT 批量制作

## 功能

- 在工作台制作按钮上按 SHIFT 点击，按当前配方连续制作多次，次数上限由服务端配置 `batchCraftMax` 决定（默认 64，范围 1–64）。
- 普通单击时：若玩家自身物品栏满足材料，走 TaCZ 原生制作；若自身材料不足但服务端授权了扩展制作路径，则走 Addon 的服务端制作事务，以支持外部材料来源（见 F05）。
- 服务端制作事务以工作台锚点与会话校验为基础，一次性规划材料、扣除、生成产物并处理回滚；创造模式直接生成产物。
- 制作结果通过数据包回传：成功则显示 Toast（F07），失败则动作栏提示失败原因；同一请求不会重发或混用原生制作。
- 工作台打开时会话与会话 ID 绑定，换世界、换菜单或距离过远时失效；请求有超时释放，避免按钮永久等待。
- 若开启配件解锁（F08），事务在生成预览产物阶段也会执行解锁校验。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/GunSmithTableCraftBridgeMixin.java`：包装 `addCraftButton` 的回调，按路由决策发送扩展制作请求。
- `src/main/java/com/mafuyu404/taczaddon/client/gunsmith/GunSmithCraftRouting.java`：`decide(shiftDown, playerHasMaterials, extendedAuthorized)` 决定 `NATIVE` 或 `EXTENDED`。
- `src/main/java/com/mafuyu404/taczaddon/client/gunsmith/GunSmithCraftBridgeState.java`：客户端请求状态与超时释放。
- `src/main/java/com/mafuyu404/taczaddon/client/gunsmith/GunSmithCraftScreenAccess.java`、`ClientGunSmithPacketHandler.java`：接收制作结果并提示。
- `src/main/java/com/mafuyu404/taczaddon/gunsmith/CraftingTransaction.java`：服务端制作事务（规划、模拟、扣除、产物生成、回滚、失败枚举）。
- `src/main/java/com/mafuyu404/taczaddon/gunsmith/MaterialAllocation.java`：纯材料分配算法，不做任何物品变更。
- `src/main/java/com/mafuyu404/taczaddon/gunsmith/GunSmithCraftingSession.java`、`GunSmithCraftingSessionManager.java`：工作台会话生命周期、请求去重与校验。
- `src/main/java/com/mafuyu404/taczaddon/gunsmith/GunSmithCraftingSources.java`、`TaczWorkbenchAnchorProvider.java`：材料来源解析与工作台锚点。
- `src/main/java/com/mafuyu404/taczaddon/gunsmith/GunSmithMenuAccess.java`、`mixin/tacz/v1_1_8/GunSmithTableMenuAccess.java`：调用 `GunSmithTableMenu#getRecipe`。
- `src/main/java/com/mafuyu404/taczaddon/network/GunSmithCraftRequestPacket.java`、`GunSmithCraftResultPacket.java`、`network/server/GunSmithCraftRequestHandler.java`：制作请求 / 结果网络消息与服务端处理。
- `src/main/java/com/mafuyu404/taczaddon/config/CommonConfig.java`：`GunSmithTable.batchCraftMax`（默认 64，范围 1–64）。
- `src/main/java/com/mafuyu404/taczaddon/network/ServerFeatureConfigSyncPacket.java`、`client/config/ClientSyncedConfig.java`：服务端上限同步到客户端。
- `src/main/java/com/mafuyu404/taczaddon/event/ServerEvent.java`：右键工作台记录锚点、打开菜单创建会话、关闭菜单移除会话。

## 当前状态

- TaCZ addon 1.2.0 已实现，双端功能；服务端策略由 `CommonConfig` 管理并同步客户端。
- 依赖 TaCZ `GunSmithTableRecipe` / `GunSmithTableMenu` / `GunSmithTableBlockEntity`。

## 能否接到 CGC

**结论：无法直接接入 CGC（阻塞）。**

- 制作入口是 TaCZ `GunSmithTableScreen` 的制作按钮与 `GunSmithTableMenu` 的配方/物品栏校验；CGC 本体已移除枪械工作台方块与菜单（`core/gui/GunSmithTableMenu` 与 `client/gui/screen/GunSmithTableScreen` 为 `@Deprecated(forRemoval = true)` 空壳，注释注明“Block相关内容拆到单独的模组”）。
- CGC 仅保留配方数据层（`core/recipe/TableRecipe`、`TableIngredient`、`TableResult`、`ResourceApi.getAllTableRecipe()`），没有工作台菜单、会话或制作事务入口。
- 因此本功能无法直接接到 CGC；是否面向承载工作台的扩展模组另议，暂不研究适配方式。
