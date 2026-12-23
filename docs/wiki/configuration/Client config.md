[English](#English)

# 客户端配置
> wiki 版本：`0.0.0`.0

文件：`cgcmaddon-client.toml`

## 近战设置

路径：`Melee Setting`
- `MeleeWeaponList`（字符串列表）：未瞄准开火时按近战处理的枪械 GunId 列表
```toml
["Melee Setting"]
	MeleeWeaponList = ["tacz:type_82", "tacz:type_83"]
```

## 枪械设置

路径：`Gun Setting`
- `enableShootWhileReloading`（bool）：是否允许客户端本地在换弹时开火（仍需服务端开启对应配置）
```toml
["Gun Setting"]
	enableShootWhileReloading = true
```

## 配件设置

路径：`Attachment Setting`
- `enableAttachmentDetail`（bool）：是否在主手持枪时于配件 Tooltip 显示属性变化值与百分比
```toml
["Attachment Setting"]
	enableAttachmentDetail = true
```

## 其他设置

路径：`Other Setting`
- `enableShowItemRelation`（bool）：是否在容器界面悬停物品时高亮相关物品
- `enableShowItemRelationInSophisticatedStorage`（bool）：是否在精妙背包/精妙存储界面启用高亮（仍需 `enableShowItemRelation` 开启）
```toml
["Other Setting"]
	enableShowItemRelation = true
	enableShowItemRelationInSophisticatedStorage = true
```

# English
> wiki version: `0.0.0`.0

File: `cgcmaddon-client.toml`

## Melee Setting

Path: `Melee Setting`
- `MeleeWeaponList` (string list): Gun IDs treated as melee weapons when firing while not aiming
```toml
["Melee Setting"]
	MeleeWeaponList = ["tacz:type_82", "tacz:type_83"]
```

## Gun Setting

Path: `Gun Setting`
- `enableShootWhileReloading` (bool): Whether the client locally allows shooting while reloading (the server-side option is still required)
```toml
["Gun Setting"]
	enableShootWhileReloading = true
```

## Attachment Setting

Path: `Attachment Setting`
- `enableAttachmentDetail` (bool): Whether to show attachment stat change values and percentages in tooltips while holding a gun in the main hand
```toml
["Attachment Setting"]
	enableAttachmentDetail = true
```

## Other Setting

Path: `Other Setting`
- `enableShowItemRelation` (bool): Whether to highlight related items while hovering in container screens
- `enableShowItemRelationInSophisticatedStorage` (bool): Whether to enable highlighting in Sophisticated Backpacks/Storage screens (requires `enableShowItemRelation` to be enabled)
```toml
["Other Setting"]
	enableShowItemRelation = true
	enableShowItemRelationInSophisticatedStorage = true
```
