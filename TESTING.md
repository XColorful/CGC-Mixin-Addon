# 测试清单（TESTING）

> 本文件只列出**你可以手动在游戏中验证**的项目；日志、Mixin 注入、握手等由 Agent 检查，不列在这里。
> 本文件只保留待验证的手动测试项：`- [ ]` 待测试，`- [!]` 未通过（在条目下补充现象）；已测试通过的项目已移出并记录在 [docs/branches/feat-todo-batch.md](docs/branches/feat-todo-batch.md)。
> 日志验证结果、提交记录、审查项与 PR 进度见同一分支文档。

## 调试指令

服务端指令需要权限等级 2，客户端指令在客户端执行：

| 指令 | 用途 |
| --- | --- |
| `/cgcmaddon debug status` | 输出服务端配置、`liberateAttachment` 规则、兼容可用状态与 `slide` 标签 |
| `/cgcmaddon debug sync` | 立即向执行者重新发送服务端配置同步包 |
| `/cgcmaddon debug slide <true\|false>` | 给执行者添加/移除 `slide` 标签（F20） |
| `/cgcmaddon debug give-ammo <ammo> [count]` | 给予测试弹药 |
| `/cgcmaddon debug give-ammo-box <ammo> [count] [level] [infinite]` | 给予测试弹药盒 |
| `/cgcmaddonclient debug status` | 输出客户端同步配置与本地客户端配置 |
| `/customgun debug setMagAmmo <ammo>` | CGC 自带：设置手持枪械弹匣子弹（F14 等） |

## 手动测试

### F18 弹药盒批量收集（`e20972d`）

- [ ] 用 `/cgcmaddon debug give-ammo-box <ammo> 0` 与 `/cgcmaddon debug give-ammo <ammo>` 准备物品；物品栏中已有的弹药盒（生存模式背包/快捷栏，或创造模式物品栏「物品栏」页的背包/快捷栏；创造模式物品栏标签里的图标不算）SHIFT + 右键可从背包收集匹配弹药
- [ ] 全类型 + 无限供弹创造弹药盒与普通弹药盒逻辑正确，容量随弹药盒等级（`give-ammo-box` 的 `level`）与配置扩容
- [ ] 收集后物品栏/光标/容器菜单同步正常，有放入音效
- [ ] 快捷栏、副手、装备槽等特殊槽位行为不异常

### F11 配件 Tooltip 属性差值（`790a57b`）

- [ ] 同类别替换与空槽位安装两种基线都计算正确
- [ ] 整数属性不显示多余小数；百分比四舍五入为 0 时不显示。示例：TACZ 官包 `tacz_default_gun` 的 `oem_barrel_cannon`（原厂炮兵枪管，`rpm.addend=-115`）、`ammo_mod_he`（高爆弹，`rpm.multiplier=0.85`、`pierce`）或 `ammo_mod_fmj`（全金属被甲弹，`pierce`）
- [ ] 正负变化颜色正确：增加为绿色 `#55FF55`、减少为红色 `#FF5555`，属性名称保持灰色

### F09 liberateAttachment 游戏规则（`1d0f412`）

- [ ] 规则变化后所有在线玩家客户端状态同步（含在改装界面内实时刷新）
- [ ] 登录、切换维度、重生后正确同步规则状态；退出世界重置为 `false`
- [ ] 开启规则后改装界面显示公共配件索引中的全部兼容候选（按类别过滤、不含 `hideInGame`）
- [ ] 开启规则后卸配件由 Addon 服务端处理，背包满时掉落、界面刷新
- [ ] 关闭规则时原生安装/卸配件流程不受影响；开启时拒绝原生虚拟槽位安装请求

### F10 改装界面外部配件来源（`07d0dcb`）

- [ ] 改装界面打开后周期刷新候选，候选内容不变时界面不闪烁/不重置分页状态
- [ ] 点击外部候选可直接安装；替换下来的旧配件返回物品栏（满时掉落），弹匣配件触发退弹
- [ ] 安装失败时枪械与来源物品不丢失

