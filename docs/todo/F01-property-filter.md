# F01 工作台配件属性筛选

## 功能

- 在枪械工作台的配件工作台（`tacz:attachment_workbench`）界面顶部增加属性下拉框。
- 属性列表来自 TaCZ 配件修饰属性（`AttachmentPropertyManager.getModifiers()`）的本地化名称；排除 `weight_modifier`、`recoil`，`ignite` 拆分为方块点燃 / 实体点燃两项。
- 选中某项属性后，按配件修饰数据中是否包含对应属性文本过滤工作台配方列表；选回默认项则不过滤。
- 筛选状态会被浏览位置记忆保存（见 F03），并自动夹紧页码。
- 配方面板为空时，在配方区域滚动滚轮不再翻页。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/GunSmithTablePropertyFilterMixin.java`：Mixin 注入 `GunSmithTableScreen`，构建属性目录与配件文本索引，重定向 `classifyRecipes()` 过滤配方，挂载下拉框与滚轮/点击处理。
- `src/main/java/com/mafuyu404/taczaddon/client/gunsmith/GunSmithPropertyFilter.java`：无状态目录与匹配逻辑（`supportsWorkbench`、`catalogKeys`、`matches`）。
- `src/main/java/com/mafuyu404/taczaddon/client/ui/DropDown.java`：下拉框控件。
- `src/main/java/com/mafuyu404/taczaddon/client/gunsmith/GunSmithCompatibilityService.java`：`restorePropertyFilter` 恢复筛选下标。
- `src/main/java/com/mafuyu404/taczaddon/client/gunsmith/GunSmithPropertyFilterAccess.java`：Mixin 与界面的访问接口。
- `src/main/java/com/mafuyu404/taczaddon/mixin/AbstractContainerScreenMixin.java`：`mouseClicked` 转发到属性筛选下拉框。
- `src/main/java/com/mafuyu404/taczaddon/client/gunsmith/BetterGunSmithTable.java`：保存 `attachmentPropIndex`。

## 当前状态

- TaCZ addon 1.2.0 已实现，无独立配置开关。
- 仅对 `tacz:attachment_workbench` 生效；依赖 TaCZ 客户端配件索引与 `AttachmentPropertyManager`。

## 能否接到 CGC

**结论：无法直接接入 CGC（阻塞）。**

- CGC 本体已把枪械工作台方块与界面拆到单独的模组：`core/src/main/java/dev/xcolorful/customgun/core/gui/GunSmithTableMenu.java` 与 `client/src/.../client/gui/screen/GunSmithTableScreen.java` 仅是带 `@Deprecated(forRemoval = true)` 的空类，注释写明“Block相关内容拆到单独的模组”。
- CGC 仅保留配方数据层（`core/recipe/TableRecipe`、`TableIngredient`、`TableResult`、`ResourceApi.getTableRecipe` / `getAllTableRecipe`，配方类型 `table_recipe`），没有可供注入的工作台屏幕、分类流程或修饰属性目录。
- 本功能围绕 TaCZ 的 `GunSmithTableScreen.classifyRecipes()` 与 `AttachmentPropertyManager` 实现，CGC 无对应界面类，无法直接接到 CGC。是否面向承载工作台的扩展模组另议，本文档不研究适配方式。
