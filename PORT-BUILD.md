# 1.19.2 非官方移植版构建

Copyright (c) 2026 Huanghuang. All rights reserved. 原项目 [Elten-huanghuang/rs_integration](https://github.com/Elten-huanghuang/rs_integration)。E-Neno 获个人授权，仅本次非商业移植，详见 PORT-1192.md。

源码包的 `src/main/java` 是直接参与 1.19.2 编译的源码。测试探针、账号、存档和第三方模组二进制文件不包含在内。用 Java 17、Python 3.11+、Git 和附带的 Gradle 8.8 wrapper。构建入口是 settings.gradle 指定的 port.gradle。

在 PowerShell 中，先把原作者仓库克隆到另一目录。需保留历史，便于还原指定版本的可选编译依赖。将 `-Pmods1192` 设为包含 FTB Skies 1.9.2 客户端模组的目录，具体文件名与版本见 port.gradle。

```powershell
git clone https://github.com/Elten-huanghuang/rs_integration.git ../rsi-upstream
python prepare_libs.py ../rsi-upstream
.\gradlew.bat "-Pmods1192=D:\path\to\mods" jar
```

首次构建需要联网下载 ForgeGradle、MCP 映射和库。使用 `build/libs` 内完成 reobfJar 的文件。请勿将 libs、port-libs 或 build/bd-signatures.jar 装进游戏。可选联动中没有目标版本运行依赖的部分仅使用编译签名。不会在移植版里嵌入原版 RSI、JEI 15、跨版本模组或 Minecraft。唯一嵌套依赖为 MixinExtras Forge 0.4.1。

源码包附带本次实际运行的 131 个上游测试用例和 5 个移植版库存判断测试。完成构建后，在项目根目录运行下列命令。请先设好 JAVA_HOME，保持与构建使用同一套 Java 17 和模组目录。

```powershell
python prepare_libs.py ../rsi-upstream --tests
.\gradlew.bat "-Pmods1192=D:\path\to\mods" portClasspath
python test1192.py
Get-Content build/unit.log -Tail 15
```

正式发布前，请维护者在移植仓库补全问题反馈链接，复核第三方声明并在目标服务器副本上完成多人回归。
