# F08 工作台制作解锁配件

## 功能

- 新增游戏规则 `unlockGunAttachments`（默认关闭）。开启且 `liberateAttachment` 关闭时生效。
- 在工作台制作配件配方时（主手需持有能安装该配件的枪械，且该枪尚未解锁该配件）：消耗材料但不产出配件物品，而是在主手枪械的 NBT `taczaddon:unlocked_attachments` 下记录该配件 ID，并弹出“配件已解锁”的 Toast；重复解锁或未持枪时拒绝并提示。
- 解锁后，改装界面的候选配件列表中未解锁的配件显示半透明遮罩（置灰）；自由安装模式下也仅允许安装已解锁配件；服务端安装包会校验解锁记录。
- 服务端在玩家登录、游戏规则变化时同步“自由安装 / 解锁模式”状态到客户端。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/refit/AttachmentUnlocks.java`：解锁数据（读写枪械 NBT `taczaddon:unlocked_attachments`）、启用判断（`unlockGunAttachments && !liberateAttachment`）、校验与授予、发送解锁包。
- `src/main/java/com/mafuyu404/taczaddon/rule/RuleRegistry.java`：注册游戏规则 `unlockGunAttachments` 与 `liberateAttachment`。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/GunSmithUnlockMixin.java`：注入 TaCZ `GunSmithTableMenu` 制作回调，校验解锁条件、授予解锁并返回空产物。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/AttachmentLockOverlayMixin.java`：在改装界面 `InventoryAttachmentSlot` 渲染未解锁配件遮罩。
- `src/main/java/com/mafuyu404/taczaddon/gunsmith/CraftingTransaction.java`：扩展制作事务中同样执行解锁校验。
- `src/main/java/com/mafuyu404/taczaddon/network/AttachmentUnlockedPacket.java`、`client/ClientPacketHandlers.java`、`client/ui/ItemIconToast.java`：解锁成功包与 Toast。
- `src/main/java/com/mafuyu404/taczaddon/network/ServerPolicySync.java`、`LiberateAttachmentStatePacket.java`、`client/refit/ClientLiberateAttachmentHandler.java`：解锁状态同步。
- `src/main/java/com/mafuyu404/taczaddon/network/server/LiberateAttachmentInstallHandler.java`、`refit/LiberateAttachmentService.java`：自由安装模式下按解锁记录过滤候选与校验。
- 语言文件：`src/main/resources/assets/taczaddon/lang/*.json`（`taczaddon.unlock.*`）。

## 当前状态

- TaCZ addon 1.2.0 已实现（提交 `c9617b9`，README 尚未列出）；默认由游戏规则关闭。
- 依赖 TaCZ `GunSmithTableMenu` 制作回调、改装界面 `InventoryAttachmentSlot` 与枪械 NBT。

## 能否接到 CGC

**结论：无法直接接入 CGC（阻塞）。**

- 解锁入口挂接在 TaCZ `GunSmithTableMenu` 的 `doCraft` 回调上，CGC 本体已移除枪械工作台方块与界面（`GunSmithTableMenu` / `GunSmithTableScreen` 为空壳，方块内容拆到单独的模组），没有制作解锁入口。
- CGC 的配件锁模型是枪械上的单个布尔值（`IGun.hasAttachmentLock` / `setAttachmentLock`，见 `core/api/item/gun/IGunStateAccess`、`AttachmentLockCommand`，改装消息 `C2SMessageShooterRefit_install` / `_unload` 在锁定时直接拒绝），没有“按配件逐个解锁”的数据模型。
- 改装界面置灰叠加层本身可以 Mixin CGC 的 `GunRefitScreen` / `InventoryAttachmentSlot`，但依赖本功能的解锁数据模型，而模型来源（工作台 + 游戏规则）在 CGC 中不存在。
- 因此本功能无法直接接到 CGC；是否面向承载工作台的扩展模组另议，暂不研究适配方式。
