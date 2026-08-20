package org.example;


import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.json_operations.OptionOperations;
import org.example.json_operations.TaskOperations;
import org.example.models.Task;

import java.io.IOException;
import java.util.List;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        TestTaskCard(stage);
    }

    public void TestTaskCard(Stage stage) throws IOException {

        VBox rootVBox = new VBox(10);
        TaskOperations taskOperations = new TaskOperations();


        for (Task task : taskOperations.getAllIncompleteTasks()) {

            VBox card = createTaskCard(task);

            rootVBox.getChildren().add(card);
        }

        Scene scene = new Scene(rootVBox, 500, 600);

        stage.setTitle("My App");
        stage.setScene(scene);
        stage.show();
    }

    private VBox createTaskCard(Task task) {

        VBox card = new VBox(0);

        card.setStyle(
                "-fx-border-color: #cccccc;" +
                        "-fx-border-width: 1;" +
                        "-fx-background-color: #f9f9f9;"
        );
        card.setOnMouseEntered(event -> {
            card.setStyle(
                    "-fx-border-color: #000000;" +
                            "-fx-border-width: 1;" +
                            "-fx-background-color: #D3D3D3;"
            );
        });
        card.setOnMouseExited(event -> {
            card.setStyle(
                    "-fx-border-color: #cccccc;" +
                            "-fx-border-width: 1;" +
                            "-fx-background-color: #f9f9f9;"
            );
        });

        card.setOnMouseClicked(event -> {
            TestShowTaskInfo(task);
        });

        //Colour strip
        Pane colourStrip = new Pane();
        colourStrip.setPrefHeight(8);

        OptionOperations optionOperations;

        try {
            optionOperations = new OptionOperations();
            String colour = optionOperations.getColourHex(task.getColour_id());

            if (colour == null) {
                colour = "#D3D3D3";
            }

            colourStrip.setStyle(
                    "-fx-background-color: " + colour + ";"
            );

        } catch (IOException e) {
            colourStrip.setStyle(
                    "-fx-background-color: #D3D3D3;"
            );
        }

        //Main content
        HBox content = new HBox(10);
        content.setStyle("-fx-padding: 8;");

        //Completion circle
        Label complete = new Label(
                task.getIsComplete() ? "\u25cf" : "\u25cb"
        );
        complete.setStyle(
                        "-fx-font-size: 18;" +
                        "-fx-text-fill: black;"
        );
        complete.setOnMouseEntered(event -> {
            complete.setStyle(
                            "-fx-font-size: 18;" +
                            "-fx-text-fill: gray;"
            );
        });
        complete.setOnMouseExited(event -> {
            complete.setStyle(
                            "-fx-font-size: 18;" +
                            "-fx-text-fill: black;"
            );
        });

        //Task name
        Label name = new Label(task.getName());

        name.setStyle(
                "-fx-font-size: 13;"
        );
        name.setWrapText(true);


        //Comment icon
        Label comment = new Label("\ud83d\udcc4");

        Label tooltipLabel = new Label(task.getComment());
        tooltipLabel.setWrapText(true);
        tooltipLabel.setPrefWidth(300);

        Tooltip commentTooltip = new Tooltip();
        commentTooltip.setGraphic(tooltipLabel);
        commentTooltip.setShowDelay(Duration.ZERO);

        comment.setTooltip(commentTooltip);

        comment.setStyle(
                "-fx-font-size: 18;" +
                        "-fx-text-fill: gray;"
        );
        comment.setOnMouseEntered(event ->{
            comment.setStyle(
                    "-fx-font-size: 18;" +
                    "-fx-text-fill: black;"
            );
        });
        comment.setOnMouseExited(event ->{
            comment.setStyle(
                    "-fx-font-size: 18;" +
                    "-fx-text-fill: gray;"
            );
        });

        //Subtasks button
        Button subtasks = new Button("\u25bc");

        subtasks.setStyle(
                "-fx-padding: 3 8;" +
                        "-fx-font-size: 11;"
        );

        // Delete button
        Button delete = new Button("\u2717");

        delete.setStyle(
                "-fx-padding: 3 8;" +
                        "-fx-text-fill: red;"
        );

        content.getChildren().addAll(
                complete,
                name,
                comment,
                subtasks,
                delete
        );

        card.getChildren().addAll(
                colourStrip,
                content
        );

        return card;
    }


    public void TestTask(Stage stage) throws IOException {
        VBox rootVBox = new VBox(10);
        rootVBox.setPadding(new Insets(20));

        TaskOperations taskOperations = new TaskOperations();
        OptionOperations optionOperations = new OptionOperations();

        for (Task task : taskOperations.getAllIncompleteTasks()) {

            Button taskButton = new Button(task.getName());

            String hex = optionOperations.getColourHex(task.getColour_id());
            taskButton.setStyle("-fx-background-color: " + hex + ";");

            taskButton.setOnMouseEntered(event -> {
                taskButton.setStyle("-fx-background-color: #AAAAAA;");
            });
            taskButton.setOnMouseExited(event -> {
                taskButton.setStyle("-fx-background-color: " + hex + ";");
            });

            taskButton.setOnAction(event -> {
                TestShowTaskInfo(task);
            });

            rootVBox.getChildren().add(taskButton);
        }

        Scene scene = new Scene(rootVBox, 500, 300);


        stage.setTitle("My App");
        stage.setScene(scene);
        stage.show();
    }

    public void TestShowTaskInfo(Task task){

        Stage taskStage = new Stage();

        VBox root = new VBox(10);
        root.setPadding(new Insets(20));

        Label taskId = new Label(
                "task_id: " + task.getTask_id()
        );

        Label colourId = new Label(
                "colour_id: " + task.getColour_id()
        );

        Label name = new Label(
                "name: " + task.getName()
        );

        Label comment = new Label(
                "comment: " + task.getComment()
        );

        Label complete = new Label(
                "isComplete: " + task.getIsComplete()
        );

        root.getChildren().addAll(
                taskId,
                colourId,
                name,
                comment,
                complete
        );

        Scene scene = new Scene(root, 400, 250);

        taskStage.setTitle(task.getName());
        taskStage.setScene(scene);
        taskStage.show();
    }



    public static void main(String[] args) {
        launch();
    }
}