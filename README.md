<div align="center">

# 💱 VPForex

**高性能原生 Android 实时汇率 · 桌面小组件 · 科学计算器 · 进制转换全能工具**

**中文** | [English](README_EN.md)

[![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20%7C%20Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![CI](https://img.shields.io/github/actions/workflow/status/zhen731/VPForex/android-ci.yml?style=flat-square&label=Build)](https://github.com/zhen731/VPForex/actions)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg?style=flat-square)](LICENSE)

</div>

---

## ✨ 核心特性

| 模块 | 亮点功能 |
| :--- | :--- |
| **💱 实时汇率** | 支持全球主流货币实时换算、国旗与中文名称展示、一键切换基准货币、本地快照秒开缓存 |
| **📈 原生走势图** | 纯 Compose `Canvas` 绘制，支持 `1天 / 3天 / 1周 / 3周 / 1月 / 1年 / 全部` 跨度，支持**手指拖动查看任意日期汇率**与涨跌幅 |
| **🧩 桌面 / 负一屏小组件** | 支持**自由缩放**（2×2 / 4×1 / 4×2 / 4×4 等）、**不限币种数量可滚动网格**、一键刷新 `↻`、一键添加货币 `+` 及 App 内一键固定到桌面 |
| **🔢 科学计算器** | 纯 Kotlin 递归下降表达式引擎（`+ - × ÷ ^ √ sin cos tan π %`），实时结果预览、触觉反馈与持久化计算历史 |
| **💻 进制转换** | 基于 `BigInteger` 的任意精度大整数转换，十进制 / 十六进制 / 二进制 / 八进制实时同步与一键复制 |
| **🎨 Material 3 美学** | Edge-to-Edge 全面屏沉浸体验，App 与桌面小组件均自动适配系统浅色 / 深色模式 |

---

## 🏗️ 技术架构

- **UI 层**：Jetpack Compose + Material 3 + 原生 `Canvas` 图表，无 `WebView`、无第三方图表库依赖，冷启动极快。
- **异步与网络**：Kotlin Coroutines + 原生 `HttpURLConnection` + `SharedPreferences` 本地缓存，零重型网络框架开销。
- **桌面小组件**：`AppWidgetProvider` + `RemoteViewsService`（可滚动双列 `GridView`）+ `requestPinAppWidget` 一键添加。
- **历史走势后端**：内置 Cloudflare Worker 边缘代理（[backend/worker.js](backend/worker.js)），并支持自动降级直连 Frankfurter API。

---

## 📂 项目结构

```text
VPForex/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/com/vpforex/app/
│       │   │   ├── MainActivity.kt                  # Edge-to-Edge 入口与底部导航
│       │   │   ├── data/
│       │   │   │   ├── CurrencyMeta.kt              # 货币元数据（国旗、符号、中文名）
│       │   │   │   ├── ForexRepository.kt           # 实时汇率、历史走势与本地缓存
│       │   │   │   └── CalcHistoryStore.kt          # 计算历史持久化
│       │   │   ├── domain/
│       │   │   │   ├── ExpressionEvaluator.kt       # 递归下降科学计算解析器
│       │   │   │   └── BaseConverter.kt             # BigInteger 任意精度进制转换
│       │   │   ├── ui/
│       │   │   │   ├── forex/                       # 汇率页 & 原生 Canvas 趋势图
│       │   │   │   ├── calculator/                  # 科学计算器页
│       │   │   │   ├── base/                        # 进制转换页
│       │   │   │   └── theme/                       # Material 3 浅色/深色主题
│       │   │   └── widget/
│       │   │       ├── ForexWidgetProvider.kt       # 桌面小组件控制器与一键固定
│       │   │       └── ForexWidgetService.kt        # 可滚动多币种 RemoteViewsService
│       │   └── res/                                 # 小组件布局、浅/深色资源与配置
│       └── test/                                    # 核心算法单元测试
├── backend/
│   └── worker.js                                    # Cloudflare Worker 历史汇率边缘缓存服务
└── .github/workflows/
    └── android-ci.yml                               # GitHub Actions 自动测试与 APK 构建
```

---

## 🚀 快速开始

### 环境要求
- Android Studio Iguana+ / JDK 17+
- Android SDK 34（最低支持 Android 7.0 / API 24）

### 编译与安装

```bash
# 克隆仓库
git clone https://github.com/zhen731/VPForex.git
cd VPForex

# 运行单元测试并构建 Debug APK
./gradlew testDebugUnitTest assembleDebug

# 通过 ADB 安装到已连接的手机
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### 添加桌面小组件
1. 安装并打开 **VPForex**。
2. 点击「实时汇率」页面右上角 **添加到桌面** 图标即可一键固定，或在手机桌面长按空白处 → 插件 → 找到 **VPForex 实时汇率** 添加。
3. 长按桌面小组件拖动边框可自由调整大小；点击小组件右上角 `+` 可快速添加更多货币。

---

## 📄 开源协议

本项目基于 [MIT License](LICENSE) 开源，你可以自由使用、修改和分发。
