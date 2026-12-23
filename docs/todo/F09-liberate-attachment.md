# F09 liberateAttachment 游戏规则

## 功能

- 新增游戏规则 `liberateAttachment`（默认关闭）。开启后任意枪械可与所有适用配件交互，与玩家物品栏拥有哪些配件无关。
- 改装界面在开启时显示“解放目录”：真实选中的枪械 + 从当前公共配件索引构造的兼容候选配件（由参数校验），不再要求玩家持有配件。
- 客户端点击候选配件改为发送“配件 ID 安装”请求，服务端校验游戏规则、枪械、配件适用性与（若同时启用解锁模式）解锁状态后安装到枪械并刷新界面。
- 服务端包装 TaCZ 原生改装 / 卸配件网络消息，在服务端线程先执行 Addon 校验；解放模式下卸配件由 Addon 在服务端完成。
- 游戏规则变化与玩家登录时把状态同步给客户端。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/rule/RuleRegistry.java`：注册 `liberateAttachment`，变化时广播状态。
- `src/main/java/com/mafuyu404/taczaddon/network/ServerPolicySync.java`、`LiberateAttachmentStatePacket.java`、`client/refit/ClientLiberateAttachmentHandler.java`、`client/config/ClientSyncedConfig.java`：状态同步与客户端缓存。
- `src/main/java/com/mafuyu404/taczaddon/refit/LiberateAttachmentService.java`：用 TaCZ 当前公共配件索引构建兼容候选目录、创建 `VirtualInventory`、安装 / 卸载逻辑。
- `src/main/java/com/mafuyu404/taczaddon/refit/LiberatedRefitService.java`：包装原生改装 / 卸配件消息处理。
- `src/main/java/com/mafuyu404/taczaddon/client/refit/LiberatedRefitClientService.java`：客户端发送配件 ID 安装请求。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/GunRefitScreenMixin.java`：改装界面在解放模式下替换传入的物品栏。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/ClientMessageRefitGunMixin.java`、`ClientMessageRefitGunAccess.java`、`ClientMessageUnloadAttachmentMixin.java`、`ClientMessageUnloadAttachmentAccess.java`：包装 TaCZ 原生改装 / 卸载消息的 `enqueueWork`。
- `src/main/java/com/mafuyu404/taczaddon/network/LiberateAttachmentInstallPacket.java`、`network/server/LiberateAttachmentInstallHandler.java`：解放安装请求与服务端处理。
- `src/main/java/com/mafuyu404/taczaddon/storage/VirtualInventory.java`：虚拟物品栏（含接收槽）。

## 当前状态

- TaCZ addon 1.2.0 已实现，双端功能；客户端状态在退出世界时重置为安全默认值。
- 依赖 TaCZ `GunRefitScreen`、`ClientMessageRefitGun`、`ClientMessageUnloadAttachment` 与 `IGun` 配件接口。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：Mixin CGC 改装界面与服务端改装消息 + CGC 物品 API）：

- CGC 保留完整改装界面与网络消息：`core/.../client/gui/screen/GunRefitScreen.java`（带 `create()` 注入点与 `IGunRefitScreen` 接口，见 `client/api/gui/screen/refit/IGunRefitScreen.java` 注释）、`client/gui/screen/refit/InventoryAttachmentSlot.java`、服务端 `core/network/message/shooter/C2SMessageShooterRefit_install.java` / `C2SMessageShooterRefit_unload.java`。
- CGC 公开物品 / 资源 API 可用于构建解放目录与安装校验：`IGun.canInstallAttachment(ItemStack, ItemStack)`、配件安装 / 卸载接口（`IGun` / `IGunAttachmentDataAccess`）、`IAttachment` / `AttachmentCategory`、`ResourceApi` 配件索引（`ResourceApi.getAttachmentIndexInstance` / 资源实例）。游戏规则可用 Forge 机制自定义（如同 TACZ-addon），配置与网络可用 CGC `IModConfigSpecBuilder` / `INetworkAdapter` / `IMessage` 或 Addon 自有通道。
- 需要在 CGC 侧注入的点：改装界面候选目录 / 安装按钮回调、服务端改装与卸载消息（对应 TaCZ 的 `ClientMessageRefitGun` / `ClientMessageUnloadAttachment`）。CGC 未提供“自由安装”开关，功能本身需要在 Addon 实现。
- 另注意：若同时迁移 F08（解锁模式），其数据模型也需 Addon 自行定义；CGC 的 `hasAttachmentLock` 为整枪布尔锁，语义不同。
