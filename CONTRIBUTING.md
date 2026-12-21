# 构建与贡献 · Contributing

[简体中文](README.md) · [English](README.en.md) · [1.0.3 审查报告](AUDIT-1.0.3.md)

## 本地构建

使用 JDK 25。项目使用 Gradle 9.9.3 和 Fabric Loom 1.19.6。版本号与目标依赖见 [gradle.properties](gradle.properties)。

Windows PowerShell

```powershell
.\gradlew.bat clean build
.\gradlew.bat editorCheck
```

Linux 和 macOS 在项目根目录运行随仓库提供的 Gradle Wrapper

```sh
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain clean build
```

构建输出位于 `build/libs/`。Mod Menu 仅提供编译期接口。不要把它、Fabric API 或 Minecraft 的类打入发布 JAR。

首次运行 Wrapper 需要联网下载 Gradle。若本机已有 Gradle 9.9.3，可将命令中的 .\gradlew.bat 替换为 gradle。网络受限时，可使用以下命令。先缓存其余 Gradle 依赖，再将 Fabric API 0.170.0+26.3 包中的 `META-INF/jars` 解压到本地，下列路径按实际位置替换。

```powershell
.\gradlew.bat --offline clean build "-PfabricModules=D:\deps\fabric-api\META-INF\jars" "-PmodMenuJar=D:\deps\modmenu-21.0.3.jar"
```

## 验证变更

- `check` 会运行 [EditorCheck](src/test/java/com/clouditemedit/gui/EditorCheck.java)，覆盖输入缓冲、槽位换算、物品组件回读和 Lore 行数上限。标准 `test` 任务已禁用。
- 改动界面时，分别用安装和未安装 Mod Menu 的 26.3 客户端检查启动。安装时从模组列表进入配置，打开物品分组和选择器，逐级返回，确认回到原列表。
- 改动物品保存时，在测试存档验证主手、副手、数量变动和非创造模式。实体与交易应分开记录单人和远程服务器结果。
- 提交前检查 `git diff --check`。请勿上传游戏目录、缓存、账号资料、日志或私有服务器配置。

## Build and test

Use JDK 25 and the Gradle wrapper commands above. Output goes to `build/libs/`. The standalone `editorCheck` task runs as part of `check`. Verify UI changes both with and without Mod Menu. Report the game version, loader, API version, reproduction steps and test results in your pull request.

This project is distributed under [GPL-3.0-only](LICENSE). Retain the [upstream attribution](NOTICE.md) and [third-party notices](src/main/resources/THIRD-PARTY-NOTICES.txt).
