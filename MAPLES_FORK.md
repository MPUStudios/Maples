# Maples 服务端改动清单

本文档记录 maples（基于 ShreddedPaper ver/26.3 的服务端分支）相对上游 ShreddedPaper 的全部自定义改动，用于：

- 在新项目/新机器上复现这套改动；
- 升级到 ShreddedPaper 26.4 时逐项核对；
- 判断某个改动是否已经进入 patch 源（而不是只存在于生成目录）。

## 项目身份

| 项 | 值 |
| --- | --- |
| 上游 | `https://github.com/MultiPaper/ShreddedPaper`，分支 `ver/26.3` |
| 本地分支 | `ver/26.3` |
| 根项目名 | `maples` |
| 模块 | `maples-api`、`maples-server` |
| 当前版本 | 26.3 |
| 构建 | `./gradlew applyAllPatches`，然后 `./gradlew createMojmapPaperclipJar` |
| 产物 | `maples-server/build/libs/maples-paperclip-*-mojmap.jar` |

## 一、模块与目录改名

上游的 `shreddedpaper-api` / `shreddedpaper-server` 全部改名为 `maples-api` / `maples-server`。

| 文件 | 改动 |
| --- | --- |
| `settings.gradle.kts` | `rootProject.name = "maples"`；`include("maples-api", "maples-server")` |
| `build.gradle.kts`（根） | paperweight 的 `patchFile` / `patchRepo` / `patchDir` 路径全部指向 `maples-*` |
| `.gitignore` | 忽略 `/maples-server/build.gradle.kts`、`/maples-server/src/minecraft`、`/maples-api/build.gradle.kts`、`maples.jar` |
| `README.md` | 构建产物路径改为 `maples-server/build/libs/maples-paperclip-*-mojmap.jar` |
| `.github/workflows/build.yml`、`upstream.yml` | 产物名 `maples.jar`，路径 `maples-server/build/libs/maples-paperclip-*.jar` |
| 所有 `*-api` / `*-server` patch 目录 | 随模块改名整体移动，patch 内容未变 |

## 二、新增源码（不经过 patch，直接编译）

| 文件 | 用途 |
| --- | --- |
| `maples-server/src/main/java/net/minewinter/maples/commands/MaplesCommand.java` | `/maples` 命令，内部转发到 `/version` |
| `maples-server/src/main/java/net/minewinter/maples/commands/MaplesCommands.java` | 注册 `/maples` 到 `CommandMap`，命名空间 `maples` |

注意：这两个类在 `maples-server` 模块自己的源码目录里，`applyAllPatches` 不会删除，属于安全位置。

## 三、已固化进 patch 的改动

以下改动的源文件都是 paperweight 生成目录（`paper-api/`、`paper-server/`），如果直接改在那里，下次 `applyAllPatches` 会丢失。现已全部写入对应 patch。

### 3.1 `maples-api/paper-patches`（作用于 paper-api）

| 文件 | 改动 |
| --- | --- |
| `io/papermc/paper/ServerBuildInfo.java` | 新增 `BRAND_MAPLES_ID = Key.key("minewinter", "maples")`；接口新增 `String buildVersion()` |
| `io/papermc/paper/plugin/configuration/PluginMeta.java` | 新增 `boolean isMinewinterPlugin()` |
| `org/bukkit/plugin/PluginDescriptionFile.java` | 构造函数新增 `minewinter` 参数；新增字段、`isMinewinterPlugin()`；解析 plugin.yml 的 `minewinter-plugin` |
| `org/bukkit/command/defaults/VersionCommand.java` | `/version` 改为固定输出 `Maples 26.3 [buildVersion]`，不再支持 `/version <plugin>`，同时移除权限检查和参数解析 |
| `org/bukkit/command/SimpleCommandMap.java` | 不再注册 `/reload`、`/rl`、timings；`setFallbackCommands()` 不再注册 help；注释掉 timings 初始化 |
| `org/bukkit/command/defaults/HelpCommand.java` | 移除 `?` 别名 |

