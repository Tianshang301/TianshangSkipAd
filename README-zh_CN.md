# TianshangSkipAd 天殇跳广告

<p align="center">
  <a href="https://github.com/Tianshang301/TianshangSkipAd/releases">
    <img src="https://img.shields.io/github/v/release/Tianshang301/TianshangSkipAd?include_prereleases&label=Release" alt="Release">
  </a>
  <a href="https://github.com/Tianshang301/TianshangSkipAd/releases">
    <img src="https://img.shields.io/github/downloads/Tianshang301/TianshangSkipAd/total" alt="Downloads">
  </a>
  <a href="https://github.com/Tianshang301/TianshangSkipAd/blob/main/LICENSE">
    <img src="https://img.shields.io/github/license/Tianshang301/TianshangSkipAd" alt="License">
  </a>
  <a href="https://android-studio.google.cn/">
    <img src="https://img.shields.io/badge/platform-Android-brightgreen" alt="Platform">
  </a>
</p>

> 一款Android无障碍服务应用，自动跳过应用的开屏广告

---

## 功能特点

- 🎯 **简单可靠** - 只检测跳过关键词并直接点击
- ⚡ **启动窗口检测** - 仅在应用启动时检测（2秒）
- 🛡️ **低误点率** - 极简关键词减少误点
- 🔒 **隐私优先** - 所有处理在本地完成
- 📱 **极低耗电** - 仅在应用启动时运行

## 工作原理

服务监听应用启动，在**2秒启动窗口**内检测跳过按钮：

```
1. 监听 TYPE_WINDOW_STATE_CHANGED（检测到应用切换）
2. 启动2秒检测窗口
3. 延迟300ms后搜索跳过按钮
4. 找到 → 点击 → 关闭窗口
5. 未找到 → 重试最多3次（间隔500ms）
6. 2秒后 → 停止检测
```

### 支持的关键词

| 关键词 | 语言 |
|--------|------|
| 跳过 | 简体中文 |
| 跳過 | 繁体中文 |
| SKIP | 英文 |
| skip | 英文 |

### 为什么这样设计

- **极简关键词** = 减少误点
- **仅在启动窗口** = 不会点击正常UI按钮
- **简单逻辑** = 快速可靠

## 安装

### 方法1: 下载APK
1. 从 [Releases](https://github.com/Tianshang301/TianshangSkipAd/releases) 下载最新APK
2. 安装到Android设备
3. 打开应用，按提示授予无障碍权限
4. 在系统设置中启用"天殇跳广告"服务

### 方法2: 从源码构建

```bash
# 克隆仓库
git clone https://github.com/Tianshang301/TianshangSkipAd.git
cd TianshangSkipAd

# 构建调试版APK
./gradlew assembleDebug
```

APK输出位置：`app/build/outputs/apk/debug/app-debug.apk`

## 使用说明

- 服务仅在切换到其他应用时激活
- 每次应用启动后检测运行2秒
- 如果找到跳过按钮，会自动点击
- 无需配置 - 打开即用

## 技术规格

- **最低Android版本**: Android 7.0 (API 24)
- **目标Android版本**: Android 14 (API 34)
- **编程语言**: Kotlin

## 许可证

本项目基于MIT许可证开源 - 参见 [LICENSE](LICENSE) 文件。

---

<p align="center">
  用 ❤️ 制作 by TianshangSkipAd
</p>