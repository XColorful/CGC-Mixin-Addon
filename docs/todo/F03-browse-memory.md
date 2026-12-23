# F03 工作台浏览位置记忆

## 功能

- 记住每个枪械工作台（按数据驱动的台子定义 ID 区分）上次浏览状态：选中分类、选中配方、分类页码、配方页码、配件属性筛选下标。
- 关闭界面再打开时自动恢复到上次的分类、配方、页码与属性筛选。
- 只在客户端内存中按会话保存（最多 64 个台子定义，LRU），退出世界时清空，不落盘、不参与服务端制作校验。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/client/gunsmith/BetterGunSmithTable.java`：浏览状态存储（`BrowseState`、`saveBrowseState`、`getBrowseState`、`clearAllBrowseStates`），LRU 上限 64。
- `src/main/java/com/mafuyu404/taczaddon/client/gunsmith/GunSmithCompatibilityService.java`：`saveBrowseState` / `restoreBrowseState` / `restorePropertyFilter`，负责在 TaCZ 界面状态上读写。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/GunSmithTableBrowseMemoryMixin.java`：Mixin 注入 `GunSmithTableScreen`；`init()` 中在 `updateSelectedRecipeAfterFiltering()` 之后恢复一次，`init()` TAIL 保存当前状态。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/GunSmithTableScreenAccessMixin.java`：访问 `GunSmithTableScreen` 私有字段的 Mixin 接口（`TaczGunSmithScreenAccess`）。
- `src/main/java/com/mafuyu404/taczaddon/event/ClientSyncedConfigEvents.java`：退出世界时调用 `BetterGunSmithTable.clearAllBrowseStates()`。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/GunSmithTablePropertyFilterMixin.java`：属性筛选变化时一并保存。

## 当前状态

- TaCZ addon 1.2.0 已实现，纯客户端会话内记忆，无配置开关。
- 通过 Mixin 访问 TaCZ `GunSmithTableScreen` 的 `selectedRecipe`、`selectedRecipeList`、`selectedType`、`indexPage`、`typePage`、`playerIngredientCount` 等字段。

## 能否接到 CGC

**结论：无法直接接入 CGC（阻塞）。**

- 状态读写对象是 TaCZ `GunSmithTableScreen` 的分类、配方列表与页码字段；CGC 本体已移除枪械工作台界面（`client/gui/screen/GunSmithTableScreen` 为空壳，方块内容拆到单独的模组），CGC 没有对应的工作台屏幕状态可供记忆与恢复。
- CGC 仅保留 `TableRecipe` 配方数据层与 `ResourceApi.getAllTableRecipe()`，不包含浏览 UI。
- 因此本功能无法直接接到 CGC；是否面向承载工作台的扩展模组另议，暂不研究适配方式。
