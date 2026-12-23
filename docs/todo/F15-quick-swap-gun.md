# F15 TAB + 滚轮快速切枪

## 功能

- 新增可配置按键“快速切枪”（默认 TAB，分类 `key.categories.taczaddon`）。非界面状态下按住该键并滚动鼠标滚轮，将主手枪械切换为物品栏中其他枪械。
- 按键按下时收集物品栏中所有枪械的 GunId 列表；滚轮按该列表顺序循环，找到目标枪械所在槽位后请求服务端与主手物品交换位置（不改变快捷栏选中槽位）。
- 切换请求由服务端执行：校验槽位后交换目标槽与当前选中槽的物品；滚轮事件被取消，避免同时触发原版快捷栏切换。
- 退出世界时清空暂存的枪械列表。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/client/input/KeyBindings.java`：注册 `SWITCH_GUN_KEY`（默认 TAB）。
- `src/main/java/com/mafuyu404/taczaddon/client/input/GunSwitchInput.java`：收集枪械列表、按滚轮循环选择目标槽位并发包。
- `src/main/java/com/mafuyu404/taczaddon/event/ClientEvent.java`：监听 `InputEvent.Key` 与 `InputEvent.MouseScrollingEvent`。
- `src/main/java/com/mafuyu404/taczaddon/network/SwitchGunPacket.java`、`network/server/SwitchGunHandler.java`：切枪请求与服务端槽位交换。
- `src/main/java/com/mafuyu404/taczaddon/event/ClientSyncedConfigEvents.java`：退出世界时重置列表。
- 语言文件：`key.taczaddon.switch_gun.desc`、`key.categories.taczaddon`。

## 当前状态

- TaCZ addon 1.2.0 已实现，双端功能；无配置项开关（按键可在原版控制中修改）。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：Addon 自有按键 / Forge 客户端事件与网络包 + CGC 物品 API）：

- 该功能基本不依赖本体内部逻辑：按键注册与输入事件可用 Forge/平台机制（与 TACZ-addon 一样），切换请求可用 Addon 自有通道，或使用 CGC `INetworkAdapter` / `IMessage`；服务端交换槽位只涉及原版玩家物品栏。
- 识别枪械使用 CGC 公开物品 API 即可：`IGunGetter.fromItemStack`、`IGun` / `IGunDataAccess`（读取枪械物品），配置读取可用 CGC `IModConfigSpecBuilder` 或 Addon 自有配置。
- 无需 Mixin CGC 内部类。
