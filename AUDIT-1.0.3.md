# CloudItemEdit 1.0.3 全量审查报告

适用 Minecraft Java 26.3、Fabric Loader 0.20.1、Fabric API 0.170.0+26.3、Java 25。可选集成版本为 Mod Menu 21.0.3。项目属于 Fabric 客户端模组，不需要在 Bukkit 或 Folia 服务端安装。

## 发布结论

本次请求的 Mod Menu 集成和封面替换已通过客户端测试与成品检查。修复了标题页进入物品分组造成的崩溃。没有对所有游戏玩法作通过声明。最值得继续处理的是集成服务端的村民交易读写和实体操作，具体见下表。

| 优先级 | 未关闭的发现 | 影响与建议 |
|---|---|---|
| 高 | VillagerTradeEditorScreen.readRuntimeOffersFromIntegratedServer 从客户端直接遍历服务端世界并读取实体和报价。readDefaultsFromIntegratedServer 与 applyTradeToIntegratedServer 的任务还会访问界面数据。 | 集成服务端忙碌时，显示数据与实际交易可能不一致。应在服务端线程读取，复制后回到客户端更新界面。写入前生成独立的交易快照。 |
| 高 | VillagerTradeEditorScreen 第 2983、3304 行与 EditorCommandHelper 第 282 行存在三处 latch.await，每次最多 3 秒。等待超时没有撤销已经入队的任务，应用失败还可能进入命令路径。 | 打开或保存交易时可能短暂卡住。超时后无法确定是否已写入，建议先重新查看结果，避免连续点击保存。建议改为异步回调，每次提交仅允许一条写入路径。 |
| 中 | EntityEditorScreen.applyPatchToIntegratedServerAsync 在服务端回调里读取界面开关，回到客户端后缺少原世界及窗口校验。 | 快速改动设置或切换世界时，回执可能与当前草稿不一致。应把目标 UUID、各开关、名称和生命值一起快照化，丢弃过期回执。 |
| 中 | NbtHelper 的部分编解码使用 resultOrPartial，EditorCommandHelper.sendCommand 将发出指令视为成功。 | 不完整的组件可能在转换中丢失，远程服务器可能拒绝修改。复杂物品请先导出备份，多人环境以服务端回读结果为准。 |
| 低 | AnkiConfig.save 和 NbtFileIO 的本地文件读写仍在调用线程完成。部分旧版兼容逻辑忽略异常。 | 大型目录、慢盘或频繁调整配置时可能卡顿，排障时日志不完整。建议后续合并配置写入，补充失败提示。 |

以上为源码检查发现，未在世界中复现。这些既有流程的异步重写涉及实体与交易保存语义，本次未做整体改写。

## 本次修复与核验

| 检查项 | 结论 |
|---|---|
| 模组入口 | 版本为 1.0.3，环境为 client。ModMenuIntegration 仅通过 modmenu 入口加载，使用 compileOnly 和 suggests。沿用原配置文件、模组 ID 和快捷键。 |
| 标题页崩溃 | 在无世界的 26.3 客户端曾复现 CustomItemGroupsScreen 创建 ItemStack 时出现 Components not bound yet。分组与选择器改用组件绑定状态判断，未就绪时只显示 ID。修复后两个测试实例均通过。 |
| 封面 | 模组列表 icon.png 与编辑器 textures/gui/editor-logo.png 均保留用户提供的 1254 × 1254 PNG。两个包内资源与原图 SHA-256 相同。 |
| 输入与渲染 | 检查了 SDL 键鼠常量、事件注入方法、中文输入焦点和界面关闭路径。配置页按键读取改用 Fabric KeyMappingHelper，移除每次绘制文本时的反射调用。未验证实体键盘和中文输入法组合。 |
| 物品与刷怪蛋 | 原路径会将副手槽位 40 和快捷栏网络槽位 40 混淆。现在统一传入背包槽位并使用 ItemSave，副手转为 45。提交前检查创造权限、槽位、原物品组件和数量。刷怪蛋写入后更新草稿基准。仅对槽位换算做了自动化测试。 |
| 生命周期与文件 | 村民缓存限制为 64 条。世界变化时释放交易缓存和背包覆盖层引用。NBT 文件解压使用 16 MiB 读取预算，异常返回失败。超出预算的文件可能无法导入。 |
| 资源与发布 | 资源格式对应 26.3 的 97.1。中英文各 475 个键，集合一致，占位符数量一致。解析所有包内 JSON 和 mcmeta，验证 38 个主源码文件的对应类、10 个资源文件和 93 个编译类。未打入第三方模组、游戏类或测试类。 |

## 测试记录与限制

- 扫描范围为全部 38 个主 Java 文件，共 23,674 行，另含 EditorCheck 测试、资源、Gradle 脚本和最终归档。重点人工核对入口、配置、图形界面、按键、槽位、文本、NBT、服务端交互与缓存调用链。全量静态扫描不代表每条分支都经过实机执行。
- Gradle 9.9.3 与 Loom 1.19.6 的 clean build 通过，使用本机缓存、已下载的 Fabric API 模块与已校验的 Mod Menu JAR。独立 editorCheck 通过，标准 test 任务已由项目禁用。编译存在弃用与未检查操作警告。未验证从全新 Maven 缓存在线构建。
- editorCheck 使用显式绑定基础组件的钻石剑和游戏原生 ItemStack.CODEC。中文 RGB 粗体名称、三行描述与空行、耐久损耗、清空名称、拒绝第 257 行、文本缓冲与槽位映射均通过。
- 实机使用独立的离线演示实例与临时测试模组，加载标题页所需资源。安装 Mod Menu 时调用真实 ModMenu.hasConfigScreen 和 getConfigScreen，验证配置页渲染、分组页、物品选择器及返回 ModsScreen。未安装时直接创建同一配置页，验证返回 TitleScreen。两次退出码均为 0。测试程序通过界面 API 操作，没有模拟真人点击或测量实际快捷键冲突。测试模组不随成品分发。
- 离线演示实例没有登录，账号属性和 Realms 请求失败，精简资源未包含完整音效。未连接用户现有实例或服务器，未进入世界测试背包数据包、联机权限、实体和交易写入，未验证其他模组组合。
- 两次实测使用同一个交付 JAR，SHA-256 为 76BC1DE20F3701A720F47A88A59B40E2D0F690934ED02D62A642305F924E9D7A。
