# F11 配件 Tooltip 属性差值

## 功能

- 客户端配置 `enableAttachmentDetail`（默认开启）控制是否显示配件对主手枪械的详细属性变化。
- 主手持有枪械时，悬停配件物品的 Tooltip 中，把 TaCZ 原有的配件属性行替换为“参考图标题 + 带符号差值”的形式（例如 `+0.05`、`-10.00%`、`+0.20kg`、`-0.05s`、`+30rpm`）。
- 差值由当前枪械安装该配件前后的修饰数据计算（使用结构化修饰数据而非解析显示字符串）；零值不显示负号；`hipfire_inaccuracy` 与 `inaccuracy` 别名归一；保留 TaCZ 原有的其他 Tooltip 内容。
- 任一模组解析或类链接失败时回退到 TaCZ 原始 Tooltip，不影响客户端。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/ClientAttachmentItemTooltipMixin.java`：在 `ClientAttachmentItemTooltip` 构造 TAIL 计算差值并重写匹配的翻译组件。
- `src/main/java/com/mafuyu404/taczaddon/client/refit/AttachmentTooltipDiffService.java`：属性差值计算、键归一、格式化与单位处理；使用 `GunProperties`、`TimelessAPI`、`AttachmentPropertyManager`、`AttachmentCacheProperty`、`DiagramsData.modifier()`。
- `src/main/java/com/mafuyu404/taczaddon/config/Config.java`：`Attachment Setting.enableAttachmentDetail`（默认 `true`）。

## 当前状态

- TaCZ addon 1.2.0 已实现（提交 `462d4fc` 改为客户端配置），纯客户端显示。
- 依赖 TaCZ 客户端配件索引、枪械属性缓存与图表键（`gui.tacz.gun_refit.property_diagrams.*`、`tooltip.tacz.attachment.*`）。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：差值计算走 CGC 公开 API，Tooltip 注入需 Mixin CGC 客户端类）：

- CGC 提供结构化的枪械修饰缓存计算：`core/api/entity/shooter/modifier/ShooterGunModifierCache.java`（`ShooterGunModifierCache.of(GunIndexInstance, IGun, ItemStack)` 聚合枪械基础值与各配件修饰），并按修饰类型提供类型安全读取接口（`core/api/item/gun/modifier/*` 的 `I*Modifier` 与 `core/api/item/attachment/modifier/AttachmentModifierType`、`GunModifierType`）；`ResourceApi.getAttachmentModifiers` / `getAttachmentIndexInstance` / `getGunIndexInstance` 可读取资源。因此差值计算可基于 CGC 公开 API 实现。
- Tooltip 注入方面：CGC 的配件 Tooltip 由 `client/gui/tooltip/attachment/ClientAttachmentTooltip.java` 组织，部件由固定枚举 `client/api/item/attachment/AttachmentTooltipMask.java` 定义，没有注册自定义部件的公开入口；且当前数值加成相关部件（`AttachmentBaseInfoPart`、`AttachmentStateInfoPart`、`AttachmentEnchantmentInfoPart`）均为空实现，注释提到要等 `_AttachmentModifierCache` 完成。需要 Mixin 注入 `ClientAttachmentTooltip` / 对应部件来追加或改写工具提示文本。
- 注意：CGC 与 TaCZ 的 Tooltip 结构、属性键与显示格式不同，Addon 不能用 TaCZ 的文本替换逻辑直接套用，应按 CGC 的部件与修饰类型实现。
