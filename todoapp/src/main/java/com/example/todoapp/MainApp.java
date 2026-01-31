package com.example.todoapp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/com/example/todoapp/main.fxml"));
        Scene scene = new Scene(loader.load(), 940, 680);
        scene.getStylesheets().add(MainApp.class.getResource("/com/example/todoapp/css/app.css").toExternalForm());

        stage.setTitle("TodoApp (JavaFX)");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
