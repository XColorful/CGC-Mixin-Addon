# F07 工作台制作完成 Toast

## 功能

- 工作台制作成功后，在客户端弹出物品图标 Toast：标题显示制作次数，描述显示产物名称与总数量（单次产物数量 × 制作次数）。
- 客户端配置 `enableCraftToast`（默认开启）控制是否显示成功 Toast。
- 制作失败时在动作栏显示失败原因（材料不足、配方失效、会话过期、界面未打开、重复请求、材料变化、事务被拒绝等）。
- 只有与当前打开的界面、容器 ID、请求 ID 匹配的结果才会触发提示。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/client/gunsmith/ClientGunSmithPacketHandler.java`：处理 `GunSmithCraftResultPacket`，成功时调用 `ItemIconToast.show`，失败时动作栏提示。
- `src/main/java/com/mafuyu404/taczaddon/client/ui/ItemIconToast.java`：带物品图标的 Toast 实现。
- `src/main/java/com/mafuyu404/taczaddon/config/Config.java`：`GunSmithTable Presentation.enableCraftToast`（默认 `true`）。
- `src/main/java/com/mafuyu404/taczaddon/network/GunSmithCraftResultPacket.java`：制作结果数据（成功、执行次数、单次产物、失败原因）。
- `src/main/java/com/mafuyu404/taczaddon/client/gunsmith/GunSmithCraftBridgeState.java`、`GunSmithCraftScreenAccess.java`：结果与请求匹配。
- 语言文件：`src/main/resources/assets/taczaddon/lang/*.json`（`gui.taczaddon.gun_smith_table.crafted`、`failed`、`failure.*`）。

## 当前状态

- TaCZ addon 1.2.0 已实现，纯客户端提示；依赖 F04 的服务端制作结果包。

## 能否接到 CGC

**结论：无法直接接入 CGC（阻塞）。**

- 提示只服务于 Addon 的工作台制作事务，界面匹配对象是 TaCZ `GunSmithTableScreen`；CGC 本体已移除枪械工作台界面与制作流程（`GunSmithTableScreen` / `GunSmithTableMenu` 为空壳，方块内容拆到单独的模组），CGC 侧没有可挂接的制作结果事件或界面。
- CGC 的物品 Toast / 提示本身不是问题，真正阻塞的是工作台制作链路缺失。
- 因此本功能无法直接接到 CGC；是否面向承载工作台的扩展模组另议，暂不研究适配方式。
