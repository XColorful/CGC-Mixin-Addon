# F27 数据驱动锻造台配方（未完成）

## 功能

- 注册自定义配方序列化器 `taczaddon:gun_smithing`（归属原版配方类型 `minecraft:smithing`），配方 JSON 由 `template` / `base` / `addition` 三个 Ingredient 与可选 `list`（资源位置数组）组成。
- 锻造时匹配三个材料，产物为 `base` 的副本，并把 `addition` 的物品 ID 追加到产物 NBT 的 `CombinedItems`（字符串列表）中（去重）；`getResultItem` 返回空。
- `SmithingMenuMixin` 强制 `SmithingMenu#canMoveIntoInputSlots` 返回 `true`，让任意物品都能放入锻造台输入槽。
- 自带两个示例配方：`data/taczaddon/recipes/nautilus_shell.json`、`spyglass.json`。
- 现状是未完成代码：`list` 字段只被解析 / 序列化，`assemble` 中把额外物品 ID 加入 `CombinedItems` 的循环被注释；全仓库没有任何代码读取 `CombinedItems`；README 未提及。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/recipe/DataDrivenSmithingRecipe.java`：配方匹配与 `combine` 逻辑（`CombinedItems` NBT）。
- `src/main/java/com/mafuyu404/taczaddon/recipe/DataDrivenSmithingRecipeSerializer.java`：JSON / 网络序列化（含 `list` 字段）。
- `src/main/java/com/mafuyu404/taczaddon/recipe/ModRecipeSerializers.java`：注册 `DATA_DRIVEN_SMITHING`（`gun_smithing`）。
- `src/main/java/com/mafuyu404/taczaddon/mixin/SmithingMenuMixin.java`：放开锻造台输入槽限制。
- `src/main/resources/data/taczaddon/recipes/nautilus_shell.json`、`spyglass.json`：示例配方。
- `src/main/java/com/mafuyu404/taczaddon/bootstrap/TACZaddon.java`：注册配方序列化器。

## 当前状态

- TaCZ addon 1.2.0 中为实验性 / 未完成代码：配方可加载，但产物 NBT `CombinedItems` 没有任何消费方，`list` 字段实际未生效；无配置开关。

## 能否接到 CGC

**结论：无法直接接入 CGC（阻塞）。**

- 功能本身在 TaCZ addon 中尚未完成：既没有读取 `CombinedItems` 的逻辑（无配件解锁、无属性合并等任何消费方），也没有与枪械数据的结合点，只有一个孤立的原版锻造台配方与输入槽放宽 Mixin。
- CGC 侧没有等价的 `CombinedItems` 机制或可挂接的锻造台目标；原版 `SmithingMenu` 虽然由 Minecraft 提供、Addon 可以 Mixin，但接到 CGC 上并无意义。
- 因此本功能无法直接接入 CGC；若未来在 TACZ-addon 侧完成该功能，再重新评估，暂不研究适配方式。
