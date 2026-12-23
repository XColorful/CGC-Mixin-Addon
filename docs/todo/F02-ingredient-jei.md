# F02 工作台材料 Tooltip 与 JEI 配方跳转

## 功能

- 在枪械工作台中悬停配方材料图标时，显示该物品的原版 Tooltip（材料会按 TaCZ 的轮换规则显示当前帧实际渲染的物品）。
- 左键点击材料图标，打开 JEI 配方界面并定位到该物品作为产物（OUTPUT）的配方。
- 仅在检测到可用 JEI API 时启用跳转；JEI API 结构不符或链接失败时只禁用该跳转，不影响工作台本身。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/GunSmithTableIngredientInteractionMixin.java`：Mixin 注入 `GunSmithTableScreen`；重定向 `renderIngredient` 中的 `GuiGraphics.renderFakeItem` 捕获本帧材料与坐标；在 `render` TAIL 绘制 Tooltip；通过 `GunSmithIngredientScreenAccess` 暴露释放坐标处理。
- `src/main/java/com/mafuyu404/taczaddon/mixin/AbstractContainerScreenMixin.java`：`mouseReleased` 转发到 `GunSmithIngredientScreenAccess`。
- `src/main/java/com/mafuyu404/taczaddon/client/gunsmith/GunSmithIngredientInteractionState.java`：帧内材料登记与命中检测。
- `src/main/java/com/mafuyu404/taczaddon/client/gunsmith/GunSmithIngredientScreenAccess.java`：界面访问接口。
- `src/main/java/com/mafuyu404/taczaddon/compat/jei/JeiCompat.java`：JEI 可选边界；用 `ApiShapeProbe` 校验 `IJeiRuntime` 结构（`getIngredientManager`、`getRecipesGui`、`getJeiHelpers`），链接失败熔断。
- `src/main/java/com/mafuyu404/taczaddon/compat/jei/JeiPlugin.java`：JEI 插件，`onRuntimeAvailable` 保存 `IJeiRuntime`，`showRecipes` 以 `RecipeIngredientRole.OUTPUT` 创建焦点并打开配方界面。
- `src/main/java/com/mafuyu404/taczaddon/event/SetupEvent.java`：客户端初始化 `JeiCompat.init()`。

## 当前状态

- TaCZ addon 1.2.0 已实现，客户端功能，无配置开关。
- 可选依赖 JEI；`mods.toml` 声明 `jei` 为客户端可选依赖，真实可用性由运行时结构探测决定。

## 能否接到 CGC

**结论：无法直接接入 CGC（阻塞）。**

- 材料交互挂载在 TaCZ `GunSmithTableScreen.renderIngredient` / 配方材料渲染上，而 CGC 本体已移除枪械工作台界面（`client/gui/screen/GunSmithTableScreen` 为空壳，注释注明方块内容拆到单独的模组），CGC 无对应工作台屏幕可注入。
- JEI 侧：按 CGC 文档 `docs/wiki/developer/Mod compat framework.md`，CGC 截至 26.12.43 尚未兼容 JEI（“需添加 JEI 物品注册”“CGC 尚未实现生存模式配方”），CGC 内部也没有工作台材料列表需要 JEI 跳转。
- 因此本功能无法直接接到 CGC；是否面向承载工作台的扩展模组另议，暂不研究适配方式。
