# F12 配件 Tooltip 支持枪械数量上限

## 功能

- 客户端配置 `allowGunDisplayCount`（默认 16，范围 1–256）限制配件 Tooltip 中“支持枪械”列表的显示数量，避免列表过长遮挡屏幕或造成卡顿。
- 超出的部分直接截断，仅保留前 N 个枪械图标。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/ClientAttachmentItemTooltipMixin.java`：在 `getAllAllowGuns` 返回时按上限截断列表。
- `src/main/java/com/mafuyu404/taczaddon/config/Config.java`：`Attachment Setting.allowGunDisplayCount`（默认 16，范围 1–256）。

## 当前状态

- TaCZ addon 1.2.0 已实现，纯客户端显示限制；依赖 TaCZ 配件 Tooltip 的 `getAllAllowGuns` 列表。

## 能否接到 CGC

**结论：无法直接接入 CGC（阻塞）。**

- CGC 的配件 Tooltip 结构中没有渲染“支持枪械”列表的功能：`client/gui/tooltip/attachment/ClientAttachmentTooltip.java` 的 `Context` 虽有 `installableGunItems` 字段，但没有任何 Tooltip 部件填充或绘制它；`AttachmentBaseInfoPart` / `AttachmentStateInfoPart` / `AttachmentEnchantmentInfoPart` 均为空实现。
- CGC 的 Tooltip 部件由固定枚举 `AttachmentTooltipMask` 决定，没有可扩展注册的公开入口；本功能作为“限制 TaCZ 既有列表”的补丁，在 CGC 侧没有对应列表可供截断。
- 因此本功能无法直接接到 CGC（若未来 CGC 实现支持枪械列表，属于新功能设计，暂不研究适配方式）。
