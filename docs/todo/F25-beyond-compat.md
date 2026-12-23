# F25 Beyond Integration 兼容

## 功能

- Beyond Integration（`beyond_integration`）提供联网弹药；Addon 在以下方面与其兼容：
  - 修复客户端弹药缓存快照：`TaczAmmoCache.applyPending` 原本只 `putAll`，当某类弹药归零被上游省略时旧值残留；改为先 `clear` 再 `putAll`。
  - 客户端开火守卫：背包直读枪械在客户端 `GunShootEvent` 阶段综合判断物理弹药与联网已确认弹药，避免网络弹药被误判无弹而取消开火。
  - 1.2.0 客户端弹药计数：把联网已确认弹药计入客户端弹药数（上限 9999）。
  - 服务端消耗：当 Beyond 存在时，通过 `PlayerMainInvWrapper` 走一次 TaCZ 主物品栏抽取，让 Beyond 自己的 TaCZ 兼容钩子先消耗剩余联网弹药，再回落到精妙背包 / Curios。
  - 与 Beyond 的 RETURN 钩子保持顺序无关，避免重复消耗。
- 所有兼容都有安装 / TaCZ 结构 / 可用三级判定与链接失败熔断。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/compat/beyond/BeyondIntegrationCompat.java`：服务端桥接；探测 TaCZ `AbstractGunItem.findAndExtractInventoryAmmo` 结构；`consumeThroughTaczInventoryContract`。
- `src/main/java/com/mafuyu404/taczaddon/compat/beyond/BeyondAmmoClientCompat.java`、`BeyondAmmoClientCompatInner.java`、`BeyondAmmoCacheContract.java`：客户端缓存读取与结构代际探测（传统快照 / 镜像布局）。
- `src/main/java/com/mafuyu404/taczaddon/mixin/beyond/TaczAmmoCacheMixin.java`：重定向 `applyPending` 的 `Map.putAll` 为先清空再写入。
- `src/main/java/com/mafuyu404/taczaddon/client/gun/InventoryFeedShootGuard.java`：客户端开火守卫。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_2_0/ClientAmmoCountMixin.java`：客户端弹药数计入联网弹药。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/ModernKineticGunScriptAPIMixin.java`、`AbstractGunItemInventoryFeedMixin.java`：消耗编排与背包直读查询。

## 当前状态

- TaCZ addon 1.2.0 已实现（提交 `06948bf`、`97474b2`），双端功能。
- 可选依赖 `beyond_integration`；依赖 TaCZ `AbstractGunItem.findAndExtractInventoryAmmo` 与 `com.solr98.beyondintegration.client.TaczAmmoCache` 结构。

## 能否接到 CGC

**结论：无法直接接入 CGC（阻塞）。**

- Beyond Integration 面向 TaCZ 编写：它钩接 TaCZ 的 `com.tacz.guns.api.item.gun.AbstractGunItem#findAndExtractInventoryAmmo` 并使用 `PlayerMainInvWrapper` 识别玩家主物品栏抽取，客户端类为 `com.solr98.beyondintegration.client.TaczAmmoCache` / `TaczAmmoExtractor`。
- CGC 的类位于 `dev.xcolorful.customgun.*`（例如 `core/gun/inventory/_DefaultGunInventory.java`、`core/api/item/IGun.java`），没有 TaCZ 那些类；CGC 也没有内置 Beyond Integration 兼容（仓库中无 beyond 相关代码）。因此 Beyond Integration 不会挂到 CGC 的射击 / 扣弹流程上，Addon 的“让 Beyond 先扣弹 / 读取 Beyond 弹药缓存”桥接在 CGC 上无对应对象。
- 因此本功能无法直接接到 CGC；若 Beyond Integration 后续支持 CGC，再另行评估，暂不研究适配方式。