## 搁置的兼容测试

### F20 滑铲开火（`49d6552`，外部滑铲状态兼容）

> 滑铲不是原版动作，通常由外部滑铲模组/数据包给实体添加计分板标签 `slide` 表示；本模组不提供滑铲动作，只在实体带 `slide` 标签时允许开火。
> 测试前需先把 CGC 配置中的 `EnableSprintWhileShooting` 设为 `false`（默认 `true` 会直接允许冲刺射击），再用外部滑铲模组/数据包或 `/cgcmaddon debug slide true` 标记玩家。

- [ ] 执行 `/cgcmaddon debug slide true` 并在疾跑/滑铲状态开火，可以正常射击
- [ ] 关闭 `slide` 标签或普通移动/非滑铲状态时，疾跑中不能射击
- [ ] 服务端与客户端表现一致，无不同步/回弹
- [ ] 其他依赖冲刺时间的机制未被异常影响

### F24 Curios 弹药来源（`f744989`，依赖 Curios，暂搁置）

- [ ] 安装 Curios 5.x 后，Curios 槽位中的兼容弹药被计入备弹
- [ ] HUD 备弹数字包含 Curios 弹药，客户端射击前弹药判定允许开火
- [ ] 背包直读枪械开火实际扣除 Curios 弹药；弹匣枪换弹扣除 Curios 弹药
- [ ] 扣除顺序：原版背包 → 精妙背包 → Create Storage → Curios
- [ ] 未安装 Curios 或 API 结构不符时仅禁用 Curios 来源，不影响其他功能
- [ ] 非玩家实体 / 旁观者 / 离线玩家不产生异常
- [ ] 已知未覆盖路径：`IGunScriptBackCompat` 的 `reduceAmmoOnce` / `hasAmmoToConsume` 脚本接口未接外部弹药源

### F22 精妙系列兼容（`25e0294`，依赖 Sophisticated Backpacks，暂搁置）

- [ ] 安装 Sophisticated Backpacks 后可用；未安装或结构不符时仅禁用精妙来源
- [ ] 携带精妙背包中的兼容弹药计入 HUD 备弹（延迟 ≤ 10 tick）
- [ ] 客户端动画/开火前弹药判定认可背包内弹药
- [ ] 实际开火/换弹从精妙背包扣除弹药，写回并同步到客户端
- [ ] 多个精妙背包、背包放入/取出、切换维度与重登后快照正确更新
- [ ] 无背包/不可交互背包被跳过；读取失败不影响原版弹药来源
- [ ] F10 改装界面可从携带精妙背包读取适用配件并安装
- [ ] 精妙背包 / 精妙存储界面走独立高亮配置项，总开关关闭时均不显示
- [ ] 精妙存储中不可访问的存储槽位不参与高亮
- [ ] `enableContainerReader=false` 时随身精妙背包仍可用
- [ ] 精妙存储方块可读取配件
- [ ] 已知未实现/待确认：精妙 3.26 链接存储专用协议与精妙存储方块专用端点解析未实现，需用精妙 3.24 / 3.26 实机验证读写与高亮兼容性

### F23 Create Storage 兼容（`3ba78e1`，依赖 Create Storage，暂搁置）

- [ ] 仅 `fxntstorage` 版本 `1.2.7` 且结构探测通过时启用；其他版本/结构禁用且不崩
- [ ] 玩家物品栏与 Curios 槽位中的 Create Storage 背包作为弹药来源计入 HUD 与客户端判定
- [ ] 实际扣除后 `BlockEntityTag` 正确合并写回，保留背包无关设置与其他 NBT
- [ ] 只读查询不产生副作用、不修改真实物品 NBT
- [ ] F10 改装界面可从携带 Create Storage 背包读取并安装配件
- [ ] `enableContainerReader=false` 时随身 Create Storage 背包仍可用
- [ ] 附近 Create Storage 方块可读取配件
- [ ] 已知未实现/待确认：存储控制器/存储接口网络专用绑定与过滤接口槽位映射未实现，需实机确认方块暴露能力
