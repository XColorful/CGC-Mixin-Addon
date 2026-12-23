# F19 容器界面相关物品高亮

## 功能

- 在容器界面悬停枪械、弹药、弹药盒或配件时，高亮与该物品存在 TaCZ 使用关系的其他物品槽位（橙色半透明高亮）。
- 关系判定：
  - 枪械 ↔ 适用配件（`IGun.allowAttachment`）。
  - 枪械 ↔ 匹配弹药（`IAmmo.isAmmoOfGun`）。
  - 枪械 ↔ 匹配弹药盒（按弹药盒内弹药 ID 构造虚拟弹药判断，含全类型/创造/数量检查）。
- 客户端配置 `enableShowItemRelation`（默认开启）控制是否启用；`enableShowItemRelationInSophisticatedStorage`（默认开启，且需前者开启）控制是否在精妙背包 / 精妙存储界面中启用高亮。
- 普通容器界面由通用 `AbstractContainerScreen` Mixin 处理；精妙存储界面单独通过其 Menu 内部结构渲染高亮，避免与其渲染冲突。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/recipe/ItemRelationHelper.java`：关系判定（枪-配件、枪-弹药、枪-弹药盒）。
- `src/main/java/com/mafuyu404/taczaddon/mixin/AbstractContainerScreenMixin.java`：记录悬停槽位、在 `renderSlot` 后对相关槽位绘制高亮；跳过精妙存储界面。
- `src/main/java/com/mafuyu404/taczaddon/compat/sophisticated/SophisticatedStorageClientCompat.java`、`SophisticatedStorageClientCompatInner.java`：精妙存储界面识别与高亮渲染。
- `src/main/java/com/mafuyu404/taczaddon/event/ClientEvent.java`：`ContainerScreenEvent.Render.Foreground` 转发精妙存储高亮。
- `src/main/java/com/mafuyu404/taczaddon/config/Config.java`：`enableShowItemRelation`、`enableShowItemRelationInSophisticatedStorage`。

## 当前状态

- TaCZ addon 1.2.0 已实现，纯客户端功能。
- 可选依赖精妙背包 / 精妙存储（结构探测通过才启用其界面高亮）。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：Addon 自有原版 / 第三方界面 Mixin + CGC 公开物品 API）：

- 关系判定所需接口 CGC 均公开：`IGun.canInstallAttachment(ItemStack, ItemStack)`、`IGun.hasMatchedAmmo` / `IGun.getMatchedAmmoCount`、`IAmmo` / `IAmmoBox`（弹药类型与数量读取）、`IAttachment` 等（见 `core/api/item`）。
- 界面高亮与 TACZ-addon 一样由 Addon 自己 Mixin 原版 `AbstractContainerScreen`，以及按需适配精妙存储 / 精妙背包界面；不需要 Mixin CGC 内部类。
- 注意 CGC 无对应的高亮配置或 API，配置项由 Addon 自有配置提供（可用 CGC `IModConfigSpecBuilder`）。
