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

        subtaskPanel.setOnMouseClicked(event -> {
            event.consume();
        });

        root.setOnMouseClicked(event -> {
            clearSubtaskPanel();
        });

        VBox taskSection = new VBox(10);
        taskSection.setPrefWidth(400);

        HBox newTask = createNewTaskField();
        newTask.setAlignment(Pos.CENTER);

        taskSection.getChildren().addAll(
                newTask,
                taskContainer
        );

        // RIGHT: Subtasks
        subtaskPanel.setPrefWidth(310);
        subtaskPanel.setPadding(new Insets(10));

        subtaskPanel.setStyle(
                "-fx-background-color: #eeeeee;"
        );

        refreshTaskContainer();

        root.getChildren().addAll(
                taskSection,
                subtaskPanel
        );

        Scene scene = new Scene(root, 800, 720);

        stage.setTitle("WhatWhenToDoV2");
        stage.setScene(scene);
        stage.show();
    }

    private VBox createTaskCard(Task task) throws IOException {

        TaskOperations taskOperations = new TaskOperations();

        VBox card = new VBox(0);

        card.setStyle(
                "-fx-border-color: #cccccc;" +
                        "-fx-border-width: 2;" +
                        "-fx-background-color: #f9f9f9;"
        );
        String whiteColour = "#f9f9f9";
        card.setOnMouseEntered(event -> {
            card.setStyle(
                    "-fx-border-color: #000000;" +
                            "-fx-border-width: 2;" +
                            "-fx-background-color: " + darkenColour(whiteColour) + ";"
            );
        });
        card.setOnMouseExited(event -> {
            card.setStyle(
                    "-fx-border-color: #cccccc;" +
                            "-fx-border-width: 2;" +
                            "-fx-background-color: #f9f9f9;"
            );
        });

        // Colour strip
        Pane colourStrip = new Pane();
        colourStrip.setPrefHeight(8);

        OptionOperations optionOperations;

        try {
            optionOperations = new OptionOperations();

            String colour = optionOperations.getColourHex(task.getColour_id());

            if (colour == null) {
                colour = "#D3D3D3";
            }

            final String originalColour = colour;
            final String darkerColour = darkenColour(colour);

            colourStrip.setStyle(
                    "-fx-background-color: " + originalColour + ";"
            );

            colourStrip.setOnMouseEntered(event -> {
                colourStrip.setStyle(
                        "-fx-background-color: " + darkerColour + ";"
                );
            });

            colourStrip.setOnMouseExited(event -> {
                colourStrip.setStyle(
                        "-fx-background-color: " + originalColour + ";"
                );
            });

        } catch (IOException e) {

            colourStrip.setStyle(
                    "-fx-background-color: #D3D3D3;"
            );
        }

        colourStrip.setOnMouseClicked(event -> {
            try {
                event.consume();

                showColourList(task, colourStrip);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        //Main content
        HBox content = new HBox(10);
        content.setStyle("-fx-padding: 8;");

        //Completion circle
        Label complete = new Label(task.getIsComplete() ? "\u25cf" : "\u25cb");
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
        complete.setOnMouseClicked(event -> {
            try {

                event.consume();//makes it so I don't click on the main task when pressing the complete button

                taskOperations.completeTask(task.getTask_id());
                clearSubtaskPanel();
                refreshTaskContainer();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        //Task name
        Label name = new Label(task.getName());

        name.setStyle(
                "-fx-font-size: 13;"
        );
        name.setWrapText(true);

        HBox.setHgrow(name, Priority.ALWAYS);

        Region commentSpacer = new Region();
        HBox.setHgrow(commentSpacer, Priority.ALWAYS);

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
        comment.setOnMouseClicked(event -> {
            showComment(task, subtaskPanel);

            event.consume();
        });

        content.getChildren().addAll(
                complete,
                name,
                commentSpacer,
                comment
        );

        card.getChildren().addAll(
                colourStrip,
                content
        );

        return card;
    }

    private HBox createNewTaskField() throws IOException {

        HBox box = new HBox();

        Label newTask = new Label("+ New Task");

        newTask.setStyle(
                "-fx-font-size: 18;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: black;" +
                        "-fx-cursor: hand;"
        );
        newTask.setOnMouseEntered(event -> {
            try {
                TaskOperations taskOperations = new TaskOperations();

                if (taskOperations.getAllIncompleteTasks().size() >= 10) {
                    newTask.setStyle(
                            "-fx-font-size: 18;" +
                                    "-fx-font-weight: bold;" +
                                    "-fx-text-fill: #8B0000;" +
                                    "-fx-cursor: hand;"
                    );
                } else {
                    newTask.setStyle(
                            "-fx-font-size: 18;" +
                                    "-fx-font-weight: bold;" +
                                    "-fx-text-fill: #228B22;" +
                                    "-fx-cursor: hand;"
                    );
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        newTask.setOnMouseExited(event ->{
            newTask.setStyle(
                    "-fx-font-size: 18;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: black;" +
                            "-fx-cursor: hand;"
            );
        });

        // Text field for editing
        TextField editNewTask = new TextField();

        editNewTask.setVisible(false);
        editNewTask.setManaged(false);


        // Click label
        newTask.setOnMouseClicked(event -> {

            try {
                TaskOperations taskOperations = new TaskOperations();

                if(taskOperations.getAllIncompleteTasks().size()>=10){
                    return;
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            newTask.setVisible(false);
            newTask.setManaged(false);

            editNewTask.setVisible(true);
            editNewTask.setManaged(true);

            editNewTask.requestFocus();
        });

        // Press Enter
        editNewTask.setOnAction(event -> {

            String name = editNewTask.getText().trim();

            if (!name.isEmpty()) {
                try {
                    TaskOperations taskOperations = new TaskOperations();

                    taskOperations.addNewTask(name, "");

                    editNewTask.clear();

                    refreshTaskContainer();

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            // Switch back to label
            editNewTask.setVisible(false);
            editNewTask.setManaged(false);

            newTask.setVisible(true);
            newTask.setManaged(true);
        });

        box.getChildren().addAll(
                newTask,
                editNewTask
        );

        return box;
    }

    private String darkenColour(String hex) {

        int r = Integer.parseInt(hex.substring(1, 3), 16);
        int g = Integer.parseInt(hex.substring(3, 5), 16);
        int b = Integer.parseInt(hex.substring(5, 7), 16);

        r = (int) (r * 0.8);
        g = (int) (g * 0.8);
        b = (int) (b * 0.8);

        return String.format("#%02X%02X%02X", r, g, b);
    }

    private void refreshTaskContainer() throws IOException {

        taskContainer.getChildren().clear();

        TaskOperations taskOperations = new TaskOperations();

        for (Task task : taskOperations.getAllIncompleteTasks()) {
            VBox card = createTaskCard(task);

            card.setOnMouseClicked(event -> {
                try {
                    showSubtasks(task, subtaskPanel);

                    event.consume();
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

                    Label name = new Label(colour.getColour());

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

        colourList.setOnMouseClicked(event -> {

            if (event.getClickCount() == 1) {

                Colour selected = colourList.getSelectionModel().getSelectedItem();

                if (selected != null) {
                    try {
                        TaskOperations taskOperations = new TaskOperations();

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

        clearSubtaskPanel();

        HBox mainTask = mainTaskEditingLabel(task);

        HBox newSubtaskField = createNewSubtaskField(task);

        subtaskPanel.getChildren().addAll(
                mainTask,
                newSubtaskField
        );

        SubtaskOperations subtaskOperations = new SubtaskOperations();

        List<Subtask> subtasks = subtaskOperations.getAllSubtasks(task.getTask_id());

        for (Subtask subtask : subtasks) {
            if (subtask.getTask_id() == task.getTask_id() && !subtask.getIsComplete()) {

                HBox subtaskBox = new HBox(10);

                subtaskBox.setAlignment(
                        Pos.CENTER_LEFT
                );

                // Completion circle
                Label complete = new Label(subtask.getIsComplete() ? "\u25cf" : "\u25cb"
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
                complete.setOnMouseClicked(event -> {
                    try {
                        event.consume();
                        subtaskOperations.completeSubtask(subtask.getSubtask_id());
                        showSubtasks(task, subtaskPanel);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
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

                    event.consume();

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
                            subtaskOperations.editSubtaskName(subtask.getSubtask_id(), newName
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

    private HBox mainTaskEditingLabel(Task task){

        HBox box = new HBox();

        // Task name
        Label mainTask = new Label(task.getName());

        mainTask.setStyle(
                "-fx-font-size: 18;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;" +
                        "-fx-text-fill: black;"
        );
        mainTask.setOnMouseEntered(event -> {
            mainTask.setStyle("-fx-font-size: 18;" +
                    "-fx-font-weight: bold;" +
                    "-fx-cursor: hand;" +
                    "-fx-text-fill: gray;"
            );
        });
        mainTask.setOnMouseExited(event -> {
            mainTask.setStyle("-fx-font-size: 18;" +
                    "-fx-font-weight: bold;" +
                    "-fx-cursor: hand;" +
                    "-fx-text-fill: black;"
            );
        });

        TextField editMainTask = new TextField(task.getName());

        //prevents adding more than 45 letters
        editMainTask.setTextFormatter(
                new TextFormatter<String>(change ->
                        change.getControlNewText().length() <= 45
                                ? change
                                : null
                )
        );

        editMainTask.setVisible(false);
        editMainTask.setManaged(false);


        // Click task name
        mainTask.setOnMouseClicked(event -> {

            event.consume();

            mainTask.setVisible(false);
            mainTask.setManaged(false);

            editMainTask.setVisible(true);
            editMainTask.setManaged(true);

            editMainTask.requestFocus();
            editMainTask.selectAll();
        });

        editMainTask.setStyle(
                "-fx-font-size: 18;" +
                        "-fx-font-weight: bold;"
        );

        // Press Enter to save
        editMainTask.setOnAction(event -> {

            String newName = editMainTask.getText().trim();

            if (!newName.isEmpty()) {
                try {
                    TaskOperations taskOperations = new TaskOperations();

                    taskOperations.editTaskName(task.getTask_id(), newName);

                    mainTask.setText(newName);

                    refreshTaskContainer();

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            // Switch back to label
            editMainTask.setVisible(false);
            editMainTask.setManaged(false);

            mainTask.setVisible(true);
            mainTask.setManaged(true);
        });

        box.getChildren().addAll(
                mainTask,
                editMainTask
        );

        return box;
    }

    private void clearSubtaskPanel(){
        subtaskPanel.getChildren().clear();
    }

    private HBox createNewSubtaskField(Task task) {

        HBox box = new HBox();

        Label newTask = new Label("+ New Subtask");

        newTask.setStyle(
                "-fx-font-size: 13;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: black;" +
                        "-fx-cursor: hand;"
        );
        newTask.setOnMouseEntered(event ->{
            newTask.setStyle(
                    "-fx-font-size: 13;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: #228B22;" +
                            "-fx-cursor: hand;"
            );
        });
        newTask.setOnMouseExited(event ->{
            newTask.setStyle(
                    "-fx-font-size: 13;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: black;" +
                            "-fx-cursor: hand;"
            );
        });

        // Text field for editing
        TextField editNewSubtask = new TextField();

        editNewSubtask.setVisible(false);
        editNewSubtask.setManaged(false);

        // Click label
        newTask.setOnMouseClicked(event -> {

            event.consume();

            newTask.setVisible(false);
            newTask.setManaged(false);

            editNewSubtask.setVisible(true);
            editNewSubtask.setManaged(true);

            editNewSubtask.requestFocus();
        });

        // Press Enter
        editNewSubtask.setOnAction(event -> {

            String name = editNewSubtask.getText().trim();

            if (!name.isEmpty()) {
                try {
                    SubtaskOperations subtaskOperations = new SubtaskOperations();

                    subtaskOperations.addNewSubtask(task.getTask_id(), name);

                    editNewSubtask.clear();

                    showSubtasks(task, subtaskPanel);

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            // Switch back to label
            editNewSubtask.setVisible(false);
            editNewSubtask.setManaged(false);

            newTask.setVisible(true);
            newTask.setManaged(true);
        });

        box.getChildren().addAll(
                newTask,
                editNewSubtask
        );

        return box;
    }

    private void showComment(Task task, VBox subtaskPanel){

        clearSubtaskPanel();

        HBox mainTask = mainTaskEditingLabel(task);


        // Comment label
        Label commentLabel = new Label(
                task.getComment().isEmpty()
                        ? "+ Add comment"
                        : task.getComment()
        );

        if(task.getComment().isEmpty()){

            commentLabel.setStyle(
                    "-fx-font-size: 13;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: black;" +
                            "-fx-cursor: hand;"
            );

            commentLabel.setOnMouseEntered(mouseEvent -> {
                commentLabel.setStyle(
                        "-fx-font-size: 13;" +
                                "-fx-font-weight: bold;" +
                                "-fx-cursor: hand;" +
                                "-fx-text-fill: #228B22;"
                );
            });

            commentLabel.setOnMouseExited(mouseEvent -> {
                commentLabel.setStyle(
                        "-fx-font-size: 13;" +
                                "-fx-font-weight: bold;" +
                                "-fx-cursor: hand;" +
                                "-fx-text-fill: black;"
                );
            });
        } else {

            commentLabel.setStyle(
                    "-fx-font-size: 13;" +
                            "-fx-text-fill: black;" +
                            "-fx-cursor: hand;"
            );

            commentLabel.setOnMouseEntered(mouseEvent -> {
                commentLabel.setStyle(
                        "-fx-font-size: 13;" +
                                "-fx-cursor: hand;" +
                                "-fx-text-fill: gray;"
                );
            });

            commentLabel.setOnMouseExited(mouseEvent -> {
                commentLabel.setStyle(
                        "-fx-font-size: 13;" +
                                "-fx-cursor: hand;" +
                                "-fx-text-fill: black;"
                );
            });
        }

        commentLabel.setWrapText(true);
        commentLabel.setMaxWidth(280);


        // TextArea for editing
        TextArea commentTextArea = new TextArea(task.getComment());

        commentTextArea.setPrefWidth(280);
        commentTextArea.setPrefHeight(120);
        commentTextArea.setWrapText(true);

        commentTextArea.setVisible(false);
        commentTextArea.setManaged(false);


        // Buttons
        Button saveButton = new Button("Save");
        Button cancelButton = new Button("Cancel");

        HBox buttons = new HBox(10);
        buttons.getChildren().addAll(
                saveButton,
                cancelButton
        );

        buttons.setVisible(false);
        buttons.setManaged(false);


        // Click comment → editing mode
        commentLabel.setOnMouseClicked(event -> {

            event.consume();

            commentLabel.setVisible(false);
            commentLabel.setManaged(false);

            commentTextArea.setVisible(true);
            commentTextArea.setManaged(true);

            buttons.setVisible(true);
            buttons.setManaged(true);

            commentTextArea.requestFocus();
        });


        // Save
        saveButton.setOnAction(event -> {

            String newComment = commentTextArea.getText().trim();

            try {

                TaskOperations taskOperations = new TaskOperations();

                taskOperations.editTaskComment(task.getTask_id(), newComment);

                // Update the task object
                task.setComment(newComment);

                // Update label
                commentLabel.setText(
                        newComment.isEmpty()
                                ? "+ Add comment"
                                : newComment
                );

                // Switch back to normal mode
                commentTextArea.setVisible(false);
                commentTextArea.setManaged(false);

                buttons.setVisible(false);
                buttons.setManaged(false);

                commentLabel.setVisible(true);
                commentLabel.setManaged(true);

                refreshTaskContainer();
                showComment(task, subtaskPanel);

            } catch (IOException e) {
                e.printStackTrace();
            }
        });


        // Cancel
        cancelButton.setOnAction(event -> {

            // Restore original comment
            commentTextArea.setText(task.getComment());

            commentTextArea.setVisible(false);
            commentTextArea.setManaged(false);

            buttons.setVisible(false);
            buttons.setManaged(false);

            commentLabel.setVisible(true);
            commentLabel.setManaged(true);
        });


        subtaskPanel.getChildren().addAll(
                mainTask,
                commentLabel,
                commentTextArea,
                buttons
        );
    }



    public static void main(String[] args) {
        launch();
    }
}