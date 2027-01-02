# AIME

[shunti IME](https://github.com/shuntilettuce/Japanese-IME-for-HarmonyOS-next) の Android 版を、自分用にいじったフォークです。
せっかくなので公開しておきます。変換は小型AI（shuntelligence）で端末の中だけで行い、通信はしません。

原作者は shuntilettuce さんです。変換エンジン・辞書・モデルは本家のものを使っています。
不具合や要望は本家ではなくこちらへどうぞ。

## 本家からの変更点

- 名前を AIME に変更（アプリ名・IME名）。応援セクションを削除
- 黒テーマを追加（背景 #000000）。設定画面も黒テーマで純黒になる
- 設定画面を「設定 / 辞書」の2タブに分割。登録した単語の一覧は辞書タブでだけ表示
- クリップボード貼り付け機能を削除（候補チップ・履歴画面・保存・Provider まで一式）
- GODAN 入力を削除（フリック / QWERTY のみ）
- 片手モードを削除（フローティングは残置）
- フォントを端末のシステムフォントに変更（同梱フォントは未使用）
- キー文字を拡大（QWERTY 英字 20dp・数字段 18dp、フリック 25dp）、候補は 16sp
- QWERTY の高さ比例の文字圧縮を除去。英字モードでも「-」キーを残し、a〜l の位置をかなモードと固定
- テンキーのフリックを削除（指がずれても中央の数字で確定）
- 候補バーの高さを調整可能に（70〜130%）。キーボード高さの下限も 70% に
- キーボード下の余白を 0〜20px・1px 刻みに変更

## ビルド

必要なもの: Android Studio（compileSdk 36）、NDK 27.2.12479018

辞書とモデルはリポジトリに入っていないので、本家の Release から取得して置きます。

- `kkc_lex_v6.bin` → `kkc_lex.bin` にリネームして `entry/src/main/resources/rawfile/`
- `kkc_model_s9v5.bin` → `kkc_model.bin` にリネームして `entry/src/main/resources/rawfile/`
- `kkc_model_xs6v5.bin` → `kkc_model_light.bin` にリネームして `models/`

取得先は `tools/ai_assets.json` に記録されています（`python tools/fetch_ai_assets.py` でも取得できます）。

その後 `android/` を Android Studio で開くか、`android` で `gradlew assembleDebug`。

## ライセンス

- アプリのコードと変換モデル（shuntelligence）: MIT License（[LICENSE](./LICENSE)、Copyright (c) 2026 shuntilettuce）
- 変換辞書（shuntorge、`kkc_lex.bin`）: Wikipedia 日本語版と JMdict/EDICT のデータを含むため、辞書ファイル全体は CC BY-SA 4.0
- その他の第三者データ・フォントの表示: [THIRD_PARTY_NOTICES.md](./THIRD_PARTY_NOTICES.md) と [NOTICE](./NOTICE)
