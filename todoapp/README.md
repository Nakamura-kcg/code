# JavaFX TodoApp (React版のタスク機能を移植)

## 実行
```bash
mvn clean javafx:run
```

## できること
- タスクCRUD（追加/編集/削除）
- ステータス切替（未着手 → 進行中 → 完了 → 未着手）
- 優先度（低/中/高）
- 期限（未設定OK）
- タブ（今日 / 明日 / すべて）でフィルタ
- SQLite（todo.db）に永続化

## DB
実行ディレクトリに `todo.db` が作成されます。
