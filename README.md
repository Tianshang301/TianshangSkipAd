# TianshangSkipAd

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

> An Android Accessibility Service that automatically skips ads during app startup

## Languages

Select your language / 选择语言 / 言語を選択:

- [English](#english)
- [中文](#中文)
- [日本語](#日本語)

---

## English

### Features

- 🎯 **Simple & Reliable** - Only detects skip keywords and clicks directly
- ⚡ **Startup Window Detection** - Only detects during app startup (2 seconds)
- 🛡️ **Low Misclick Rate** - Minimal keywords reduce false positives
- 🔒 **Privacy First** - All processing is done locally
- 📱 **Minimal Battery Usage** - Only runs during app startup

### How It Works

The service monitors app launches and detects skip buttons only during a **2-second startup window**:

```
1. Listen for TYPE_WINDOW_STATE_CHANGED (app switch detected)
2. Start 2-second detection window
3. After 300ms delay, search for skip buttons
4. If found → click → close window
5. If not found → retry up to 3 times (500ms interval)
6. After 2 seconds → stop detection completely
```

### Supported Keywords

The service detects these keywords and clicks automatically:

| Keyword | Language |
|---------|----------|
| 跳过 | Chinese (Simplified) |
| 跳過 | Chinese (Traditional) |
| SKIP | English |
| skip | English |

### Why This Design

- **Minimal keywords** = fewer false positives
- **Startup window only** = won't click normal UI buttons
- **Simple logic** = fast and reliable
- **No scoring system** = direct click when matched

### Installation

1. Download the latest APK from [Releases](https://github.com/Tianshang301/TianshangSkipAd/releases)
2. Install on your Android device
3. Open app → Grant Accessibility permission
4. Enable the service in system settings

### Building from Source

```bash
# Clone the repository
git clone https://github.com/Tianshang301/TianshangSkipAd.git
cd TianshangSkipAd

# Build debug APK
./gradlew assembleDebug
```

### Usage Notes

- The service only activates when you switch to another app
- Detection runs for 2 seconds after each app launch
- If a skip button is found, it will be clicked automatically
- No configuration needed - works out of the box

### License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 中文

### 功能特点

- 🎯 **简单可靠** - 只检测跳过关键词并直接点击
- ⚡ **启动窗口检测** - 仅在应用启动时检测（2秒）
- 🛡️ **低误点率** - 极简关键词减少误点
- 🔒 **隐私优先** - 所有处理在本地完成
- 📱 **极低耗电** - 仅在应用启动时运行

### 工作原理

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

服务检测以下关键词并自动点击：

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
- **无评分系统** = 匹配即点击

### 安装

1. 从 [Releases](https://github.com/Tianshang301/TianshangSkipAd/releases) 下载最新APK
2. 安装到Android设备
3. 打开应用 → 授予无障碍权限
4. 在系统设置中启用服务

### 从源码构建

```bash
# 克隆仓库
git clone https://github.com/Tianshang301/TianshangSkipAd.git
cd TianshangSkipAd

# 构建调试版APK
./gradlew assembleDebug
```

### 使用说明

- 服务仅在切换到其他应用时激活
- 每次应用启动后检测运行2秒
- 如果找到跳过按钮，会自动点击
- 无需配置 - 打开即用

### 许可证

本项目基于MIT许可证开源 - 参见 [LICENSE](LICENSE) 文件。

---

## 日本語

### 機能

- 🎯 **シンプルで信頼性が高い** - スキップキーワードを検出して直接クリック
- ⚡ **起動ウィンドウ検出** - アプリ起動時のみ検出（2秒）
- 🛡️ **低誤クリック率** - 最小限のキーワードで誤クリックを低減
- 🔒 **プライバシー優先** - 全ての処理はローカルで実行
- 📱 **最小限のバッテリー使用** - アプリ起動時のみ実行

### 動作原理

サービスはアプリの起動を監視し、**2秒の起動ウィンドウ**内でスキップボタンを検出：

```
1. TYPE_WINDOW_STATE_CHANGEDを監視（アプリを切り替えたことを検出）
2. 2秒の検出ウィンドウを開始
3. 300ms遅延後、スキップボタンを検索
4. 見つかれば → Click → ウィンドウを終了
5. 見つからなければ → 最大3回リトライ（500ms間隔）
6. 2秒後 → 検出を完全に停止
```

### 対応キーワード

サービスは以下のキーワードを検出し、自動的にクリックします：

| キーワード | 言語 |
|-----------|------|
| 跳过 | 中国語（簡体字） |
| 跳過 | 中国語（繁体字） |
| SKIP | 英語 |
| skip | 英語 |

### この設計にした理由

- **最小限のキーワード** = 誤クリックの低減
- **起動ウィンドウのみ** = 通常のUIボタンをClickしない
- **シンプルなロジック** = 高速で信頼性が高い
- **スコアシステムなし** = 検出したら即座にClick

### インストール

1. [Releases](https://github.com/Tianshang301/TianshangSkipAd/releases)から最新のAPKをダウンロード
2. Androidデバイスにインストール
3. アプリを開く → アクセシビリティ権限を付与
4. システム設定でサービスを有効化

### ソースからのビルド

```bash
# リポジトリをクローン
git clone https://github.com/Tianshang301/TianshangSkipAd.git
cd TianshangSkipAd

# デバッグAPKをビルド
./gradlew assembleDebug
```

### 使用上の注意

- サービスは別のアプリに切り替えたときにだけをアクティブ化
- アプリ起動後、検出は2秒間実行
- スキップボタンが見つかれば、自動的にクリック
- 設定不要 - 箱から出してすぐに使用可能

### ライセンス

このプロジェクトはMITライセンスでライセンスされています - [LICENSE](LICENSE)ファイルを参照してください。

---

<p align="center">
  Made with ❤️ by TianshangSkipAd
</p>