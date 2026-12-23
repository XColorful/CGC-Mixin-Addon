[English](#English)

# 通用配置
> wiki 版本：`0.0.0`.0

文件：`cgcmaddon-common.toml`

服务端权威配置，会同步到客户端；客户端在收到同步前保持关闭状态。

## 玩法

路径：`Gameplay`
- `enableFastSwapGun`（bool）：是否取消切枪时的收枪动画与后摇等待
- `enableShootWhileReloading`（bool）：是否允许在换弹中仍有可发射弹药时开火并中断换弹
- `enableContainerReader`（bool）：是否允许改装界面读取附近容器中的配件
- `containerScanRadius`（整数，0~16）：附近容器扫描水平半径，仅扫描 Y-1 至 Y+1 的已加载位置
```toml
[Gameplay]
	enableFastSwapGun = true
	enableShootWhileReloading = true
	enableContainerReader = true
	containerScanRadius = 3
```

# English
> wiki version: `0.0.0`.0

File: `cgcmaddon-common.toml`

Server-authoritative configuration synchronized to clients; clients remain disabled until synchronization is received.

## Gameplay

Path: `Gameplay`
- `enableFastSwapGun` (bool): Whether to skip the put-away animation and delay before the next draw
- `enableShootWhileReloading` (bool): Whether to allow firing to interrupt a reload while the gun still has fireable ammunition
- `enableContainerReader` (bool): Whether to allow the refit screen to read attachments from nearby containers
- `containerScanRadius` (integer, 0~16): Horizontal scan radius for nearby containers; only loaded positions from Y-1 to Y+1 are inspected
```toml
[Gameplay]
	enableFastSwapGun = true
	enableShootWhileReloading = true
	enableContainerReader = true
	containerScanRadius = 3
```
