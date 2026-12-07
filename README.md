# 手表身份替换 · Mi Fitness Watch Spoof

一个 LSPosed 模块：在**小米运动健康**（`com.mi.health`）里替换已绑定设备的产品身份，
让 App 把小米手表 5 认成任意一款小米手表/手环，从而解锁对应型号的表盘与产品配置。

- 作用域：`com.mi.health`
- 最低系统：Android 13（应用本身 minSdk 33）
- 环境：LSPosed + 已 root（KernelSU / Magisk 均可）

<p>
  <img src="shot-ui-home.png" width="32%" alt="主页"/>
  <img src="shot-ui-source-tabs.png" width="32%" alt="源设备"/>
  <img src="shot-ui-changelog.png" width="32%" alt="更新日志"/>
</p>

## 功能

- **214 款设备库**：产品注册表 76 + 官方文档接口 73 + 切换环境后新增 65，用 miuix `TabRow` 分类筛选
- **目标身份**：手填型号 + 分组筛选 + 搜索 + 单选
- **源设备**：库内多选 + 手填，双向实时同步
- **字段覆盖**：设备序列号 / 软件版本 / pd_id（源与目标分开），留空不修改
- **界面**：Compose + Miuix，HyperOS 风格卡片；悬浮胶囊导航栏（背景模糊走 RenderEffect，不依赖 AGSL）
- **更新日志**：markdown + github-markdown-css
- **多语言**：简体中文 / English / 跟随系统

## 安装

1. 下载 Releases 里的 APK 安装
2. LSPosed 里启用模块，勾选「小米运动健康」
3. 重启手机
4. **打开一次模块 App**（否则被注入进程读不到配置，会走默认值）
5. 之后改配置只需强行停止小米运动健康再打开

## 已验证

- 小米运动健康 9.25.410 / Android 17 / HyperOS 4
- 手表 5 eSIM（`miwear.watch.o61lte`）→ 手表 6 eSIM（`miwear.watch.q61lte`）

## 原理

App 里设备型号来自 Room 数据库、云端 JSON 与 Gson，模块在数据出口按字符串替换：

| 数据源 | Hook |
| --- | --- |
| Room `device_db` | `AbstractWindowedCursor#getString(int)` / `CursorWrapper` / `MatrixCursor` |
| 云端 JSON | `org.json.JSONObject#getString / optString` |
| Gson | `com.google.gson.stream.JsonReader#nextString()` |

序列号 / 软件版本 / pd_id 走**按字段名**匹配（key 或列名），不会误伤别的字符串。

配置由模块 App 通过 `ContentProvider` 传给被注入进程；`Application#attach` 时先装 Hook，
再后台重试读取配置，读到后热更新。

## 构建

```powershell
.\build.ps1                       # debug
.\build.ps1 -Task assembleRelease # release
```

依赖 JDK 17 / Gradle 9.8.2 / Android SDK Platform 37.2。

## 许可

本项目以 **AGPL-3.0** 授权。

界面布局参考 [HyperMusicCover](https://github.com/zyl6932/HyperMusicCover)（AGPL-3.0），
组件来自 [Miuix](https://github.com/compose-miuix-ui/miuix)（Apache-2.0），
更新日志排版用 [github-markdown-css](https://github.com/sindresorhus/github-markdown-css)（MIT）。

## 免责

仅供个人学习与自有设备使用。修改设备身份可能影响云端的设备绑定与保修，风险自负。