### 3.2 `maples-server/paper-patches`（作用于 paper-server）

| 文件 | 改动 |
| --- | --- |
| `org/bukkit/craftbukkit/CraftServer.java` | `reloadData()` 中调用 `MaplesCommands.registerCommands(this.console)` |
| `io/papermc/paper/ServerBuildInfoImpl.java` | record 新增 `buildVersion`；读取 manifest 的 `Build-Version`；品牌默认值改为 Maples / `BRAND_MAPLES_ID` |
| `com/destroystokyo/paper/Metrics.java` | bStats appName 改为 `Maples` |
| `com/destroystokyo/paper/console/PaperConsole.java` | 控制台 appName 改为 `Maples` |
| `io/papermc/paper/command/PaperPluginsCommand.java` | `/plugins` 改为 `Minewinter Plugins` / `Third-party Plugins` 两组；`minewinter-plugin: true` 的插件显示 Minewinter 悬浮说明；移除 `/plugins` 权限要求和若干悬浮/点击信息 |
| `io/papermc/paper/command/PaperVersionCommand.java` | `/version`（Brigadier 版）改为固定输出 Maples 版本信息 |
| `io/papermc/paper/command/PaperMSPTCommand.java` | `/mspt` 输出改为 MiniMessage 风格分段时间列表 |
| `org/spigotmc/TicksPerSecondCommand.java` | `/tps` 改为转发执行 `/mspt`，原 TPS 输出注释掉 |
| `io/papermc/paper/plugin/provider/configuration/PaperPluginMeta.java` | 新增 `minewinterPlugin` 配置字段（paper-plugin.yml 键为 `minewinter-plugin`，Configurate 按 kebab-case 映射）、`isMinewinterPlugin()`、测试用 setter |
| `io/papermc/paper/plugin/entrypoint/classloader/PaperPluginClassLoader.java` | 构造 `PluginDescriptionFile` 时传入 `config.isMinewinterPlugin()` |
| `io/papermc/paper/plugin/TestPluginMeta.java`（test） | 实现 `isMinewinterPlugin()` |
| `io/papermc/paper/plugin/PluginNamingTest.java`（test） | 测试中调用 `setMinewinterPlugin(true)` |

### 3.3 `maples-server/minecraft-patches`（作用于 Minecraft 源码）

| 文件 | 改动 |
| --- | --- |
| `net/minecraft/server/dedicated/DedicatedServer.java` | 新增 `MaplesCommands` 的 import，并在 Purpur 命令注册之后调用 `MaplesCommands.registerCommands(this)`（与已有的 `ShreddedPaperCommands` 并存） |

### 3.4 构建文件 patch

| 文件 | 改动 |
| --- | --- |
| `maples-server/build.gradle.kts.patch` | fork 名改为 `maples`，patch 路径指向 `maples-server/*`；依赖改为 `project(":maples-api")`；manifest 品牌改为 Maples / `minewinter:maples`；新增 `Build-Version`（供 `buildVersion()` 读取）；`Specification-Vendor` 改为 `MPU Studios` |

## 四、行为变化汇总

- `/maples`：新命令，转发到 `/version`。
- `/version`：输出 `Maples <版本> [Build-Version]`，版本号取自 `ServerBuildInfo.minecraftVersionName()`，不再查询插件。
- `/tps`：转发 `/mspt`；`/mspt` 改为新的分段时间展示。
- `/plugins`：只分两组（Minewinter / Third-party），不再显示 Paper/Spigot 分组；Minewinter 插件带专属悬浮提示；命令不再需要权限。
- 命令精简：`/reload`、`/rl`、timings、fallback `/help` 不再注册；`/help` 的 `?` 别名移除。
- 插件标记：`plugin.yml` 与 `paper-plugin.yml` 都支持 `minewinter-plugin: true`，通过 `PluginMeta.isMinewinterPlugin()` 暴露；`/plugins` 据此分组。注意 `PaperPluginMeta` 的字段必须命名为 `minewinterPlugin`，Configurate 才会把它映射成 kebab-case 的 `minewinter-plugin` 键。
- 品牌：控制台 appName、bStats appName、manifest 品牌均为 Maples，Brand-Id 为 `minewinter:maples`。

