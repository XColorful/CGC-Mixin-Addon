[English](#English)

# 功能说明
> wiki 版本：`0.0.0`.2

本模组需要与 [Custom Gun Continued](https://github.com/XColorful/Custom-Gun-Continued) 一同安装，且服务端与客户端都需要安装本模组。

配置项见[通用配置](https://github.com/XColorful/CGC-Mixin-Addon/wiki/Common-config)与[客户端配置](https://github.com/XColorful/CGC-Mixin-Addon/wiki/Client-config)。

## 功能列表

| 编号 | 功能 | 说明 |
| --- | --- | --- |
| F09 | `liberateAttachment` 游戏规则 | `/gamerule liberateAttachment true` 后，任何枪械可与公共配件索引中的全部适用配件交互，无视玩家物品栏；替换/卸下的配件返还物品栏，满时掉落 |
| F10 | 改装界面外部配件来源 | 改装界面读取随身精妙背包、Create Storage 背包、附近容器与通用能力的配件并直接安装替换；受 `enableContainerReader` 与 `containerScanRadius` 控制 |
| F11 | 配件 Tooltip 属性差值 | 主手持枪时，在配件 Tooltip 中显示属性变化值与百分比 |
| F13 | 近战枪械 | 配置指定 GunId 的枪械在未瞄准时开火转为近战 |
| F14 | 换弹时开火 | 换弹中仍有可立即发射弹药时，开火中断换弹并立即射击 |
| F15 | TAB + 滚轮快速切枪 | 按住可配置按键时滚动滚轮，在物品栏中的枪械之间切换 |
| F16 | 取消收枪后摇 | 服务端与客户端均开启 `enableFastSwapGun` 时跳过收枪动画与延迟 |
| F18 | 弹药盒批量收集 | 生存或创造模式物品栏界面对弹药盒 SHIFT + 右键批量收集背包内匹配弹药；支持无限供弹与容量随等级/配置扩容 |
| F19 | 容器界面相关物品高亮 | 悬停枪械、弹药、弹药盒或配件时高亮存在使用关系的物品；精妙系列界面走独立配置 |
| F20 | 滑铲开火 | 实体带有 `slide` 标签时，射击前清零疾跑时间以允许开火 |
| F22 | 精妙系列兼容 | 需安装 Sophisticated Backpacks；其背包作为弹药来源、改装界面来源，并同步 HUD 备弹 |
| F23 | Create Storage 兼容 | 仅 `fxntstorage` 版本 `1.2.7` 且 API 结构探测通过时启用，随身背包作为弹药与配件来源 |
| F24 | Curios 弹药来源 | 需安装 Curios 5.x；Curios 槽位中的兼容弹药计入备弹并可被实际扣除 |

## 兼容性说明

- 外部弹药扣除顺序：原版背包 → 精妙背包 → Create Storage → Curios
- 第三方模组未安装或 API 结构不符时仅禁用对应兼容，不影响其他功能

# English
> wiki version: `0.0.0`.2

This mod requires [Custom Gun Continued](https://github.com/XColorful/Custom-Gun-Continued) and must be installed on both the server and the client.

See [Common config](https://github.com/XColorful/CGC-Mixin-Addon/wiki/Common-config#English) and [Client config](https://github.com/XColorful/CGC-Mixin-Addon/wiki/Client-config#English) for configuration options.

## Features

| ID | Feature | Description |
| --- | --- | --- |
| F09 | `liberateAttachment` gamerule | When enabled with `/gamerule liberateAttachment true`, any gun can interact with all compatible attachments from the public attachment index regardless of inventory; replaced/removed attachments are returned to the inventory or dropped when full |
| F10 | External attachment sources in refit screen | Read attachments from carried Sophisticated Backpacks, Create Storage backpacks, nearby containers and generic capabilities, then install/replace directly; controlled by `enableContainerReader` and `containerScanRadius` |
| F11 | Attachment tooltip stat diff | Show stat change values and percentages in attachment tooltips while holding a gun in the main hand |
| F13 | Melee guns | Configured Gun IDs perform a melee action instead of firing while not aiming |
| F14 | Shoot while reloading | Shooting interrupts a tactical reload when the gun still has immediately fireable ammunition |
| F15 | TAB + scroll wheel quick gun switch | Hold the configurable key and scroll the wheel to switch between guns in the inventory |
| F16 | Fast swap | Skip the put-away animation and delay when both server and client enable `enableFastSwapGun` |
| F18 | Ammo box batch collection | SHIFT + right-click an ammo box in the survival or creative inventory screen to collect matching ammo from the inventory; supports infinite feed and capacity scaling by box level/config |
| F19 | Container item relation highlight | Highlight related items while hovering guns, ammo, ammo boxes or attachments; Sophisticated screens use a separate option |
| F20 | Slide shooting | Entities with the `slide` tag have their sprint time cleared before firing |
| F22 | Sophisticated compatibility | Requires Sophisticated Backpacks; backpack ammo counts toward HUD reserve and can be consumed, and backpacks are external refit sources |
| F23 | Create Storage compatibility | Only enabled when `fxntstorage` version `1.2.7` and API structure checks pass; carried backpacks serve as ammo and attachment sources |
| F24 | Curios ammo source | Requires Curios 5.x; compatible ammo in Curios slots counts toward reserve and can be consumed |

## Compatibility notes

- External ammo consumption order: vanilla inventory → Sophisticated Backpacks → Create Storage → Curios
- When a third-party mod is missing or its API structure does not match, only that integration is disabled
