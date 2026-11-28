package com.example.finalproject;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        FXMLLoader fxmlLoader = new FXMLLoader(
                HelloApplication.class.getResource("passengerdashboard.fxml")
        );

        Scene scene = new Scene(fxmlLoader.load(), 900, 720);

        stage.setTitle("Passenger Management System");
        stage.setScene(scene);
        stage.show();
    }
}
