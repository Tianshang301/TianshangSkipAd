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

> Androidアクセシビリティサービスを使用して、アプリの起動時に広告を自動的にスキップします

## 機能

- 🎯 **シンプルで信頼性が高い** - スキップキーワードを検出して直接クリック
- ⚡ **起動ウィンドウ検出** - アプリ起動時のみ検出（2秒）
- 🛡️ **低誤クリック率** - 最小限のキーワードで誤Clickを低減
- 🔒 **プライバシー優先** - 全ての処理はローカルで実行
- 📱 **最小限のバッテリー使用** - アプリ起動時のみ実行

## 動作原理

サービスはアプリの起動を監視し、**2秒の起動ウィンドウ**内でスキップボタンを検出：

```
1. TYPE_WINDOW_STATE_CHANGEDを監視（アプリを切り替えたことを検出）
2. 2秒の検出ウィンドウを開始
3. 300ms遅延後、スキップボタンを検索
4. 見つかれば → Click → ウィンドウを終了
5. 見つからなければ → 最大3回リトライ（500ms間隔）
6. 2秒後 → 検出を完全に停止
```

## 対応キーワード

サービスは以下のキーワードを検出し、自動的にClickします：

| キーワード | 言語 |
|-----------|------|
| 跳过 | 中国語（簡体字） |
| 跳過 | 中国語（繁体字） |
| SKIP | 英語 |
| skip | 英語 |

## この設計にした理由

- **最小限のキーワード** = 誤Clickの低減
- **起動ウィンドウのみ** = 通常のUIボタンをClickしない
- **シンプルなロジック** = 高速で信頼性が高い

## インストール

1. [Releases](https://github.com/Tianshang301/TianshangSkipAd/releases)から最新のAPKをダウンロード
2. Androidデバイスにインストール
3. アプリを開く → アクセシビリティ権限を付与
4. システム設定でサービスを有効化

## ソースからのビルド

```bash
# リポジトリをクローン
git clone https://github.com/Tianshang301/TianshangSkipAd.git
cd TianshangSkipAd

# デバッグAPKをビルド
./gradlew assembleDebug
```

APK出力先：`app/build/outputs/apk/debug/app-debug.apk`

## 使用上の注意

- サービスは別のアプリに切り替えたときにだけをアクティブ化
- アプリ起動後、検出は2秒間実行
- スキップボタンが見つかれば、自動的にClick
- 設定不要 - 箱から出してすぐに使用可能

## 技術仕様

- **最小Androidバージョン**: Android 7.0 (API 24)
- **ターゲットAndroidバージョン**: Android 14 (API 34)
- **プログラミング言語**: Kotlin

## ライセンス

このプロジェクトはMITライセンスでライセンスされています - [LICENSE](LICENSE)ファイルを参照してください。

---

<p align="center">
  Made with ❤️ by TianshangSkipAd
</p>