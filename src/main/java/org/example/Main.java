package org.example;


import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.json_operations.OptionOperations;
import org.example.json_operations.SubtaskOperations;
import org.example.json_operations.TaskOperations;
import org.example.models.Colour;
import org.example.models.Subtask;
import org.example.models.Task;

import java.io.IOException;
import java.util.List;

public class Main extends Application {

    private VBox taskContainer = new VBox(10);
    private VBox subtaskPanel = new VBox(10);

    @Override
    public void start(Stage stage) throws IOException {

        RunApplication(stage);
    }

    public void RunApplication(Stage stage) throws IOException {

        HBox root = new HBox(20);
        root.setPadding(new Insets(20));

        // LEFT: Tasks
        taskContainer.setPrefWidth(400);

        TaskOperations taskOperations = new TaskOperations();

        // RIGHT: Subtasks
        subtaskPanel.setPrefWidth(300);
        subtaskPanel.setPadding(new Insets(15));

        subtaskPanel.setStyle(
                "-fx-background-color: #eeeeee;"
        );

        Label subtaskTitle = new Label("Select a task");
        subtaskTitle.setStyle(
                "-fx-font-size: 18;" +
                        "-fx-font-weight: bold;"
        );

        subtaskPanel.getChildren().add(subtaskTitle);

        refreshTaskContainer();

        root.getChildren().addAll(
                taskContainer,
                subtaskPanel
        );

        Scene scene = new Scene(root, 800, 660);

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

        colourStrip.setOnMouseClicked(event -> {
            try {
                showColourList(task, colourStrip);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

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

    private void refreshTaskContainer() throws IOException {

        taskContainer.getChildren().clear();

        TaskOperations taskOperations = new TaskOperations();

        for (Task task : taskOperations.getAllIncompleteTasks()) {

            VBox card = createTaskCard(task);

            card.setOnMouseClicked(event -> {
                try {
                    showSubtasks(task, subtaskPanel);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });

            taskContainer.getChildren().add(card);
        }
    }

    private void showColourList(Task task, Pane colourStrip) throws IOException {

        OptionOperations optionOperations = new OptionOperations();

        List<Colour> colours = optionOperations.getAllColours();

        ChoiceDialog<Colour> dialog = new ChoiceDialog<>(null, colours);

        dialog.setTitle("Select Colour");
        dialog.setHeaderText("Choose a colour");

        // Create visual colour cells
        ListView<Colour> colourList = new ListView<>();

        for (Colour colour : colours) {

            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(5));

            // Colour preview
            Pane preview = new Pane();
            preview.setPrefSize(30, 20);

            preview.setStyle(
                    "-fx-background-color: " + colour.getHex() + ";" +
                            "-fx-border-color: #999999;" +
                            "-fx-border-width: 1;"
            );

            // Colour name
            Label name = new Label(colour.getColour());

            row.getChildren().addAll(
                    preview,
                    name
            );

            colourList.getItems().add(colour);
        }

        // Tell ListView how each Colour should look
        colourList.setCellFactory(list -> new ListCell<Colour>() {

            @Override
            protected void updateItem(Colour colour, boolean empty) {

                super.updateItem(colour, empty);

                if (empty || colour == null) {
                    setGraphic(null);
                } else {

                    HBox row = new HBox(10);
                    row.setAlignment(Pos.CENTER_LEFT);

                    Pane preview = new Pane();
                    preview.setPrefSize(30, 20);

                    preview.setStyle(
                            "-fx-background-color: " +
                                    colour.getHex() + ";" +
                                    "-fx-border-color: #999999;" +
                                    "-fx-border-width: 1;"
                    );

                    Label name =
                            new Label(colour.getColour());

                    row.getChildren().addAll(
                            preview,
                            name
                    );

                    setGraphic(row);
                }
            }
        });

        Dialog<ButtonType> colourDialog = new Dialog<>();

        colourDialog.setTitle("Select Colour");
        colourDialog.setHeaderText("Choose a colour");

        ButtonType cancel = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

        colourDialog.getDialogPane().getButtonTypes().add(cancel);

        colourDialog.getDialogPane().setContent(colourList);

        // Double-click colour to select it
        colourList.setOnMouseClicked(event -> {

            if (event.getClickCount() == 1) {

                Colour selected =
                        colourList.getSelectionModel().getSelectedItem();

                if (selected != null) {

                    try {
                        TaskOperations taskOperations =
                                new TaskOperations();

                        // You will need this method
                        taskOperations.editTaskColour(
                                task.getTask_id(),
                                selected.getColour_id()
                        );

                        refreshTaskContainer();

                        colourDialog.close();

                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        });

        colourDialog.showAndWait();
    }

    private void showSubtasks(Task task, VBox subtaskPanel) throws IOException {

        subtaskPanel.getChildren().clear();

        // Task name
        Label title = new Label(task.getName());

        title.setStyle(
                "-fx-font-size: 18;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;" +
                        "-fx-text-fill: black;"
        );
        title.setOnMouseEntered(event -> {
            title.setStyle("-fx-font-size: 18;" +
                    "-fx-font-weight: bold;" +
                    "-fx-cursor: hand;" +
                    "-fx-text-fill: gray;"
            );
        });
        title.setOnMouseExited(event -> {
            title.setStyle("-fx-font-size: 18;" +
                    "-fx-font-weight: bold;" +
                    "-fx-cursor: hand;" +
                    "-fx-text-fill: black;"
            );
        });

        TextField editTitle = new TextField(task.getName());

        editTitle.setVisible(false);
        editTitle.setManaged(false);


        // Click task name
        title.setOnMouseClicked(event -> {

            title.setVisible(false);
            title.setManaged(false);

            editTitle.setVisible(true);
            editTitle.setManaged(true);

            editTitle.requestFocus();
            editTitle.selectAll();
        });

        editTitle.setStyle(
                "-fx-font-size: 18;" +
                        "-fx-font-weight: bold;"
        );

        // Press Enter to save
        editTitle.setOnAction(event -> {

            String newName = editTitle.getText().trim();

            if (!newName.isEmpty()) {
                try {
                    TaskOperations taskOperations = new TaskOperations();

                    taskOperations.editTaskName(
                            task.getTask_id(),
                            newName
                    );

                    refreshTaskContainer();

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            // Switch back to label
            editTitle.setVisible(false);
            editTitle.setManaged(false);

            title.setVisible(true);
            title.setManaged(true);
        });


        subtaskPanel.getChildren().addAll(
                title,
                editTitle
        );

        SubtaskOperations subtaskOperations = new SubtaskOperations();

        List<Subtask> subtasks = subtaskOperations.getAllSubtasks(task.getTask_id());

        for (Subtask subtask : subtasks) {
            if (subtask.getTask_id() == task.getTask_id()) {

                HBox subtaskBox = new HBox(10);

                subtaskBox.setAlignment(
                        Pos.CENTER_LEFT
                );


                // Completion circle
                Label complete = new Label(
                        subtask.getIsComplete() ? "\u25cf" : "\u25cb"
                );

                complete.setStyle(
                        "-fx-font-size: 17;" +
                                "-fx-text-fill: black;"
                );
                complete.setOnMouseEntered(event -> {
                    complete.setStyle(
                            "-fx-font-size: 17;" +
                                    "-fx-text-fill: gray;"
                    );
                });
                complete.setOnMouseExited(event -> {
                    complete.setStyle(
                            "-fx-font-size: 17;" +
                                    "-fx-text-fill: black;"
                    );
                });


                // Subtask name
                Label name = new Label(subtask.getName());

                name.setStyle(
                        "-fx-font-size: 13;" +
                                "-fx-cursor: hand;"
                );

                name.setWrapText(true);

                // TextField for editing
                TextField editName = new TextField(subtask.getName());

                editName.setVisible(false);
                editName.setManaged(false);

                // Click subtask name
                name.setOnMouseClicked(event -> {

                    name.setVisible(false);
                    name.setManaged(false);

                    editName.setVisible(true);
                    editName.setManaged(true);

                    editName.requestFocus();
                    editName.selectAll();
                });

                // Press Enter to save
                editName.setOnAction(event -> {

                    String newName = editName.getText().trim();

                    if (!newName.isEmpty()) {

                        try {
                            subtaskOperations.editSubtaskName(
                                    subtask.getSubtask_id(),
                                    newName
                            );

                            // Update the object
                            subtask.setName(newName);

                            // Update displayed label
                            name.setText(newName);

                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }

                    // Switch back to label
                    editName.setVisible(false);
                    editName.setManaged(false);

                    name.setVisible(true);
                    name.setManaged(true);
                });


                subtaskBox.getChildren().addAll(
                        complete,
                        editName,
                        name
                );

                subtaskPanel.getChildren().add(
                        subtaskBox
                );
            }
        }
    }



    public static void main(String[] args) {
        launch();
    }
}