package com.example;

import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class MainController {

    @FXML private Label statusLabel;
    @FXML private TextField titleField;
    @FXML private TextArea memoArea;
    @FXML private ListView<Task> taskListView;

    private final TaskRepository repository = new SqliteTaskRepository();
    private final ObservableList<Task> items = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        taskListView.setItems(items);

        // ListView の表示形式（[TODO] タイトル）
        taskListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Task item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("[" + item.getStatus() + "] " + item.getTitle());
                }
            }
        });

        // 選択したタスクをフォームに反映
        taskListView.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, old, selected) -> {
                    if (selected == null) return;
                    titleField.setText(selected.getTitle());
                    memoArea.setText(selected.getMemo());
                });

        reload();
    }

    @FXML
    private void onAdd() {
        String title = textOrEmpty(titleField.getText()).trim();
        String memo  = textOrEmpty(memoArea.getText()).trim();

        if (title.isBlank()) {
            alert("タイトルを入力してください");
            return;
        }

        repository.insert(new Task(title, memo));

        titleField.clear();
        memoArea.clear();
        reload();
    }

    // ★更新（Update）
    @FXML
    private void onUpdate() {
        Task selected = taskListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alert("更新するタスクを選択してください");
            return;
        }

        String title = textOrEmpty(titleField.getText()).trim();
        String memo  = textOrEmpty(memoArea.getText()).trim();

        if (title.isBlank()) {
            alert("タイトルを入力してください");
            return;
        }

        // 選択中のIDを保持したまま更新
        selected.setTitle(title);
        selected.setMemo(memo);

        repository.update(selected);

        reload();
        // 更新後も選択を残したい場合（id一致で再選択）
        reselectById(selected.getId());
    }

    // ★削除（Delete）
    @FXML
    private void onDelete() {
        Task selected = taskListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alert("削除するタスクを選択してください");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("削除確認");
        confirm.setHeaderText(null);
        confirm.setContentText("本当に削除しますか？\n\n" + selected.getTitle());

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        repository.deleteById(selected.getId());

        titleField.clear();
        memoArea.clear();
        reload();
    }

    private void reload() {
        List<Task> all = repository.findAll();
        items.setAll(all);
        statusLabel.setText("登録件数: " + all.size());
    }

    private void reselectById(int id) {
        for (Task t : items) {
            if (t.getId() == id) {
                taskListView.getSelectionModel().select(t);
                taskListView.scrollTo(t);
                break;
            }
        }
    }

    private String textOrEmpty(String s) {
        return s == null ? "" : s;
    }

    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle("入力エラー");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
