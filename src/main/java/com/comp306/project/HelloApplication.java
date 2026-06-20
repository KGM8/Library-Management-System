package com.comp306.project;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/comp306/project/views/Login.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 650);
        scene.getStylesheets().add(getClass().getResource("/com/comp306/project/styles.css").toExternalForm());
        stage.setTitle("Library Management System");
        stage.setScene(scene);
        stage.show();
    }
}
