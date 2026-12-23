# F24 Curios 弹药来源

## 功能

- Curios 槽位中的兼容弹药参与 TaCZ 弹药检测与实际消耗（优先级位于原版背包 / 精妙背包 / Create Storage 之后，见消耗编排）。
- 兼容 Curios 5.x 1.20.1 API（开发基线 5.14.1）：只调用 `CuriosApi.getCuriosInventory(LivingEntity)`、`ICuriosItemHandler.getCurios()`、`ICurioStacksHandler.getStacks()`，不调用其他接口；结构不符时仅禁用 Curios 弹药来源。
- 读取可安全降级；消耗变更遇到链接失败或异常时，保留已确认数量并停止本次请求，不转向下一个来源，避免重复扣除。
- Create Storage 随身背包兼容也会检查 Curios 槽位中放置的背包。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/compat/curios/CuriosCompat.java`：可选边界、结构探测、`visitHandlers` / `mutateHandlers`。
- `src/main/java/com/mafuyu404/taczaddon/compat/curios/CuriosCompatInner.java`：唯一链接 Curios API 的类（遍历 `getCurios()` 的 `getStacks()`）。
- `src/main/java/com/mafuyu404/taczaddon/ammo/CuriosAmmoService.java`：从 Curios 槽位消耗兼容弹药。
- `src/main/java/com/mafuyu404/taczaddon/ammo/BackpackAmmoService.java`：弹药查询包含 Curios 槽位。
- `src/main/java/com/mafuyu404/taczaddon/ammo/AmmoConsumptionOrchestrator.java`：来源优先级与部分失败处理。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/v1_1_8/ModernKineticGunScriptAPIMixin.java`：服务端扣弹兜底编排。
- `src/main/java/com/mafuyu404/taczaddon/compat/createstorage/CreateStorageBackpacksCompatInner.java`：遍历 Curios 槽位中的 Create Storage 背包。

## 当前状态

- TaCZ addon 1.2.0 已实现，双端功能。
- 可选依赖 `curios`（`mods.toml` 声明为可选依赖，实际可用性由运行时 API 结构探测决定）。

## 能否接到 CGC

**结论：可接入 CGC（待办）。**

依据（实现方式：Mixin CGC 弹药查询 / 扣除链路 + Addon 自行适配 Curios）：

- CGC 未内置 Curios 兼容（`core` / `forge-compat` 中无 Curios 相关代码）。
- 弹药来源接入点与 F22 / F23 相同：`GunDataAccessor.getInventoryAmmoCount` / `hasInventoryAmmo`、`IGun.consumeAmmoOnce`、`_DefaultGunInventory.findAndExtractInventoryAmmo`、`_GunHudBuilder`。CGC 没有公开的弹药来源扩展口，需要 Mixin。
- Curios API 访问与能力探测由 Addon 自行实现即可；CGC 不阻塞。
