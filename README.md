<h1 align="center">Cloud Item Edit</h1>

<p align="center">
  <img src="docs/assets/sky.png" width="680" alt="CloudItemEdit">
</p>

<p align="center"><strong>Minecraft Java 版物品名称、Lore 与 NBT 编辑器 · Fabric 客户端</strong></p>

<p align="center">
  <img src="docs/assets/version.svg" alt="Version 1.0.3">
  <img src="docs/assets/license.svg" alt="License GPL-3.0-only">
  <img src="docs/assets/minecraft.svg" alt="Minecraft 26.3">
  <img src="docs/assets/loader.svg" alt="Fabric Loader ≥ 0.20.1">
  <img src="docs/assets/api.svg" alt="Fabric API 0.170.0">
  <img src="docs/assets/java.svg" alt="Java 25">
</p>

<p align="center"><strong>简体中文</strong> · <a href="README.en.md">English</a></p>

[下载 1.0.3](https://github.com/CloudXmc/CloudItemEdit/releases/tag/v1.0.3) · [安装](#安装与升级) · [使用指南](docs/GUIDE.md) · [更新记录](CHANGELOG.md) · [已知限制](#已知限制) · [构建](CONTRIBUTING.md) · [反馈](https://github.com/CloudXmc/CloudItemEdit/issues)

手持一把钻石剑，按 <kbd>N</kbd> 打开 CloudItemEdit。给它取一个天蓝色的名字，写上几行来历，再把稀有度拖到描述的第一行。想保留原物品的其他数据时，可以在高级模式中只改指定的 NBT 字段。

![CloudItemEdit 的中文配置页，包含通用、按键、界面、高级和调试选项](docs/assets/settings-cn.png)

*Minecraft 26.3 客户端实拍。安装 Mod Menu 后，在模组列表中选择 CloudItemEdit 即可打开这个页面。*

## 安装与升级

1. 使用 **Minecraft Java 版 26.3**、**Java 25** 和 [Fabric Loader](https://fabricmc.net/use/installer/) **0.20.1 或更新版本**。
2. 从 [GitHub Releases](https://github.com/CloudXmc/CloudItemEdit/releases/tag/v1.0.3) 下载 `CloudItemEdit-Fabric-mc26.3-1.0.3.jar`，和 [Fabric API](https://modrinth.com/mod/fabric-api/versions?g=26.3) 一起放入当前游戏实例的 `mods` 文件夹。测试使用的 API 版本为 `0.170.0+26.3`。
3. 按需安装 [Mod Menu 21.0.3](https://modrinth.com/mod/modmenu/version/l3vdx2pJ)。也可以直接在游戏内按 <kbd>O</kbd> 打开配置。

从 1.0.2 升级时，关闭游戏并移出旧版 JAR，保留 `config/clouditemedit.json`。模组只需装在客户端。

> [!IMPORTANT]
> **保存物品需要创造模式。** 多人游戏由服务器决定是否接受修改。先在测试物品上试用，确认结果后再编辑重要物品。

## 试着制作「云海之刃」

在「基础属性 → 物品名称」粘贴以下内容，点击「应用」。

```text
&#23ABEE&l云海之刃
```

进入「描述」，点击「添加描述行」。下面的空行会把稀有度和故事分开。

```text
&6&l传说武器

&7铸于云海之上
&#78D6FF剑锋留着第一缕晨光
```

点击「应用」返回编辑器，再按 <kbd>Ctrl</kbd> + <kbd>S</kbd> 保存。想恢复默认名称时，清空名称输入框并重复这两步。

## 功能与快捷键

| 想做什么 | 默认操作 |
| --- | --- |
| 编辑主手物品 | 按 <kbd>N</kbd>，主手为空时读取副手 |
| 编辑背包中的物品 | 鼠标悬停在自己背包的目标物品上，按 <kbd>N</kbd> |
| 调整名称和 Lore | 使用色板、十六进制颜色、格式码、多行粘贴和拖拽排序 |
| 调整物品属性 | 在简易模式中编辑数量、耐久、附魔、属性、外观、食物和药水 |
| 查看数据组件 | 切换到高级模式，搜索、展开和编辑 NBT 树，按需导入或导出 |
| 编辑实体、刷怪蛋或村民交易 | 对准实体或手持刷怪蛋，按英文逗号键 <kbd>,</kbd> |
| 打开配置 | <kbd>O</kbd> 或 Mod Menu 中的配置按钮 |
| 保存与关闭 | <kbd>Ctrl</kbd> + <kbd>S</kbd> 保存，<kbd>Esc</kbd> 返回 |

更多示例见 [颜色、备份与常见问题](docs/GUIDE.md)。

## 已知限制

- 简易文本编辑会重建常用样式。含翻译、点击事件或悬停内容的复杂物品请先导出备份，再用高级模式编辑。
- 标题页尚未加载世界时，部分物品只显示 ID。进入世界、默认组件就绪后才显示图标。
- 实体与村民交易仍有跨线程读取和等待问题。保存超时时先核对实际结果，避免连续提交。详见 [1.0.3 审查报告](AUDIT-1.0.3.md)。

## 开发与许可

[构建与贡献](CONTRIBUTING.md) · [更新记录](CHANGELOG.md) · [提交问题](https://github.com/CloudXmc/CloudItemEdit/issues/new)

由 [xiaota888](https://github.com/xiaota888) 在 [CloudXmc](https://github.com/CloudXmc) 维护，基于 Ankiw 的 [AnkiNBT 2.0.0](https://github.com/omiyi/AnkiNBT) 移植。沿用 [GPL-3.0-only](LICENSE)。分发时请保留 [原作声明](NOTICE.md) 和 [第三方声明](src/main/resources/THIRD-PARTY-NOTICES.txt)，并按许可证提供对应源码。
