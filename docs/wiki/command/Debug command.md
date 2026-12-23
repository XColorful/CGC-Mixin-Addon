[English](#English)

# 调试指令
> wiki 版本：`0.0.0`.0

## 服务端指令

以下指令需要权限等级 2，执行结果会以 `[cgcmaddon-debug]` 前缀写入日志。

### 查看状态
> _/cgcmaddon debug status_

输出当前服务端配置、`liberateAttachment` 游戏规则、Curios / 精妙背包 / Create Storage 兼容可用状态，以及执行者是否带有 `slide` 标签。

### 重新同步配置
> _/cgcmaddon debug sync_

立即向执行者重新发送服务端策略同步包，用于验证客户端同步。

### 设置滑铲标签
> _/cgcmaddon debug slide [enabled]_

给执行者添加或移除 `slide` 标签。
- `enabled`（bool）：是否启用

### 给予测试弹药
> _/cgcmaddon debug give-ammo [ammo] [count]_

给予执行者指定弹药物品。
- `ammo`（ResourceLocation）：弹药 ID
- `count`（整数，1–64，默认 64）：数量

### 给予测试弹药盒
> _/cgcmaddon debug give-ammo-box [ammo] [count] [level] [infinite]_

给予执行者指定弹药类型的弹药盒。
- `ammo`（ResourceLocation）：弹药 ID
- `count`（整数，0–1000000，默认 64）：盒内弹药数量
- `level`（整数，0–10，默认 0）：弹药盒等级
- `infinite`（bool，默认 false）：是否无限供弹

## 客户端指令

### 查看客户端状态
> _/cgcmaddonclient debug status_

输出客户端收到的同步配置与本地客户端配置，同时以 `[cgcmaddon-debug]` 前缀写入日志。

# English
> wiki version: `0.0.0`.0

## Server commands

The following commands require permission level 2 and log with the `[cgcmaddon-debug]` prefix.

### Show status
> _/cgcmaddon debug status_

Prints server configuration, the `liberateAttachment` gamerule, Curios / Sophisticated Backpacks / Create Storage compatibility availability and whether the executor has the `slide` tag.

### Resync configuration
> _/cgcmaddon debug sync_

Immediately resends the server policy sync packet to the executor for client sync testing.

### Set slide tag
> _/cgcmaddon debug slide [enabled]_

Adds or removes the `slide` tag on the executor.
- `enabled` (bool): Whether to enable the tag

### Give test ammo
> _/cgcmaddon debug give-ammo [ammo] [count]_

Gives the executor an ammo item.
- `ammo` (ResourceLocation): Ammo ID
- `count` (integer, 1–64, default 64): Ammo count

### Give test ammo box
> _/cgcmaddon debug give-ammo-box [ammo] [count] [level] [infinite]_

Gives the executor an ammo box of the specified ammo type.
- `ammo` (ResourceLocation): Ammo ID
- `count` (integer, 0–1000000, default 64): Ammo stored in the box
- `level` (integer, 0–10, default 0): Ammo box level
- `infinite` (bool, default false): Whether infinite feed is enabled

## Client commands

### Show client status
> _/cgcmaddonclient debug status_

Prints the synchronized configuration received by the client and local client configuration, also logs with the `[cgcmaddon-debug]` prefix.
