# F06 工作台页码显示

## 功能

- 枪械工作台标题改为“分类名 (第X页-共Y页)”，每页 6 个配方，总数按当前分类过滤后的配方列表计算。
- 分类为空或没有配方时显示 `- (第0页-共0页)`；TaCZ 原本在无分类时跳过标题绘制，这里补充绘制灰色占位标题。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/client/gunsmith/GunSmithPageInfo.java`：标题文本生成，翻译键 `gui.taczaddon.gun_smith_table.page_index`。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/GunSmithTablePageInfoMixin.java`：修改 `GunSmithTableScreen#render` 的标题 `drawString` 参数，并在无分类时于 TAIL 补画标题。
- 语言文件：`src/main/resources/assets/taczaddon/lang/zh_cn.json`、`en_us.json`。

## 当前状态

- TaCZ addon 1.2.0 已实现，纯客户端显示，无配置开关。

## 能否接到 CGC

**结论：无法直接接入 CGC（阻塞）。**

- 标题绘制注入点是 TaCZ `GunSmithTableScreen.render`，所读分类/页码/配方列表均为 TaCZ 界面私有字段；CGC 本体已移除枪械工作台界面（`client/gui/screen/GunSmithTableScreen` 为空壳，方块内容拆到单独的模组），无对应界面可注入。
- 因此本功能无法直接接到 CGC；是否面向承载工作台的扩展模组另议，暂不研究适配方式。
