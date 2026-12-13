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

Alpha 2 源码包附带 150 项单元测试，其中 6 项专门检查 1.19.2 的工作台产物读取和专服安全判断。完成构建后，在项目根目录运行下列命令。请先设好 JAVA_HOME，保持与构建使用同一套 Java 17 和模组目录。

```powershell
python prepare_libs.py ../rsi-upstream --tests
.\gradlew.bat "-Pmods1192=D:\path\to\mods" portClasspath
python test1192.py
Get-Content build/unit.log -Tail 15
```

## 专用服务器回归

使用完成 `reobfJar` 的同一份 JAR 启动独立 Forge 专服和客户端，在新测试世界里等待配方索引完成。单机内置服务器不会走专服判断；仅运行 `--initSettings` 也不会建立配方索引。

1. 在游戏内用有权限的测试角色执行 `/rsi_debug trace --no-inventory minecraft:crafting_table`，并检查一个无序合成配方，如 `minecraft:oak_planks`。两者都应有正确的候选产物。无库存时缺少基础材料属正常情况。
2. 若安装了 ExtraStorage 3.0.1，再查 `extrastorage:storagepart_1024k` 和 `extrastorage:storagepart_256k`。从 JEI 预览 4096K，在没有中间元件且基础材料、加工条件足够时，检查目标不是 `air` 且包含制作 3 个 1024K 和 9 个 256K 的步骤。
3. 确认合成后检查物品确实回到 RS。再用缺料场景检查预览仍显示正确目标且不会无故扣料。仅核对候选数不算完整联机回归。
