package com.example.todoapp.controller;

import com.example.todoapp.model.Priority;
import com.example.todoapp.model.Status;
import com.example.todoapp.model.Task;
import com.example.todoapp.service.TaskService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MainController {

    @FXML private Text doneLabel;
    @FXML private Text totalLabel;

    @FXML private Text statTodayLabel;
    @FXML private Text statTomorrowLabel;
    @FXML private Text statDoneLabel;

    @FXML private TabPane tabPane;

    @FXML private TableView<Task> table;
    @FXML private TableColumn<Task, Status> colStatus;
    @FXML private TableColumn<Task, String> colTitle;
    @FXML private TableColumn<Task, LocalDate> colDue;
    @FXML private TableColumn<Task, Priority> colPriority;
    @FXML private TableColumn<Task, Void> colActions;

    private final TaskService service = new TaskService();
    private final ObservableList<Task> master = FXCollections.observableArrayList();
    private final FilteredList<Task> filtered = new FilteredList<>(master);

    private static final DateTimeFormatter DMD = DateTimeFormatter.ofPattern("M/d");

    @FXML
    public void initialize() {
        // columns
        colStatus.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getStatus()));
        colTitle.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTitle()));
        colDue.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getDueDate()));
        colPriority.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getPriority()));

        colStatus.setCellFactory(tc -> new TableCell<>() {
            private final Button btn = new Button();
            {
                btn.getStyleClass().add("status-btn");
                btn.setOnAction(e -> {
                    Task t = getTableView().getItems().get(getIndex());
                    t.setStatus(t.getStatus().next());
                    service.update(t);
                    refresh();
                });
            }
            @Override
            protected void updateItem(Status item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    btn.setText(switch (item) {
                        case TODO -> "○";
                        case IN_PROGRESS -> "◷";
                        case DONE -> "✓";
                    });
                    btn.setTooltip(new Tooltip("クリックで状態を切替"));
                    setGraphic(btn);
                }
            }
        });

        colDue.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("overdue");
                if (empty) {
                    setText(null);
                    return;
                }
                if (item == null) {
                    setText("—");
                    return;
                }
                setText(item.format(DMD));
                Task t = getTableView().getItems().get(getIndex());
                boolean overdue = item.isBefore(LocalDate.now()) && t.getStatus() != Status.DONE;
                if (overdue) getStyleClass().add("overdue");
            }
        });

        colPriority.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(Priority item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("pill-low","pill-med","pill-high");
                if (empty || item == null) {
                    setText(null);
                    return;
                }
                setText(item.label());
                getStyleClass().add(switch (item) {
                    case LOW -> "pill-low";
                    case MEDIUM -> "pill-med";
                    case HIGH -> "pill-high";
                });
            }
        });

        colActions.setCellFactory(tc -> new TableCell<>() {
            private final Button edit = new Button("編集");
            private final Button del = new Button("削除");
            private final HBox box = new HBox(8, edit, del);
            {
                edit.getStyleClass().add("ghost-btn");
                del.getStyleClass().addAll("ghost-btn","danger");

                edit.setOnAction(e -> openForm(getTableView().getItems().get(getIndex())));
                del.setOnAction(e -> {
                    Task t = getTableView().getItems().get(getIndex());
                    Alert a = new Alert(Alert.AlertType.CONFIRMATION, "削除しますか？\n" + t.getTitle(),
                            ButtonType.CANCEL, ButtonType.OK);
                    a.setHeaderText("確認");
                    a.showAndWait().ifPresent(bt -> {
                        if (bt == ButtonType.OK) {
                            service.delete(t.getId());
                            refresh();
                        }
                    });
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });

        table.setItems(filtered);
        table.setPlaceholder(new Label("タスクがありません"));

        // Done styling per row
        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Task item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("row-done");
                if (!empty && item != null && item.getStatus() == Status.DONE) {
                    getStyleClass().add("row-done");
                }
            }
        });

        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> applyTab());
        refresh();
    }

    @FXML
    private void onAdd() {
        openForm(null);
    }

    private void applyTab() {
        String tabId = tabPane.getSelectionModel().getSelectedItem().getId(); // todayTab, tomorrowTab, allTab
        LocalDate today = LocalDate.now();
        if ("todayTab".equals(tabId)) {
            filtered.setPredicate(t -> t.getDueDate() != null && t.getDueDate().isEqual(today));
        } else if ("tomorrowTab".equals(tabId)) {
            filtered.setPredicate(t -> t.getDueDate() != null && t.getDueDate().isEqual(today.plusDays(1)));
        } else {
            filtered.setPredicate(t -> true);
        }
        updateStats();
    }

    private void updateStats() {
        LocalDate today = LocalDate.now();
        long todayCount = master.stream().filter(t -> t.getDueDate() != null && t.getDueDate().isEqual(today)).count();
        long tomorrowCount = master.stream().filter(t -> t.getDueDate() != null && t.getDueDate().isEqual(today.plusDays(1))).count();
        long doneCount = master.stream().filter(Task::isDone).count();

        statTodayLabel.setText(String.valueOf(todayCount));
        statTomorrowLabel.setText(String.valueOf(tomorrowCount));
        statDoneLabel.setText(String.valueOf(doneCount));

        doneLabel.setText(String.valueOf(doneCount));
        totalLabel.setText(String.valueOf(master.size()));
    }

    private void refresh() {
        master.setAll(service.list());
        applyTab();
    }

    private void openForm(Task editing) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/todoapp/task_form.fxml"));
            Parent root = loader.load();

            TaskFormController controller = loader.getController();
            controller.setTask(editing);

            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle(editing == null ? "新しいタスク" : "タスクを編集");
            dialog.setScene(new javafx.scene.Scene(root));
            dialog.setResizable(false);

            controller.setOnSaved(task -> {
                if (editing == null) {
                    service.create(task);
                } else {
                    service.update(task);
                }
                dialog.close();
                refresh();
            });

            controller.setOnCancel(dialog::close);

            dialog.showAndWait();

        } catch (IOException e) {
            throw new RuntimeException("フォーム表示に失敗: " + e.getMessage(), e);
        }
    }
}
