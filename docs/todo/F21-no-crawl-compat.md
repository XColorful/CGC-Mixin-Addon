# F21 moveslikemafuyu 爬行禁用

## 功能

- 当检测到模组 `moveslikemafuyu` 已加载时，取消 TaCZ 的爬行 tick 逻辑（`LivingEntityCrawl.tickCrawling`），避免 TaCZ 的爬行处理与该模组冲突。
- 无配置开关，仅在该模组存在时生效；README 未列出。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/NoCrawlMixin.java`：`@Mixin(LivingEntityCrawl.class)`，注入 `tickCrawling` HEAD，若 `ModList.isLoaded("moveslikemafuyu")` 则取消。

## 当前状态

- TaCZ addon 1.2.0 已实现，双端 Mixin，按模组加载状态生效。

## 能否接到 CGC

**结论：无法直接接入 CGC（阻塞）。**

- 该 Mixin 目标是 TaCZ 类 `com.tacz.guns.entity.shooter.LivingEntityCrawl#tickCrawling`，属于针对 TaCZ 与 moveslikemafuyu 的兼容补丁。
- CGC 没有 `LivingEntityCrawl` / `tickCrawling` 对应结构，而是自己的趴下系统：`core/entity/shooter/LivingShooterProne.java`、`client/entity/shooter/LocalShooterProne.java`、`SyncConfig.ENABLE_PRONE` 与 `Pose.SWIMMING` 强制姿态处理；两者机制不同，不存在可直接取消的 CGC 对应 tick。
- 因此本功能无法直接接到 CGC；是否需要面向 CGC 的同类兼容另行评估，暂不研究。
