# TianshangSkipAd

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

> An Android Accessibility Service that automatically skips ads on any app

## Languages

Select your language / 选择语言 / 言語を選択:

- [English](#english)
- [中文](#中文)
- [日本語](#日本語)

---

## English

### Features

- 🎯 **Smart Ad Detection** - Uses confidence scoring system to accurately identify skip buttons
- 🛡️ **Low Misclick Rate** - Multi-factor validation prevents clicking normal buttons
- ⚡ **Fast Response** - Detects and clicks within 500ms
- 🔒 **Privacy First** - All processing is done locally, no data is collected or uploaded
- 🎛️ **Adjustable Threshold** - User can configure confidence threshold

### How It Works

The app uses Android Accessibility Service to monitor screen changes and automatically click "skip" buttons when detected. The confidence scoring system evaluates:

| Feature | Score |
|---------|-------|
| Strict text match ("跳过"/"SKIP") | +40 |
| Text contains "跳过" | +20 |
| Button at screen edge | +15 |
| Small button size | +10 |
| Countdown text detected | +30 |
| Has normal action buttons | -50 |

Only buttons with score ≥ threshold (default: 60) will be clicked.

### Installation

1. Download the latest APK from [Releases](https://github.com/tianshangskipad/TianshangSkipAd/releases)
2. Install on your Android device
3. Open app → Grant Accessibility permission
4. Enable the service in system settings

### Building from Source

```bash
# Clone the repository
git clone https://github.com/tianshangskipad/TianshangSkipAd.git
cd TianshangSkipAd

# Build debug APK
./gradlew assembleDebug

# Build release APK (requires signing)
./gradlew assembleRelease
```

### Configuration

The service can be controlled programmatically:

```kotlin
// Enable/disable the service
service.setEnabled(true)

// Set confidence threshold (0-100)
service.setThreshold(60)

// Get current threshold
val threshold = service.getThreshold()
```

### License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 中文

### 功能特点

- 🎯 **智能广告检测** - 使用置信度评分系统精准识别跳过按钮
- 🛡️ **低误点率** - 多重验证防止误点正常按钮
- ⚡ **快速响应** - 500ms内检测并点击
- 🔒 **隐私优先** - 所有处理在本地完成，不收集不上传数据
- 🎛️ **可调阈值** - 用户可配置置信度阈值

### 工作原理

应用使用Android无障碍服务监听屏幕变化，在检测到"跳过"按钮时自动点击。置信度评分系统评估：

| 特征 | 分数 |
|---------|-------|
| 严格文本匹配("跳过"/"SKIP") | +40 |
| 文本包含"跳过" | +20 |
| 按钮在屏幕边缘 | +15 |
| 小尺寸按钮 | +10 |
| 检测到倒计时文本 | +30 |
| 存在正常操作按钮 | -50 |

只有分数≥阈值(默认:60)的按钮才会被点击。

### 安装

1. 从 [Releases](https://github.com/tianshangskipad/TianshangSkipAd/releases) 下载最新APK
2. 安装到Android设备
3. 打开应用 → 授予无障碍权限
4. 在系统设置中启用服务

### 从源码构建

```bash
# 克隆仓库
git clone https://github.com/tianshangskipad/TianshangSkipAd.git
cd TianshangSkipAd

# 构建调试版APK
./gradlew assembleDebug

# 构建发布版APK(需要签名)
./gradlew assembleRelease
```

### 配置

服务可通过代码控制:

```kotlin
# 启用/禁用服务
service.setEnabled(true)

# 设置置信度阈值(0-100)
service.setThreshold(60)

# 获取当前阈值
val threshold = service.getThreshold()
```

### 许可证

本项目基于MIT许可证开源 - 参见 [LICENSE](LICENSE) 文件。

---

## 日本語

### 機能

- 🎯 **スマート広告検出** - 信頼度スコアシステムでスキップボタンを正確に識別
- 🛡️ **低誤クリック率** - 多要素検証で通常のボタンを誤クリック防止
- ⚡ **高速応答** - 500ms以内で検出とクリック
- 🔒 **プライバシー優先** - 全ての処理はローカルで行い、データ収集やアップロードなし
- 🎛️ **調整可能な閾値** - ユーザーが信頼度閾値を構成可能

### 動作原理

Androidアクセシビリティサービスを使用して画面の変更を監視し、「スキップ」ボタンを検出すると自動的にクリックします。信頼度スコアシステム评估：

| 機能 | スコア |
|---------|-------|
| 完全テキスト一致("跳过"/"SKIP") | +40 |
| テキストが"跳过"を含む | +20 |
| ボタンが画面端にある | +15 |
| 小さいボタンサイズ | +10 |
| カウントダウンテキスト検出 | +30 |
| 通常のアクションボタンがある | -50 |

スコア≥閾値(デフォルト:60)のボタンのみがクリックされます。

### インストール

1. [Releases](https://github.com/tianshangskipad/TianshangSkipAd/releases)から最新のAPKをダウンロード
2. Androidデバイスにインストール
3. アプリを開く → アクセシビリティ権限を付与
4. システム設定でサービスを有効化

### ソースからのビルド

```bash
# リポジトリをクローン
git clone https://github.com/tianshangskipad/TianshangSkipAd.git
cd TianshangSkipAd

# デバッグAPKをビルド
./gradlew assembleDebug

# リリースAPKをビルド(署名が必要)
./gradlew assembleRelease
```

### 設定

サービスはプログラムで制御できます：

```kotlin
# サービスの有効/無効
service.setEnabled(true)

# 信頼度閾値を設定(0-100)
service.setThreshold(60)

# 現在の閾値を取得
val threshold = service.getThreshold()
```

### ライセンス

このプロジェクトはMITライセンスでライセンスされています - [LICENSE](LICENSE)ファイルを参照してください。

---

<p align="center">
  Made with ❤️ by TianshangSkipAd
</p>