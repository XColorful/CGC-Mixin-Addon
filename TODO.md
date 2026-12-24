# TODO

CGC Mixin Addon（上游基线：TaCZ addon 1.2.0-hotfix2）功能统计与 CGC 接入评估。

状态说明：

- **⚠️ 待办**：尚未在 CGC Mixin Addon 实现；CGC 侧具备对应结构，可通过 CGC 公开 API/事件或 Mixin CGC 内部实现接入。
- **✅ 已完成**：已在 CGC Mixin Addon 实现并合入 `core1.20.1`；测试进度、待测试项与兼容测试搁置情况见 `TESTING.md` 与 `docs/branches/<分支名>.md`（当前：[feat/todo-batch](docs/branches/feat-todo-batch.md)）。
- **✅ CGC 已内置**：CGC 本体已提供等价功能，无需迁移。
- **❌ 阻塞**：不能直接接到 CGC，已在文档中留下说明，暂不研究适配方式。
- **❌ 不适用**：仅服务于 TaCZ 版本适配，不属于 CGC 迁移范围。

每个功能的详细说明、源码位置与接入判断见 `docs/todo/` 下对应文档。

## 枪械工作台

> CGC 本体已移除枪械工作台方块与界面（`GunSmithTableMenu` / `GunSmithTableScreen` 为空壳并标记 `@Deprecated(forRemoval = true)`），仅保留配方数据层（`TableRecipe` 等）。下列工作台功能均无法直接接到 CGC。

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F01 | [配件属性筛选](docs/todo/F01-property-filter.md) | ❌ 阻塞 | 枪械工作台按配件加成属性筛选配方（下拉框） |
| F02 | [材料 Tooltip 与 JEI 跳转](docs/todo/F02-ingredient-jei.md) | ❌ 阻塞 | 工作台材料显示物品 Tooltip，左键点击跳转 JEI 配方 |
| F03 | [浏览位置记忆](docs/todo/F03-browse-memory.md) | ❌ 阻塞 | 记住工作台分类、配方、页码与属性筛选，下次打开恢复 |
| F04 | [SHIFT 批量制作](docs/todo/F04-batch-craft.md) | ❌ 阻塞 | SHIFT 批量制作（上限可配），含服务端事务与失败回滚 |
| F05 | [附近容器 / 存储网络取料](docs/todo/F05-workbench-external-sources.md) | ❌ 阻塞 | 工作台从附近容器、精妙存储网络、Create Storage 网络读取材料制作 |
| F06 | [页码显示](docs/todo/F06-page-info.md) | ❌ 阻塞 | 工作台标题显示当前页码与总页数 |
| F07 | [制作完成 Toast](docs/todo/F07-craft-toast.md) | ❌ 阻塞 | 制作完成后弹出物品 Toast，显示制作次数与总数量 |
| F08 | [工作台制作解锁配件](docs/todo/F08-attachment-unlock.md) | ❌ 阻塞 | 游戏规则开启后，用工作台配方为手持枪械解锁指定配件；改装界面未解锁配件置灰 |

## 配件改装

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F09 | [liberateAttachment 游戏规则](docs/todo/F09-liberate-attachment.md) | ✅ 已完成 | 开启后任何枪械可与所有适用配件交互，无视玩家物品栏 |
| F10 | [改装界面外部配件来源](docs/todo/F10-refit-external-sources.md) | ✅ 已完成 | 改装界面读取随身精妙背包、附近容器与存储网络配件，直接安装替换 |
| F11 | [配件 Tooltip 属性差值](docs/todo/F11-attachment-tooltip-detail.md) | ✅ 已完成 | 主手持枪时，在配件 Tooltip 中显示属性变化差值 |
| F12 | [配件 Tooltip 支持枪械数量上限](docs/todo/F12-attachment-tooltip-gun-limit.md) | ❌ 阻塞 | 限制配件 Tooltip 中显示的支持枪械数量 |

## 其他玩法

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F13 | [近战枪械](docs/todo/F13-melee-gun.md) | ✅ 已完成 | 配置指定 GunId 的枪械，开火动作替换为近战 |
| F14 | [换弹时开火](docs/todo/F14-shoot-while-reload.md) | ✅ 已完成 | 换弹中仍有可立即发射弹药时，可直接开火并中断换弹 |
| F15 | [TAB + 滚轮快速切枪](docs/todo/F15-quick-swap-gun.md) | ✅ 已完成 | 按住可配置按键滚动滚轮，切换物品栏中的其他枪械 |
| F16 | [取消收枪后摇](docs/todo/F16-fast-swap.md) | ✅ 已完成 | 取消切枪时的收枪动画与后摇等待 |
| F17 | [第三人称瞄准自动切第一人称](docs/todo/F17-aim-camera.md) | ✅ CGC 已内置 | 第三人称瞄准时自动切换到第一人称，停止瞄准后恢复（含越肩视角兼容） |
| F18 | [弹药盒批量收集](docs/todo/F18-ammo-box-collect.md) | ✅ 已完成 | 物品栏内对弹药盒 SHIFT+右键，批量收集可用弹药 |
| F19 | [容器界面相关物品高亮](docs/todo/F19-item-relation-highlight.md) | ✅ 已完成 | 悬停枪械 / 弹药 / 弹药盒 / 配件时，高亮存在使用关系的其他物品 |
| F20 | [滑铲开火](docs/todo/F20-slide-shoot.md) | ✅ 已完成 | 实体带有 `slide` 标签时，射击前清零冲刺时间以允许开火 |
| F21 | [moveslikemafuyu 爬行禁用](docs/todo/F21-no-crawl-compat.md) | ❌ 阻塞 | 加载 moveslikemafuyu 时取消 TaCZ 的爬行 tick |

## 弹药来源与模组兼容

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F22 | [精妙系列兼容](docs/todo/F22-sophisticated-compat.md) | ✅ 已完成 | 精妙背包 / 精妙存储作为弹药来源、取料来源与存储网络来源，参与 HUD 与实际消耗 |
| F23 | [Create Storage 兼容](docs/todo/F23-createstorage-compat.md) | ✅ 已完成 | Create Storage 1.2.7 随身背包、胸甲槽与 Curios 背包作为弹药与材料来源 |
| F24 | [Curios 弹药来源](docs/todo/F24-curios-compat.md) | ✅ 已完成 | Curios 槽位中的兼容弹药参与检测与消耗 |
| F25 | [Beyond Integration 兼容](docs/todo/F25-beyond-compat.md) | ❌ 阻塞 | 兼容 Beyond Integration 的联网弹药缓存、HUD 计数、消耗与开火守卫 |

## 基础设施 / 其他

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F26 | [TaCZ 多版本适配与能力探测](docs/todo/F26-tacz-version-compat.md) | ❌ 不适用 | 适配 TaCZ 1.1.8-hotfix* 与 1.2.0-hotfix*，按结构探测禁用不兼容功能 |
| F27 | [数据驱动锻造台配方](docs/todo/F27-data-driven-smithing.md) | ❌ 阻塞 | 注册 `taczaddon:gun_smithing` 锻造配方并向 NBT 写入 `CombinedItems`（未完成） |
