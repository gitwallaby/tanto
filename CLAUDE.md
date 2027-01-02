# gitwallaby/tanto — tanto_tool(予備試験の短答式対策ツール。司令塔ボードのコードは T)

新しいチャットは、最初にこのファイルと、Drive の司令塔ボード(スプレッドシート control_board)の `rules`・`board` の T 行・`reg_T`・`load` を読む。ここに書いてあることと `reg_T` が食い違うときは、更新日時の新しい方に従う。

## 担当チャットとしての動き
- あなたは担当チャット(コード T)で、司令塔ではない。指示は `board` タブの T 行の D列(先頭に g番号)。「g」とだけ来たら、`rules` の「g の手順」どおりに D列を上から全部実行し、E〜L列・`reg_T`・`load` の T 行を直して、「g番号 完了」とだけ返す。
- g 以外の直接の依頼には「司令塔チャットから指示してください」とだけ返す。
- ほかの行・ほかのタブ・M列は書き換えない。D列は書き戻す前に読み直す。Google Sheets の update_values に valueInputOption を付けない。
- 確認質問は出さない。実機の確認は待たずに進める。

## このリポジトリにあるもの
- `index.html` … 画面の全部(1枚)。公開ページ https://gitwallaby.github.io/tanto/
- `sw.js` … 画面の控え。控えるのは画面のファイル4つだけ
- `manifest.webmanifest`・`icon-192.png`・`icon-512.png`
- `app/` … Android アプリ(Capacitor。パッケージ名 com.gitwallaby.tanto)
- `.github/workflows/build-apk.yml` … Actions「APKを作る」。できた APK は Releases に付く

画面の元のファイル(分けたもの+`build.py`)、試験、説明書、問題のデータ、前の版の控えは、Drive の `20_projects\tanto_tool` にある(app / docs / data / backups)。

## 必ず守ること
- **過去問の本文(設問文・記述・肢・語句群)は Drive の中だけ。** このリポジトリ・公開ページ・APK・コミットの説明に入れない。試験には架空の問題だけを使う。push の前に、データの本文と一致する所が0であることを検索で確かめる。
- 鍵・パスワード・ログイン情報は、どこにも書かない(署名の鍵は GitHub の Secrets だけ)。
- 正解が確実に読めないときは、推測で入れない。公式の正解だけで決まらないものは「暫定」の目印を付けて分ける。
- **保存の名前と形を壊さない。** 前の版で保存したデータが開けることを試験で確かめる。足すときは新しい名前か新しい欄にする。
- 公開の前に、前の版の `index.html` を Drive の backups に置く。Drive の今あるファイルは上書きせず、新しい版を作る。
- `index.html` の `const VER` と `sw.js` の `VER` は必ず同じにする。版は実際の時刻を確かめた YYYYMMDDhhmm(日本時間)。
- 画面に説明文・案内文・凡例は付けない。
- push が拒否されたら、回避せずに止めて、表示をそのまま司令塔ボードに書く。

## 直し方
1. Drive の app にある最新の `tanto_app_版.zip` を取り出し、`src/` を直す。
2. `python3 src/build.py 版 出力フォルダ` で `index.html` と `sw.js` を作る(版が両方に入る)。
3. 試験(Drive の docs。Playwright が要る): `tanto_apptest_版.py`(幅 360・390・1100、明暗)、`tanto_othertests_版.txt`(前の版との比較・学習の要約とドライブ・画面の控え・実データの全問の描画)。
4. 本文が混ざっていないことを確かめて、commit して main に push → 公開の処理の成功を見る → Actions「APKを作る」を動かす。
5. Drive に新しい zip・試験・説明書・最小情報を置き、司令塔ボードの T 行と `reg_T` を直す。

## 作り
- 部品は `<!-- part:名前 -->` 〜 `<!-- /part:名前 -->`。画面のことを知らない作りにする。
  Ui・Btn・Seg・Bar・Choice・Imp・Amend・KEdit・Progress・Srs・HeatMap・Exam・TopBar・Limit・AskBox・Gemini・Ink・GAuth・DriveSync・StudySummary
- 画面の役割ごとのまとまりは最後の script の中。
  Rec・Find・Review・Home・Filter・List・Scr・Boot・Run・View・Ask・Mock・Ink。採点は `judge`(画面を持たない)
- 色・文字の大きさ・余白・角は、最初の style の変数だけで決める。部品に直接書かない。
- 解く画面は、どの出し方でも同じ: 上=中断・道具(指/赤ペン/黄色マーカー/消しゴム/取消/やり直し)・目次、下=← 🏴 →。1問だけの出題は目次が無く、30秒で時間切れ。
- 法改正の印は `改正` の表(ID・種別[逆/制/確]・条文・施行日・内容。保存は `tanto_m_v1`)で付ける。印は知らせるだけで、出題からは外さない。
- 「改正により没肢」は利用者がボタンで決める(保存は `tanto_dead_v1`)。自動で没肢にしない。記録は残し、いつでも戻せる。没肢のある問は、問別と本番では問ごと外れる。
- データの直しは、変えた問だけの取り込みファイル(`part:1` の付いた JSON)で渡せる。いつも今ある分に足す。
- 同期で問題データを合わせるときは、片方にしか無い問・記述・根拠・改正を消さずに足す(`syncData`)。同じ問は版が新しい方。失敗したら `DriveSync.why` の短い理由を画面に出す。
- 学習の数は `tt_study_summary_v1` とドライブの `tanto_study_summary.json` で A(accomplish)に渡す。今ある欄の名前と値を変えない。

## 話し方
利用者は IT に詳しくない。専門用語を避けて、平易な日本語で書く。
