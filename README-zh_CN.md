# TianshangSkipAd 天殇跳广告

<p align="center">
  <a href="https://github.com/tianshangskipad/TianshangSkipAd/releases">
    <img src="https://img.shields.io/github/v/release/tianshangskipad/TianshangSkipAd?include_prereleases&label=Release" alt="Release">
  </a>
  <a href="https://github.com/tianshangskipad/TianshangSkipAd/releases">
    <img src="https://img.shields.io/github/downloads/tianshangskipad/TianshangSkipAd/total" alt="Downloads">
  </a>
  <a href="https://github.com/tianshangskipad/TianshangSkipAd/blob/main/LICENSE">
    <img src="https://img.shields.io/github/license/tianshangskipad/TianshangSkipAd" alt="License">
  </a>
  <a href="https://android-studio.google.cn/">
    <img src="https://img.shields.io/badge/platform-Android-brightgreen" alt="Platform">
  </a>
</p>

> 一款Android无障碍服务应用，自动跳过任何应用的开屏广告

---

## 功能特点

- 🎯 **智能广告检测** - 使用置信度评分系统精准识别跳过按钮
- 🛡️ **低误点率** - 多重验证防止误点正常按钮
- ⚡ **快速响应** - 500毫秒内检测并自动点击
- 🔒 **隐私优先** - 所有处理在本地完成，不收集不上传任何数据
- 🎛️ **可调阈值** - 用户可配置置信度阈值 (0-100)

## 工作原理

应用使用Android无障碍服务(AccessibilityService)监听屏幕变化，当检测到"跳过"按钮时自动执行点击操作。置信度评分系统会综合评估多个特征：

| 特征 | 加分 | 说明 |
|------|------|------|
| 严格文本匹配 | +40 | 文本完全等于"跳过"/"SKIP"/"skip" |
| 文本包含匹配 | +20 | 文本包含"跳过"或"skip" |
| 屏幕边缘位置 | +15 | 按钮位于屏幕边缘15%区域 |
| 小尺寸按钮 | +10 | 按钮尺寸较小 |
| 倒计时检测 | +30 | 存在"X秒"等倒计时文本 |
| 系统对话框 | +25 | 当前为系统对话框窗口 |
| **扣分项** | | |
| 存在正常操作按钮 | -50 | 界面有"提交"/"保存"等按钮 |

**只有分数≥阈值(默认60分)的按钮才会被点击。**

## 安装

### 方法1: 下载APK
1. 从 [ Releases ](https://github.com/tianshangskipad/TianshangSkipAd/releases) 下载最新APK
2. 安装到Android设备
3. 打开应用，按提示授予无障碍权限
4. 在系统设置中启用"天殇跳广告"服务

### 方法2: 从源码构建

```bash
# 克隆仓库
git clone https://github.com/tianshangskipad/TianshangSkipAd.git
cd TianshangSkipAd

# 构建调试版APK
./gradlew assembleDebug

# 构建发布版APK (需要签名配置)
./gradlew assembleRelease
```

APK输出位置：`app/build/outputs/apk/debug/app-debug.apk`

## 配置说明

服务可以通过代码进行控制：

```kotlin
// 启用/禁用服务
service.setEnabled(true)

// 设置置信度阈值 (0-100, 默认60)
// 阈值越低 = 越激进 = 越容易点击
// 阈值越高 = 越保守 = 越少误点
service.setThreshold(60)

// 获取当前阈值
val threshold = service.getThreshold()
```

## 技术规格

- **最低Android版本**: Android 7.0 (API 24)
- **目标Android版本**: Android 14 (API 34)
- **编程语言**: Kotlin
- **构建工具**: Gradle 9.0

## 项目结构

```
TianshangSkipAd/
├── app/src/main/
│   ├── java/com/tianshang/skipads/
│   │   ├── MainActivity.kt        # 主界面Activity
│   │   └── SkipAdAccessibilityService.kt  # 无障碍服务核心逻辑
│   └── res/
│       ├── layout/          # 布局文件
│       ├── values/          # 字符串/颜色/主题
│       └── xml/           # 无障碍服务配置
├── build.gradle              # 项目构建配置
└── README.md              # 项目说明
```

## 注意事项

1. 本应用需要启用无障碍服务权限才能工作
2. 应用不会收集或上传任何用户数据
3. 部分设备可能需要关闭省电优化才能正常运行
4. 某些定制系统可能不支持无障碍服务

## 许可证

本项目基于MIT许可证开源 - 参见 [LICENSE](LICENSE) 文件。

---

<p align="center">
  用 ❤️ 制作 by TianshangSkipAd
</p>