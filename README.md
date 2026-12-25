# GalgameBox 环境包

GalgameBox 的独立环境安装器（包名 `com.tyranor.environment`）。它把 GalgameBox 需要的第三方运行时 APK 打进一个一键安装入口：打开后点「一键安装缺少的组件」，按系统提示逐个确认即可装齐。

- 主项目：[DIYIC-lanye/galgamebox](https://github.com/DIYIC-lanye/galgamebox)（基于 [SIRENA-Core/Tyranor-Next](https://github.com/SIRENA-Core/Tyranor-Next) 修改，GPL-2.0）
- 成品下载：[GalgameBox v1.80 Release](https://github.com/DIYIC-lanye/galgamebox/releases/tag/v1.80) 中的 `GalgameBox-Environment.zip`（内含 `GalgameBox-Environment.apk` 与安装说明）

## 本仓库包含

- `AndroidManifest.xml`
- `MainActivity.java`
- `ApkProvider.java`
- `README.md` / `LICENSE` / `.gitignore`

## 构建说明

1. 准备 13 个运行时 APK（不随本仓库分发，需自行放入 `assets/`）：

| assets 文件名 | 包名 |
|---|---|
| `Winlator-custom.apk` | `com.winlator` |
| `MAGES-Impacto.apk` | `com.tyranor.next.impacto` |
| `Minori-runtime.apk` | `com.tyranor.next.minori` |
| `RenPy-7.7.1-JoiPlay.apk` | `cyou.joiplay.runtime.renpy.v7d7d1` |
| `RenPy-8.6.apk` | `com.tyranor.runtime.renpy86` |
| `Age-runtime.apk` | `com.tyranor.next.age` |
| `EasyRPG-runtime.apk` | `com.tyranor.next.easyrpg` |
| `ShiinaRio-runtime.apk` | `com.tyranor.next.shiinario` |
| `Yuris-runtime.apk` | `com.tyranor.next.yuris` |
| `Godot3-runtime.apk` | `cyou.joiplay.runtime.godot3` |
| `Godot4-runtime.apk` | `cyou.joiplay.runtime.godot4` |
| `RPGMaker-runtime.apk` | `cyou.joiplay.runtime.rpgmaker` |
| `Ruffle-runtime.apk` | `cyou.joiplay.runtime.ruffle` |

2. 用 Android SDK（`aapt2 link` + `javac` + `d8` + `zipalign` + `apksigner`）按 `AndroidManifest.xml` 编译打包为 `GalgameBox-Environment.apk`。
3. 将 APK 与安装说明压缩为 `GalgameBox-Environment.zip`，发布到主项目 Release。主项目的 `scripts/build-user-packages.py` 负责生成用户包和说明文本。

## 说明

- 环境包只负责安装缺失的运行时，不含游戏文件和存档。
- 第三方运行时 APK 的版权与许可归各自原作者所有；再分发前请核对各自许可。本仓库源码随 GalgameBox 项目以 GPL-2.0-only 许可提供（见 `LICENSE`）。