## 五、已知问题与注意事项

1. **版本号是动态读取的**：`VersionCommand.java` 和 `PaperVersionCommand.java` 使用 `ServerBuildInfo.minecraftVersionName()`，值来自 `version.json`；升级 26.4 时不需要改命令文本。
2. **`gradle.properties` 的 group 仍是 `io.multipaper.shreddedpaper`**，`version=26.3`。如果 Maven 坐标要改成 `net.minewinter.maples`，需要同步改这里和发布配置。
3. **`mache` 版本（当前 `26.3+build.2`）在生成的 `maples-server/build.gradle.kts` 里，来自 Purpur 基线**，通常随上游更新；如果 26.4 的 `applyAllPatches` 提示 mache 不匹配，再检查这里。
4. **生成目录里还有约 300 个文件的 import/空行格式差异**（IDE 优化 import 造成），没有业务含义，未纳入 patch，重跑 `applyAllPatches` 会消失，属预期。
5. **`Specification-Version` 在 patch 里是 `project.version`，当前生成的 build.gradle 是 `date`**，属于历史手工差异；不影响运行，重跑后以 patch 为准。
6. 上游部分旧 patch 与当前生成目录存在轻微漂移（例如 `CraftBlock`、`CraftLocation`、`PaperEventManager`、`PaperPermissionManager`、`PositionCountingAreaMap`），升级时如遇 apply 失败，优先用 `rebuildPatches` 重新生成。

## 六、在新项目上复现

1. clone ShreddedPaper，切到 `ver/26.3`。
2. 用本仓库覆盖以下内容：
   - `settings.gradle.kts`、根 `build.gradle.kts`
   - `maples-api/`、`maples-server/`（包含 `build.gradle.kts.patch`、`paper-patches/`、`purpur-patches/`、`minecraft-patches/`、`src/main/java/net/minewinter/`）
   - `.gitignore`、`.github/workflows/`
3. 确认 `gradle.properties` 的 `mcVersion` / `apiVersion` / `version` 与上游一致。
4. 执行 `./gradlew applyAllPatches`，确认 `paper-api`、`paper-server`、`maples-server/src/minecraft` 中能看到 `minewinter` / `Maples` 相关代码。
5. 执行 `./gradlew createMojmapPaperclipJar` 构建。

## 七、升级到 26.4

1. 先提交当前改动（改名 + patch），建议单独建分支，例如 `maples/26.3`。
2. 上游出现 `ver/26.4` 后：
   ```bash
   git fetch origin
   git switch -c ver/26.4 origin/ver/26.4
   ```
3. 从 `maples/26.3` cherry-pick 或合并改名提交，再重放 patch。目录改名本身冲突较多，建议先在新分支上完成改名，再处理 patch。
4. 更新版本相关项：
   - `gradle.properties`：`mcVersion`、`apiVersion`、`version`、`purpurRef`
   - `maples-server/build.gradle.kts`（生成文件）里的 `mache("io.papermc:mache:...")` 版本（如与上游不一致再改）
   - `version.json` / `gradle.properties` 的版本号（`/version` 会自动跟随，无需改命令文本）
5. `./gradlew applyAllPatches`，逐个解决 patch 冲突；必要时 `./gradlew rebuildPatches` 重新生成。
6. 重点回归：
   - `/maples`、`/version`、`/plugins`、`/mspt`、`/tps`
   - `minewinter-plugin: true` 的插件能否被识别并分组
   - 控制台/bStats 品牌、`buildVersion()` 是否有值
7. 构建并跑一次启动测试。
