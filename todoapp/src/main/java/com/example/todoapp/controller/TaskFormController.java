package com.example.todoapp.controller;

import com.example.todoapp.model.Priority;
import com.example.todoapp.model.Status;
import com.example.todoapp.model.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.text.Text;

import java.time.LocalDate;
import java.util.function.Consumer;

public class TaskFormController {

    @FXML private Text titleLabel;
    @FXML private TextField titleField;
    @FXML private TextArea descArea;
    @FXML private ComboBox<Priority> priorityBox;
    @FXML private ComboBox<Status> statusBox;
    @FXML private DatePicker duePicker;

    private Task task; // 編集対象（nullなら新規）
    private Consumer<Task> onSaved = t -> {};
    private Runnable onCancel = () -> {};

    @FXML
    public void initialize() {
        priorityBox.getItems().setAll(Priority.values());
        statusBox.getItems().setAll(Status.values());

        priorityBox.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Priority item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.label());
            }
        });
        priorityBox.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Priority item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.label());
            }
        });

        statusBox.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Status item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.label());
            }
        });
        statusBox.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Status item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.label());
            }
        });

        // defaults
        priorityBox.setValue(Priority.MEDIUM);
        statusBox.setValue(Status.TODO);
        duePicker.setValue(null);
        duePicker.setPromptText("未設定");
    }

    public void setTask(Task editing) {
        this.task = editing;
        if (editing == null) {
            titleLabel.setText("新しいタスク");
            return;
        }

        titleLabel.setText("タスクを編集");
        titleField.setText(editing.getTitle());
        descArea.setText(editing.getDescription());
        priorityBox.setValue(editing.getPriority());
        statusBox.setValue(editing.getStatus());
        duePicker.setValue(editing.getDueDate());
    }

    public void setOnSaved(Consumer<Task> onSaved) {
        this.onSaved = onSaved == null ? t -> {} : onSaved;
    }

    public void setOnCancel(Runnable onCancel) {
        this.onCancel = onCancel == null ? () -> {} : onCancel;
    }

    @FXML
    private void onSave() {
        String title = titleField.getText() == null ? "" : titleField.getText().trim();
        if (title.isBlank()) {
            new Alert(Alert.AlertType.WARNING, "タスク名を入力してください").showAndWait();
            return;
        }

        Task out = (task == null) ? new Task() : task;

        out.setTitle(title);
        out.setDescription(descArea.getText());
        out.setPriority(priorityBox.getValue() == null ? Priority.MEDIUM : priorityBox.getValue());
        out.setStatus(statusBox.getValue() == null ? Status.TODO : statusBox.getValue());
        LocalDate due = duePicker.getValue();
        out.setDueDate(due);

        onSaved.accept(out);
    }

    @FXML
    private void onCancel() {
        onCancel.run();
    }
}
