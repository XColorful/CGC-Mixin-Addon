# 分支处理记录：feat/todo-batch

> 本文件保存 `feat/todo-batch` 分支的处理记录、待测试项、测试状态与 PR 进度。
> 后续测试与 PR 进展请直接更新本文件，不要只留在对话记录中。
> 游戏内测试主清单见根目录 [TESTING.md](../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Addon.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feat/todo-batch`
- 基线：`core1.20.1`（`bd75949 Add TaCZ addon feature assessment docs and TODO index`）
- 范围：`TODO.md` 中「可接入 CGC（待办）」的全部 13 项
- 提交数：13 个（每项功能 1 个 commit）
- 编译验证：每个 commit 前执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava --offline`，均为 `BUILD SUCCESSFUL`
- 运行时验证：2026-12-23 用户完成首轮游戏内测试（客户端 + 专用服务端），日志已检查；发现 2 个 Mixin 注入失败并已修复，修复后待重测。已通过的手动项见 `TESTING.md` 中 `[x]`，日志侧验证见下节日志验证记录
- 新增 AI 标记：`@PureAiGenerated` 231 处、`@NeedHumanReview` 231 处（统计范围 `bd75949..HEAD`）
- 网络协议：Addon 通道协议号提升至 `"5"`；客户端与服务端必须同时更新模组
- 推送状态：已推送 `feat/todo-batch` 至 origin
- PR 状态：已合并 https://github.com/XColorful/CGC-Mixin-Addon/pull/1（合并提交 `c161bdd`，已合入 `core1.20.1`）

## 架构整理与日志验证记录（2026-12-23）

### 架构整理

- `core` 模块按 CGC 结构拆分：通用/服务端/共享代码位于 `dev.xcolorful.cgcmixin.addon.core.*`（`api`、`command`、`compat`、`config`、`event`、`feature`、`network`、`rule`），客户端代码位于 `dev.xcolorful.cgcmixin.addon.client.*`（`command`、`compat`、`config`、`event`、`feature`、`gui`、`input`），根包仅保留 `CgcmAddon`
- `forge-compat` 通用 Mixin 移至 `dev.xcolorful.cgcmixin.addon.forge.mixin.*`，客户端 Mixin 移至 `dev.xcolorful.cgcmixin.addon.forgeclient.mixin.*`；`cgcmaddon.mixins.json` / `cgcmaddonclient.mixins.json` 的 `package` 已同步更新
- `ai-generation-convention` skill 已补充上述包结构与 `core.api.annotation` 包名说明
- 整理后 `:forge-compat:compileJava --offline` 为 `BUILD SUCCESSFUL`

### 日志检查结果（日志由 Agent 检查，对应条目不再列入 TESTING.md）

- 日志位置：客户端 `D:\Temp-File\debug.log`；专用服务端 `E:\Software\Minecraft\1.20.1test\logs\debug.log` / `latest.log`
- 专用服务端启动：`cgcmaddon-0.0.0-forge-1.20.1.jar` 正常加载，生成/读取 `cgcmaddon-common.toml`，服务端 Mixin 配置注册无异常，无 addon 相关崩溃（日志中的 `tacz:workbench_*` advancement/recipe 错误与 `customgun:null` particle 警告属于旧包资源，与本模组无关）
- 连接与配置同步：客户端与服务端连接握手正常；服务端日志出现 `[cgcmaddon-debug] cgcmaddon config sync sent to XiaoColorful`、`cgcmaddon status` 输出与 `slide` 标签切换结果，客户端收到配置同步
- 日志中发现 2 个 Mixin 注入失败（已修复，待重测验证）：
  1. `cgcmaddonclient.mixins.json:gui.tooltip.ClientAttachmentTooltipMixin`：`@Inject` handler descriptor 不匹配（缺少 `CallbackInfo` 参数），已补 `CallbackInfo ci`（F11）
  2. `cgcmaddonclient.mixins.json:ammo.LocalShooterShootAmmoMixin`：`@Redirect` handler 的 `static` 修饰符与实例目标不匹配，已改为实例方法（F14）
- 兼容状态：日志 `status` 显示 `curios=false, sophisticatedBackpacks=false, createStorage=false`，F22/F23/F24 未安装对应模组，相关兼容测试搁置
- 仍待复测的日志侧项：修复后的 2 个 Mixin 注入成功、所有其余新增 Mixin 无警告、断线 fail-closed 重置、客户端资源索引就绪

### 第二轮测试反馈与修复（2026-12-23 晚）

- 弹药盒 SHIFT + 右键在创造模式物品栏无效：补充 `CreativeModeInventoryScreenMixin`（仅拦截玩家物品栏槽位，创造物品标签槽位不参与），并保留生存 `InventoryScreenMixin`；`AmmoBoxCollectService` 同步当前菜单
- 配件 Tooltip 属性差值全部显示灰色：`AttachmentTooltipDiffService` 原本对整行应用 `GRAY` 样式，现改为属性名灰色、数值按增减分别使用绿色 `#55FF55` / 红色 `#FF5555`
- 解放模式退配件背包满时客户端阻止发送：`GunRefitScreenLiberateMixin` 拦截 `_onUnloadButtonPress`，在解放模式下跳过 `getFreeSlot() == -1` 直接发送卸配件消息，由服务端 `handleNativeUnload` 掉落配件
- 测试清单：移除无法手动复现的“服务端关闭保持原版收枪”等仅配置翻转项；日志已验证的配置同步项勾选；补偿 TACZ 官包整数属性示例（`oem_barrel_cannon` 的 `rpm.addend=-115`、`ammo_mod_he`/`ammo_mod_fmj`）
- 资产审计：两个仓库均未包含 `.ogg`/`.wav`/贴图/模型等原项目资产，仅有项目作者自制的 `logo.png`（非原项目美术资产），后续不引入新的美术或音效资产；README 与 ai-generation skill 补充“不包含原美术、音效等资产”约束
- 以上修复仅通过编译，待下一轮游戏内复测
- 2026-12-23 晚复测反馈：生存模式弹药盒 SHIFT + 右键通过；创造模式失败，原因是创造物品栏槽位的 `Slot.index` 不可靠且服务端按菜单槽位查找，改为客户端发送 `slot.getSlotIndex()`（创造物品栏 SlotWrapper 已代理到目标槽位）、服务端按 `Inventory` 索引收集；存入音效改为 `ServerPlayer#playNotifySound`（原 `playSound` 因排除自身而听不到，使用原版 `SoundEvents.BUNDLE_INSERT`，不新增资产）
- 2026-12-23 晚：按用户要求把根 `TESTING.md` 中所有已勾选 `[x]` 项移出，只保留待测试项；已测试状态保存在本节与上方“已测试通过项”
- 2026-12-23 晚复测反馈：解放模式满背包退配件仍未掉落（无掉落物）。原因是创造模式下 `Inventory#add` 对满背包溢出会静默清空物品并返回 true，`!inventory.add` 分支不会触发掉落；已改为先检查 `getFreeSlot()`，满时直接 `player.drop`，并同步修复解放安装替换与 F10 外部来源替换的旧配件返还路径
- 2026-12-23 晚：两个仓库 `ai-generation-convention` 补充规则：根 `TESTING.md` 中已勾选通过的条目需移出并归档到分支文档，根清单只保留未测试项

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | `49d6552` | F20 | 滑铲开火 | `SlideShootService`；`LivingShooterShootMixin`、`LocalShooterShootMixin` 开火前清零冲刺时间 |
| 2 | `95fcb17` | F16 | 快速切枪 | `FastSwapService`、`CgcmConfig` / `CgcmClientConfig` / `ClientSyncedConfig`；收枪时间归零与动画跳过 Mixin |
| 3 | `91196e5` | F14 | 换弹时开火 | `ShootWhileReloadService`、`ClientShootWhileReloadService`；`LivingShooterShootReloadMixin`、`LocalShooterShootReloadMixin`；客户端同步字段与换弹中断动画 |
| 4 | `f10677c` | F15 | TAB + 滚轮快速切枪 | `KeyBindings`、`GunSwitchInput`、`SwitchGunPacket`；键位与语言文件 |
| 5 | `e20972d` | F18 | 弹药盒批量收集 | `AmmoBoxCollectService`、`AmmoBoxCollectPacket`、`InventoryScreenMixin`；弹药盒 Tooltip |
| 6 | `e5fc5af` | F13 | 近战枪械列表 | `MeleeGunService`；`LocalShooterShootMeleeMixin` |
| 7 | `d5b20ff` | F19 | 容器相关物品高亮 | `ItemRelationHelper`、`SophisticatedStorageClientCompat`、`AbstractContainerScreenMixin` |
| 8 | `790a57b` | F11 | 配件 Tooltip 属性差值 | `AttachmentTooltipDiffService`、`ClientAttachmentTooltipMixin`；中英文语言键 |
| 9 | `f744989` | F24 | Curios 弹药来源 | `CuriosCompat`、`ExternalAmmoSource` / `ExternalAmmoService`、`CuriosAmmoSource`；弹药查询/扣除/HUD Mixin |
| 10 | `25e0294` | F22 | 精妙背包弹药来源 | `SophisticatedBackpacksCompat`、`ClientSophisticatedBackpackCache`、`SophisticatedBackpackSyncPacket`、`SophisticatedBackpackSyncEvents`、`SophisticatedBackpacksAmmoSource`；协议号 `"3"` |
| 11 | `3ba78e1` | F23 | Create Storage 兼容 | `CreateStorageCompat`、`CreateStorageAmmoSource` |
| 12 | `1d0f412` | F09 | liberateAttachment 游戏规则 | `RuleRegistry`、`LiberateAttachmentService`、`LiberatedRefitClientService`、`LiberatedAttachmentSlot`、`LiberateAttachmentInstallPacket`；`GunRefitScreenLiberateMixin`、`RefitInstallMessageMixin`、`RefitUnloadMessageMixin`；配置同步字段与协议号 `"4"` |
| 13 | `07d0dcb` | F10 | 改装界面外部配件来源 | `RefitExternalSourceService`、`RefitExternalCandidate`、`RefitSourceLocator`、`RefitSourceRefreshRequestPacket`、`RefitSourceSnapshotPacket`、`RefitExternalInstallPacket`、`ClientRefitExternalState`、`RefitDisplayEntry`；`GunRefitScreenLiberateMixin` 合并候选显示；`CgcmConfig` 附近容器配置；协议号 `"5"` |

## 待测试项与测试状态

> 状态说明：`[ ]` 未测试 / 待测试；`[x]` 已测试通过；`[!]` 测试失败（请在条目下附现象）。
> 以下为分支创建时的原始测试清单备份；后续测试通过项、第二轮修复与最终状态见本文件后文归档与根目录 `TESTING.md`。

### 公共基础设施

- [ ] 客户端与服务端同时安装本分支构建产物，协议号 `"5"` 可正常握手进服；单侧旧版本被拒绝
- [ ] 首次启动生成 `cgcmaddon-common.toml` 与 `cgcmaddon-client.toml`，配置项可读取/重载
- [ ] 服务端配置同步：登录、切换维度、重生、`/reload` 后收到 `ServerFeatureConfigSyncPacket`
- [ ] 退出世界/断开连接后客户端策略与外部来源缓存重置为安全默认值（fail-closed）
- [ ] 专用服务端启动不因客户端类/客户端 Mixin 崩溃
- [ ] 所有新增 Mixin 目标方法运行时注入成功，无 Mixin 警告或注入失败导致功能静默失效

### F20 滑铲开火（`49d6552`）

- [ ] 实体带 `slide` 标签且处于滑铲状态时，射击前冲刺时间被清零，可正常开火
- [ ] 服务端 `sprintTimeS` 与客户端 `SPRINT_TIME_KEY` 双端行为一致，无不同步/回弹
- [ ] 普通移动/非滑铲状态不产生误触发
- [ ] 其他依赖冲刺时间的机制未被异常影响

### F16 快速切枪（`95fcb17`）

- [ ] 服务端与客户端 `enableFastSwapGun` 均为 true 时，切枪跳过收枪动画与后摇延迟
- [ ] 服务端关闭或客户端未收到同步时保持原版收枪行为
- [ ] 服务端重载配置后客户端状态及时更新
- [ ] 退出世界后重新进入新服务器不会沿用上一服务器设置

### F14 换弹时开火（`91196e5`）

- [ ] 战术换弹期间枪内仍有可立即发射弹药时开火可中断换弹并立即射击
- [ ] 客户端换弹相关动画被移除，不残留换弹动作
- [ ] 弹匣为空 / 背包直读枪械 / 无弹药时不会错误中断换弹
- [ ] 服务端与客户端 `enableShootWhileReloading` 开关分别关闭时行为正确
- [ ] 连续射击、半自动、全自动模式均验证无明显卡壳或状态残留

### F15 TAB + 滚轮快速切枪（`f10677c`）

- [ ] 按键分类与 `key.cgcmaddon.switch_gun.desc` 在键位界面中显示正确，语言文件无缺键
- [ ] 按住 TAB 时按记录顺序滚动滚轮，在物品栏中的枪械之间切换
- [ ] 物品栏只有一把/没有枪械时不发包、不异常
- [ ] 客户端滚轮事件被取消，不会同时触发原版快捷栏滚动
- [ ] 切换后服务端实际交换槽位，与客户端当前选中一致
- [ ] 断开连接后输入状态重置

### F18 弹药盒批量收集（`e20972d`）

- [ ] 物品栏界面对弹药盒 SHIFT + 右键可从背包收集匹配弹药
- [ ] 只收集匹配弹药类型的弹药；跳过其他弹药盒与不匹配物品
- [ ] 全类型 + 无限供弹创造弹药盒与普通弹药盒逻辑正确，容量随弹药盒等级与配置扩容
- [ ] 收集后物品栏/光标/容器菜单同步（`broadcastChanges`）与放入音效正常
- [ ] 快捷栏、副手、装备槽等特殊槽位行为不异常
- [ ] 弹药盒 Tooltip 正常显示 `tooltip.cgcmaddon.ammo_box`

### F13 近战枪械列表（`e5fc5af`）

- [ ] 客户端配置 `MeleeWeaponList` 中的 GunId 在未瞄准时开火转为近战
- [ ] 瞄准状态仍执行正常射击逻辑
- [ ] 列表为空或 GunId 非法时不产生异常
- [ ] 换弹/切枪/射击动画在近战模式下无异常卡死

### F19 容器相关物品高亮（`d5b20ff`）

- [ ] 普通容器界面悬停枪械/弹药/弹药盒/配件时，相关物品高亮正确
- [ ] 精妙背包 / 精妙存储界面走独立配置项，且 `enableShowItemRelation` 关闭时均不显示
- [ ] 精妙存储中不可访问的存储槽位不参与高亮
- [ ] 无对应关系的物品不高亮；空槽位/非容器界面不异常
- [ ] 高亮渲染不遮挡物品且不同容器尺寸下位置正确

### F11 配件 Tooltip 属性差值（`790a57b`）

- [ ] 主手持枪悬停配件时显示 13 项属性的变化值与百分比
- [ ] 同类别替换与空槽位安装两种基线都计算正确
- [ ] 整数属性不显示多余小数；百分比四舍五入为 0 时不显示
- [ ] 正负变化颜色（`0x55FF55` / `0xFF5555`）正确
- [ ] Tooltip 高度与换行在长文本/多属性时不重叠、不超过宽度
- [ ] `enableAttachmentDetail=false` 时不添加差值行
- [ ] 中英文语言键全部存在；未手持枪时不异常

### F24 Curios 弹药来源（`f744989`）

- [ ] 安装 Curios 5.x 后结构探测通过，Curios 槽位中的兼容弹药被计入备弹
- [ ] HUD 备弹数字包含 Curios 弹药，客户端射击前弹药判定允许开火
- [ ] 背包直读枪械开火实际扣除 Curios 弹药；弹匣枪换弹扣除 Curios 弹药
- [ ] 扣除顺序：原版背包 → 精妙背包 → Create Storage → Curios
- [ ] 扣除过程中第三方异常时保留已确认数量并停止，不重复扣除其他来源
- [ ] 未安装 Curios 或 API 结构不符时仅禁用 Curios 来源，不影响其他功能
- [ ] 非玩家实体 / 旁观者 / 离线玩家不产生异常
- [ ] 已知未覆盖路径：`IGunScriptBackCompat` 的 `reduceAmmoOnce` / `hasAmmoToConsume` 脚本接口未接外部弹药源，需确认是否需要补 Mixin

### F22 精妙系列兼容（`25e0294`）

- [ ] 安装 Sophisticated Backpacks 后反射结构探测通过；未安装或结构不符时仅禁用精妙来源
- [ ] 携带精妙背包中的兼容弹药计入 HUD 备弹（服务端快照同步延迟 ≤ 10 tick）
- [ ] 客户端动画/开火前弹药判定认可背包内弹药
- [ ] 实际开火/换弹从精妙背包扣除弹药，`saveInventory` 写回且背包内容同步到客户端
- [ ] 多个精妙背包、背包放入/取出、切换维度与重登后快照正确更新
- [ ] 背包弹药变化时同步包按需发送，内容不变不重复下发
- [ ] 无背包/Noop/不可交互背包被跳过；读取失败不影响原版弹药来源
- [ ] F10 改装界面可从携带精妙背包读取适用配件并安装
- [ ] 已知未实现/待确认：精妙 3.26 链接存储专用协议（修订号请求刷新、链接组去重）、精妙存储方块专用端点解析未实现；当前依赖 F10 通用 Forge `IItemHandler` 能力暴露，需用精妙 3.24 / 3.26 实机验证读写与高亮兼容性

### F23 Create Storage 兼容（`3ba78e1`）

- [ ] 仅 `fxntstorage` 版本 `1.2.7` 且 API 结构探测通过时启用；其他版本/结构禁赛且不崩
- [ ] 玩家物品栏与 Curios 槽位中的 Create Storage 背包作为弹药来源计入 HUD 与客户端判定
- [ ] 实际扣除后 `BlockEntityTag` 正确合并写回，保留背包无关设置与其他 NBT
- [ ] 只读查询不产生副作用、不修改真实物品 NBT
- [ ] F10 改装界面可从携带 Create Storage 背包读取并安装配件
- [ ] 已知未实现/待确认：存储控制器/存储接口网络专用绑定与过滤接口槽位映射未实现；附近方块目前仅通过通用 Forge 能力/原版 `Container` 扫描，需实机确认 Create Storage 方块暴露能力是否满足取料与配件来源需求

### F09 liberateAttachment 游戏规则（`1d0f412`）

- [ ] 新世界/已有世界 `/gamerule liberateAttachment` 可识别，默认 `false`
- [ ] 规则变化后所有在线玩家客户端状态同步（含在改装界面内实时刷新）
- [ ] 登录、切换维度、重生后正确同步规则状态；退出世界重置为 `false`
- [ ] 开启规则后改装界面显示公共配件索引中的全部兼容候选（按类别过滤、不含 `hideInGame`）
- [ ] 点击候选发送配件 ID 安装包，服务端校验规则/枪械/锁定/配件适用性后安装并刷新界面
- [ ] 替换下来的旧配件回收到玩家物品栏，满时掉落；弹匣配件触发退弹
- [ ] 开启规则后卸配件由 Addon 服务端处理，背包满时掉落、界面刷新
- [ ] 关闭规则时原生安装/卸配件流程不受影响；开启时拒绝原生虚拟槽位安装请求
- [ ] 多玩家/无权限命令/加锁枪械等边界行为正确（服务端仍校验规则与权限）
- [ ] 客户端候选来源在专用服务端/客户端资源加载完成后可用（需确认 `ResourceApi` 客户端索引）

### F10 改装界面外部配件来源（`07d0dcb`）

- [ ] `enableContainerReader=false` 时仅关闭附近容器，随身精妙/Create Storage 背包仍可用
- [ ] `containerScanRadius` 配置生效，扫描范围与 Y±1 限制符合预期
- [ ] 改装界面打开后周期刷新候选快照，候选内容不变时界面不闪烁/不重置分页状态
- [ ] 玩家物品栏配件与外部候选合并分页显示，每页数量与按钮位置正确
- [ ] 点击外部候选发送安装请求；服务端重新解析来源后校验槽位、配件 ID/类别再抽取
- [ ] 替换下来的旧配件返回玩家物品栏，满时掉落；弹匣配件触发退弹
- [ ] 安装失败时枪械快照可恢复且抽取物品归还来源；写回失败不声称已回滚并保留日志
- [ ] 候选上限 256 生效；快照与刷新请求在退出世界后清理
- [ ] 附近容器（箱子/桶/模组容器）与精妙、Create Storage 方块通过通用能力可读取
- [ ] 开启 F09 解放模式时外部安装请求被拒绝并刷新界面
- [ ] 已知待审查/简化：随身背包来源定位使用枚举序号而非第三方持久身份快照；事务后置步骤（事件/退弹/同步顺序）相比 TaCZ addon 有简化；F05 工作台取料仍为阻塞项未实现


## 已测试通过项（2026-12-23，由根 TESTING.md 移出）

### 公共基础设施（手动可测）
- [x] 首次启动后 `config/` 下生成 `cgcmaddon-common.toml` 与 `cgcmaddon-client.toml`，配置项可读取/重载
- [x] 服务端配置同步：登录、切换维度、重生、`/reload`、`/cgcmaddon debug sync` 后客户端行为随服务端配置更新（可用 `/cgcmaddonclient debug status` 查看）

### F16 快速切枪（`95fcb17`）
- [x] 服务端与客户端 `enableFastSwapGun` 均为 true 时，切枪跳过收枪动画与后摇延迟
- [x] 服务端重载配置或执行 `/cgcmaddon debug sync` 后客户端状态及时更新（日志已验证：`cgcmaddon config sync sent` 与客户端同步）
- [x] 退出世界后重新进入新服务器不会沿用上一服务器设置

### F14 换弹时开火（`91196e5`）
- [x] 战术换弹期间枪内仍有可立即发射弹药时开火可中断换弹并立即射击（可用 `/customgun debug setMagAmmo` 准备弹匣）
- [x] 客户端换弹相关动画被移除，不残留换弹动作
- [x] 弹匣为空 / 背包直读枪械 / 无弹药时不会错误中断换弹
- [x] 服务端与客户端 `enableShootWhileReloading` 开关分别关闭时行为正确
- [x] 连续射击、半自动、全自动模式均验证无明显卡壳或状态残留

### F15 TAB + 滚轮快速切枪（`f10677c`）
- [x] 按键分类与 `key.cgcmaddon.switch_gun.desc` 在键位界面中显示正确，语言文件无缺键
- [x] 按住 TAB 时按记录顺序滚动滚轮，在物品栏中的枪械之间切换
- [x] 物品栏只有一把/没有枪械时不发包、不异常
- [x] 客户端滚轮事件被取消，不会同时触发原版快捷栏滚动
- [x] 切换后服务端实际交换槽位，与客户端当前选中一致

### F18 弹药盒批量收集（`e20972d`）
- [x] 只收集匹配弹药类型的弹药；跳过其他弹药盒与不匹配物品
- [x] 弹药盒 Tooltip 正常显示

### F13 近战枪械列表（`e5fc5af`）
- [x] 客户端配置 `MeleeWeaponList` 中的 GunId（默认含 `tacz:type_82`、`tacz:type_83`）在未瞄准时开火转为近战
- [x] 瞄准状态仍执行正常射击逻辑
- [x] 列表为空或 GunId 非法时不产生异常/崩溃
- [x] 换弹/切枪/射击动画在近战模式下无异常卡死

### F19 容器相关物品高亮（`d5b20ff`）
- [x] 普通容器界面悬停枪械/弹药/弹药盒/配件时，相关物品高亮正确
- [x] 无对应关系的物品不高亮；空槽位/非容器界面不异常
- [x] 高亮渲染不遮挡物品且不同容器尺寸下位置正确

### F11 配件 Tooltip 属性差值（`790a57b`）
- [x] 主手持枪悬停配件时显示 13 项属性的变化值与百分比
- [x] Tooltip 高度与换行在长文本/多属性时不重叠、不超过宽度
- [x] 中英文语言键全部存在；未手持枪时不异常

### F09 liberateAttachment 游戏规则（`1d0f412`）
- [x] 新世界/已有世界 `/gamerule liberateAttachment` 可识别，默认 `false`
- [x] 点击候选发送配件 ID 安装包，服务端校验规则/枪械/锁定/配件适用性后安装并刷新界面
- [x] 替换下来的旧配件回收到玩家物品栏，满时掉落；弹匣配件触发退弹
- [x] 多玩家/无权限命令/加锁枪械等边界行为正确（服务端仍校验规则与权限）

### F10 改装界面外部配件来源（`07d0dcb`）
- [x] `containerScanRadius` 配置生效，扫描范围与 Y±1 限制符合预期
- [x] 玩家物品栏配件与外部候选合并分页显示，每页数量与按钮位置正确
- [x] 附近的箱子/桶可读取配件并安装
- [x] 开启 F09 解放模式时外部安装请求被拒绝并刷新界面

- 另：2026-12-23 晚确认弹药盒 SHIFT + 右键在生存模式通过；创造模式与存入音效问题进入下一轮修复。
### 2026-12-23 晚复测补充

### F18 弹药盒批量收集（`e20972d`）
- [x] 用 `/cgcmaddon debug give-ammo-box <ammo> 0` 与 `/cgcmaddon debug give-ammo <ammo>` 准备物品；物品栏中已有的弹药盒（生存模式背包/快捷栏，或创造模式物品栏「物品栏」页的背包/快捷栏；创造模式物品栏标签里的图标不算）SHIFT + 右键可从背包收集匹配弹药
- [x] 全类型 + 无限供弹创造弹药盒与普通弹药盒逻辑正确，容量随弹药盒等级（`give-ammo-box` 的 `level`）与配置扩容
- [x] 收集后物品栏/光标/容器菜单同步正常，有放入音效
- [x] 快捷栏、副手、装备槽等特殊槽位行为不异常

### F11 配件 Tooltip 属性差值（`790a57b`）
- [x] 正负变化颜色正确：增加为绿色 `#55FF55`、减少为红色 `#FF5555`，属性名称保持灰色
- [x] 整数属性不显示多余小数；百分比四舍五入为 0 时不显示。示例：TACZ 官包 `tacz_default_gun` 的 `oem_barrel_cannon`（原厂炮兵枪管，`rpm.addend=-115`）、`ammo_mod_he`（高爆弹，`rpm.multiplier=0.85`、`pierce`）或 `ammo_mod_fmj`（全金属被甲弹，`pierce`）

### F09 liberateAttachment 游戏规则（`1d0f412`）
- [x] 规则变化后所有在线玩家客户端状态同步（含在改装界面内实时刷新）
- [x] 登录、切换维度、重生后正确同步规则状态；退出世界重置为 `false`
- [x] 开启规则后改装界面显示公共配件索引中的全部兼容候选（按类别过滤、不含 `hideInGame`）
- [x] 关闭规则时原生安装/卸配件流程不受影响；开启时拒绝原生虚拟槽位安装请求
- [x] 开启规则后卸配件由 Addon 服务端处理，背包满时掉落、界面刷新（2026-12-23 晚：创造模式满背包可正常掉落）

### F10 改装界面外部配件来源（`07d0dcb`）
- [x] 点击外部候选可直接安装；替换下来的旧配件返回物品栏（满时掉落），弹匣配件触发退弹
- [x] 安装失败时枪械与来源物品不丢失
## PR 进度

- [ ] 人工审查新增 `@NeedHumanReview`（231 处）与 `@PureAiGenerated` 代码
- [ ] 完成上表运行时测试并回填测试状态/失败现象
- [ ] 修复测试发现的问题并重新编译验证
- [x] `git push` 当前分支
- [x] 创建 PR，目标分支 `core1.20.1`，PR 链接：https://github.com/XColorful/CGC-Mixin-Addon/pull/1
- [x] PR 合并状态：已合并（`c161bdd`）

## 审查反馈与待修改项

> 来源：用户对本次 `feat/todo-batch` 实现的 review 意见（2026-12-23）。相关规范已同步写入 `.claude/skills/ai-generation-convention/SKILL.md`。

- [ ] `core` 模块去除平台侧 import（如 `net.minecraftforge.*` 的配置、事件、能力/`IItemHandler`、网络、ModList 等），平台实现迁移到 `forge` / `forgeclient` 适配层或改用 CGC 抽象
- [ ] 基础设施复用 CGC：网络消息与注册/发送改走 CGC `IMessage` / `INetworkAdapter` / `NetworkHandler` / `SendUtils`，移除 Addon 自建的 `SimpleChannel`、`NetworkRegistry` 与独立协议号
- [x] 平台侧代码（含 Mixin）按 CGC 现有平台层布局整理到 `forge` / `forgeclient` 包下，不放在 `core` 或非平台包（已整理 `forge.mixin` / `forgeclient.mixin`）
- [ ] 实现时先对照 CGC 已有结构与基础设施（网络、配置、事件/注册、模组兼容检测等），能直接复用或照搬的不要自行另建
- [ ] 重构完成后重新编译并更新上表相关测试项与测试状态

## 备注 / 变更日志

- 2026-12-23：建立本分支记录文档，回填 13 个功能提交、待测试项、测试状态与 PR 进度。
- 2026-12-23：记录用户 review 意见：core 禁止平台侧 import、实现前优先参考/复用 CGC 现有结构与基础设施（含平台层目录与 Mixin 布局）；已同步更新 ai-generation 规范。
- 2026-12-23：更新 ai-generation 规范（Wiki 维护与同步、游戏测试流程约定）；初始化 `docs/wiki/` 与本地 `.wiki` 仓库（CC-BY-SA-4.0）；新增测试 debug 指令（`/cgcmaddon debug ...` 与 `/cgcmaddonclient debug status`）；新增根目录 `TESTING.md` 主测试清单。
- 2026-12-23：完成 core/client 与 forge/forgeclient 包结构整理；修复日志发现的两处 Mixin 注入失败；TESTING.md 重写为仅列手动测试项，原测试组改为三级标题，F20/F22/F23/F24 及模组兼容相关项移至末尾搁置；移除协议/启动/Mixin 注入等日志侧项目。
- 2026-12-23：按第二轮测试反馈修复弹药盒创造物品栏收集、Tooltip 增减颜色、解放模式满背包退配件；更新测试清单与资产合规说明。
- 2026-12-23：修复测试目录 jar 无法启动：此前复制的是 `:forge-compat:jar` 的未重混淆产物，运行时 `CgcmNetwork` 报 `NoSuchMethodError: ResourceLocation.tryBuild`；已改为复制 `:forge-compat:reobfJar` 产物（用户手动编译的 181588 字节 jar）并同步更新两个仓库的 ai-generation 规范。
- 2026-12-23：用户反馈客户端满背包卸配件已可掉落物品；但背包无空间时仍能吸取物品。检查 Addon 源码（core/forge/client/forgeclient）没有任何拾取/吸入逻辑，未篡改原版捡物，暂归为 ItemPhysic 等外部模组问题，不修改代码。
- 2026-12-23：模组兼容改为编译期依赖直连方案（对齐 TaCZ addon）：Sophisticated Backpacks/Core、Create Storage、Curios 兼容类通过 `*CompatInner` 直接调用公开 API，移除反射；依赖坐标按 CGC 写法写入 `gradle.properties`，`core` 与 `forge-compat` 的 `build.gradle` 统一使用 `compileOnly`，未添加运行/测试依赖。`:forge-compat:compileJava` 与 `:forge-compat:reobfJar` 编译通过，未做游戏内运行时验证。
