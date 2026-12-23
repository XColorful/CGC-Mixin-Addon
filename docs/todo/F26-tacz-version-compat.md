# F26 TaCZ 多版本适配与能力探测

## 功能

- TaCZ addon 同时适配 TaCZ 1.1.8-hotfix* 与 1.2.0-hotfix*（编译基线 1.2.0-hotfix2），已适配 1.1.8-hotfix / 1.1.8-hotfix2 / 1.2.0 / 1.2.0-hotfix / 1.2.0-hotfix2；预发布版不启用版本专用适配。
- 启动时读取 TaCZ 版本（从 TaCZ 来源的 MANIFEST），选择对应版本适配器（`Tacz118Contracts` / `Tacz120Contracts`）。
- 按功能契约（`TaczFeature` 共 22 项，如 `BACKPACK_AMMO_QUERY`、`LIBERATED_REFIT`、`GUNSMITH_SESSION`、`FAST_SWAP`、`SHOOT_WHILE_RELOADING`、`SLIDE_SHOOT`、`HUD_AMMO`、`TOOLTIP_EXTENSION`、`BETTER_MELEE`、`AIM_CAMERA` 等）用二进制结构探测检查所需类 / 方法 / 调用点；检查失败的 Mixin 由 `TaczAddonMixinPlugin` 禁用，其依赖功能一并禁用，并记录状态摘要。
- 区分客户端 / 服务端侧绑定；对 1.2.0 的输入与客户端弹药计数差异提供独立 Mixin（如 `AimInputMixin`、`ClientAmmoCountMixin`）。
- 结构检查无法保证行为兼容，1.3 系列需重新评估。

## TaCZ addon 源码

- `src/main/java/com/mafuyu404/taczaddon/bootstrap/TaczAddonMixinPlugin.java`：Mixin 插件，按功能契约决定是否应用 Mixin 并记录。
- `src/main/java/com/mafuyu404/taczaddon/compat/tacz/TaczCompatibility.java`、`TaczCompatibilityProfile.java`、`TaczVersionReader.java`、`TaczRuntimeSide.java`：版本与能力汇总。
- `src/main/java/com/mafuyu404/taczaddon/compat/tacz/TaczBinaryProbe.java`、`TaczContractRegistry.java`、`TaczMixinBinding.java`、`TaczFeatureStatus.java`、`CompatibilityScope.java`：结构探测、契约注册与 Mixin 绑定。
- `src/main/java/com/mafuyu404/taczaddon/compat/tacz/contract/*`：`TaczFeature`、`FeatureContract`、`ClassContract`、`MethodContract`、`FieldContract`、`FieldAccessContract`、`InvokeContract`。
- `src/main/java/com/mafuyu404/taczaddon/compat/tacz/Tacz118Contracts.java`、`Tacz120Contracts.java`：两代 TaCZ 的功能契约。
- `src/main/java/com/mafuyu404/taczaddon/compat/tacz/TaczGunClock.java`、`TaczAttachmentCompat.java`、`api/TaczGunSmithScreenAccess.java`：版本差异工具与界面访问接口。
- `src/main/java/com/mafuyu404/taczaddon/compat/api/ApiShapeProbe.java`、`OptionalAbiStatus.java`：第三方 / TaCZ 类字节结构探测工具。
- `src/test/java/com/mafuyu404/taczaddon/compat/tacz/TaczCompatibilityCheck.java`：兼容性检查测试入口。
- `src/main/resources/META-INF/mods.toml`：TaCZ 依赖范围与可选依赖说明。

## 当前状态

- TaCZ addon 1.2.0 已实现，是其他全部功能的兼容基础。
- 依赖 TaCZ 1.1.8-hotfix* / 1.2.0-hotfix* 的类结构；非目标版本（如预发布版、1.3）会禁用相关功能。

## 能否接到 CGC

**结论：不适用。**

- 该层完全服务于 TaCZ 多版本（1.1.8 / 1.2.0）的类结构差异与 Mixin 能力探测，不存在可直接迁移到 CGC 的功能实体。
- CGC Mixin Addon 编译依赖为 `customgun [26.12.42,)`（见 `CGC-Mixin-Addon/gradle.properties` 的 `customgun_version_range` / `customgun_maven`）；CGC 本身已是跨版本重构后的统一架构，不需要 TaCZ 的版本适配层。
- 迁移到 CGC 后是否需要针对 CGC 版本做类似能力探测，属于另一个设计问题，不在本清单范围内。
