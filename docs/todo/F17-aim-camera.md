# F17 第三人称瞄准自动切第一人称

## 功能

- 客户端配置 `enableBetterAimCamera`（默认开启）：在非第一人称视角下开始瞄准时，自动切换到第一人称；停止瞄准后恢复原视角。
- 通过状态机与视角所有权事务协调视角切换，避免与其他视角模组的切换互相覆盖；切换有短暂延迟（约 110ms）以避免频繁抖动。
- 兼容模组：
  - **Shoulder Surfing Reloaded**：用结构化探测判断 SSR 5.x API 代际，在 SSR 5.x 下接管 TaCZ 1.1.8 过时的 4.x 准心路径（`ShoulderSurfingCompat.showCrosshair`），并在切换第一人称时按 SSR 特性摘除相机实体避免对准偏转。
  - **Leawind's Third Person**：通过其 Perspective API 兼容层（代际探测、相机 ID、视角所有权事务）识别并接管/让出视角。
- 另含 SSR 5.x 准心修复：TaCZ 1.1.8 的 `ShoulderSurfingCompat.showCrosshair` 在 SSR 5.x 上会链接失败，Addon 在结构性确认 SSR 5.x 可用时代答准心显示结果。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/config/Config.java`：`Other Setting.enableBetterAimCamera`（默认 `true`）。
- `src/main/java/com/mafuyu404/taczaddon/client/camera/BetterAimCamera.java`：功能入口与客户端 tick。
- `src/main/java/com/mafuyu404/taczaddon/client/camera/AimCameraController.java`、`AimCameraStateMachine.java`、`AimCameraContext.java`、`CameraOwnershipTransaction.java`：状态机与视角所有权事务。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/AimKeyMixin.java`（TaCZ 1.1.8 鼠标瞄准按键）、`mixin/tacz/v1_2_0/AimInputMixin.java`（TaCZ 1.2.0 `onAimInput`）：监听瞄准输入。
- `src/main/java/com/mafuyu404/taczaddon/compat/camera/PerspectiveApiCompat.java`、`PerspectiveApiCompatInner.java`、`PerspectiveApiHandle.java`、`PerspectiveIntegrationProfile.java`、`PerspectiveCameraIds.java`、`LeawindGeneration.java`：Leawind Third Person 视角 API 兼容。
- `src/main/java/com/mafuyu404/taczaddon/compat/camera/ShoulderSurfing5Compat.java`、`ShoulderSurfing5CompatInner.java`、`ShoulderSurfingGeneration.java`、`ShoulderSurfingDispatch.java`：SSR 5.x 结构代际检测与准心/越肩查询。
- `src/main/java/com/mafuyu404/taczaddon/mixin/tacz/ShoulderSurfingCompatMixin.java`：接管 TaCZ `ShoulderSurfingCompat.showCrosshair`。

## 当前状态

- TaCZ addon 1.2.0 已实现，纯客户端功能。
- 可选依赖 Shoulder Surfing Reloaded、Leawind's Third Person，运行时按 API 结构探测决定是否启用对应兼容分支。

## 能否接到 CGC

**结论：CGC 已内置核心功能，无需迁移。**

- CGC 的 `client/entity/shooter/player/_LocalPerspectiveHandler.java` 监听 `SHOOTER_SWITCH_AIM_EVENT`，内置客户端配置 `KeyConfig.AIM_SWITCH_TO_FIRST_PERSON`（默认 `true`，瞄准时自动切换第一人称）与 `KeyConfig.REVERT_AIM_PERSPECTIVE`（默认 `true`，停止瞄准后恢复原视角，延迟 2 tick 恢复）；并已包含对内置 Shoulder Surfing 兼容的特殊处理（切第一人称时保留相机实体，避免越肩视角离开时对准准星命中点造成偏转）。
- CGC 内置 Shoulder Surfing 兼容：`client/compat/shouldersurfing/ShoulderSurfingCompat.java` 用反射适配 SSR API，并内置准心/越肩/自由视角处理，无需 TACZ-addon 的 SSR 5.x 准心补丁。
- **Leawind's Third Person 兼容 CGC 未内置**：`client/compat` 下无 leawind 兼容目录/代码。此项如需迁移须另外评估，本文档暂不研究。
