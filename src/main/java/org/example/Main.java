package org.example;


import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        BorderPane root = new BorderPane();

        HBox topBar = new HBox(10);
        topBar.getChildren().addAll(
                new Button("Home"),
                new Button("Settings")
        );

        VBox sidebar = new VBox(10);
        sidebar.getChildren().addAll(
                new Button("Tasks"),
                new Button("Teams"),
                new Button("Organisations")
        );

        Label content = new Label("Your tasks go here");

        root.setTop(topBar);
        root.setLeft(sidebar);
        root.setCenter(content);

        Scene scene = new Scene(root, 600, 400);

        stage.setTitle("My App");
        stage.setScene(scene);
        stage.show();
    }


    public static void main(String[] args) {
        launch();
    }
}