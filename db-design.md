# DB設計書

## 1. 目的と範囲

この文書では、やること管理アプリが使うデータベースの形を決めます。データベースは情報を保存する場所、テーブルは情報を行と列で並べて保存する表です。

- データベース：MySQL
- テーブル：`todos` の1つ
- 1行：やること1件
- ログイン利用者は1人のため、利用者を識別する列は作りません。
- 画面の配置や入力部品は、別に作る画面設計書で決めます。

## 2. 要件と列の対応

| 要件・扱う情報 | 対応する列 | 保存内容 |
|---|---|---|
| やることの名前。必須、255文字以内 | `title` | 名前。空欄や半角・全角スペースだけの入力は、保存前にアプリでエラーにします。 |
| メモ。任意、255文字以内 | `detail` | メモ。入力がない場合は `NULL`（値がない状態）にできます。 |
| 指定された5種類から選ぶジャンル | `category` | 「デザイン」「マーケティング」「プログラミング」「資格」「就職活動」のいずれか。 |
| 優先度 | `priority` | `1`＝高、`2`＝中、`3`＝低。新規登録時に指定がなければ `2`（中）です。 |
| 期限。任意 | `due_date` | 日付。入力がない場合は `NULL` にできます。 |
| 完了状態 | `completed` | `1`＝完了、`0`＝未完了。新規登録時は `0` です。 |
| 1件を識別する番号 | `id` | DBが自動で増やす番号。 |
| 登録した日時 | `created_at` | DBが登録時に自動設定します。 |
| 最後に更新した日時 | `updated_at` | DBが登録時に設定し、行の更新時に自動更新します。 |

検索・表示要件との対応は次のとおりです。検索条件や並び順そのものは保存列ではなく、一覧を取得するときに使います。

| 要件 | 使う列 |
|---|---|
| 名前に検索語を含む項目を探す（部分一致） | `title` |
| 選んだジャンルと同じ項目を探す | `category` |
| 期限が近い順・遠い順に並べる | `due_date` |
| 一覧の編集・削除対象を特定する | `id` |

## 3. テーブル定義

### `todos`

| 列名 | 型 | NULL（値なし） | 既定値 | 制約・説明 |
|---|---|---:|---|---|
| `id` | `BIGINT` | 不可 | 自動採番 | 主キー（各行を一意に見分ける列）。 |
| `title` | `VARCHAR(255)` | 不可 | なし | やることの名前。255文字まで。空欄・空白だけの確認はアプリ側で行います。 |
| `detail` | `VARCHAR(255)` | 可 | なし | メモ。最大255文字。 |
| `category` | `VARCHAR(255)` | 不可 | なし | 5種類のいずれか。許可する値は制約で確認します。 |
| `priority` | `INT` | 不可 | `2` | `1`、`2`、`3` のいずれか。 |
| `due_date` | `DATE` | 可 | なし | 期限の日付。時刻は保存しません。 |
| `completed` | `BOOLEAN` | 不可 | `FALSE` | `FALSE`＝未完了、`TRUE`＝完了。MySQLでは `BOOLEAN` は `TINYINT(1)` として扱われます。 |
| `created_at` | `DATETIME` | 不可 | 現在日時 | 登録日時。 |
| `updated_at` | `DATETIME` | 不可 | 現在日時 | 更新日時。行を更新すると現在日時に変わります。 |

## 4. テーブル作成SQL（DDL）

DDL（データベースにテーブルを作る命令）は次のとおりです。`CHECK` は値が決められた範囲に入っているかをDBが確認する制約です。このSQLは `CHECK` 制約を適用する MySQL 8.0.16 以降を前提にしています。

```sql
CREATE TABLE todos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    detail VARCHAR(255) NULL,
    category VARCHAR(255) NOT NULL,
    priority INT NOT NULL DEFAULT 2,
    due_date DATE NULL,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT chk_todos_category
        CHECK (category IN ('デザイン', 'マーケティング', 'プログラミング', '資格', '就職活動')),
    CONSTRAINT chk_todos_priority
        CHECK (priority IN (1, 2, 3)),
    CONSTRAINT chk_todos_completed
        CHECK (completed IN (0, 1))
);
```

## 5. 保存・更新時の決まり

- `id` は登録ごとにDBが自動で割り当てます。利用者は入力しません。
- `created_at` と `updated_at` はDBが自動設定するため、利用者は入力しません。
- 名前の未入力、255文字超過、または半角・全角スペースだけの入力は、アプリで保存前に確認します。`NOT NULL`（NULLを許さない設定）だけでは空文字や空白だけの値を防げないためです。
- メモの255文字超過、必須ジャンル・優先度の未選択も、保存前にアプリで確認し、要件に定めたエラー文を表示します。
- ジャンル・優先度・完了状態の値は、アプリで選択肢を制限し、DBの `CHECK` 制約でも許可値を確認します。
- 期限が未入力の場合は `NULL` を保存できます。
- 完了にした日時を記録する列は作りません。
- 削除は行そのものを消します。削除した行を戻すための列や別テーブルは作りません。

## 6. 操作記録

登録・編集・削除の記録には、操作の種類と対象の `id` を含めます。要件ではテーブルは `todos` の1つだけなので、記録はこのテーブルに列や行として追加せず、アプリのログ（操作を記録する仕組み）に残します。`title` と `detail` の内容はログに含めません。

