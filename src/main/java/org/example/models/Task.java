package org.example.models;

public class Task {

    private int task_id;
    private int colour_id;
    private String name;
    private String comment;
    private boolean isComplete;

    public Task() {}

    public Task(int task_id, int colour_id, String name, String comment, boolean isComplete){
        this.task_id=task_id;
        this.colour_id=colour_id;
        this.name=name;
        this.comment=comment;
        this.isComplete=isComplete;
    }

    public int getTask_id() {
        return task_id;
    }
    public void setTask_id(int task_id) {
        this.task_id = task_id;
    }

    public int getColour_id() {
        return colour_id;
    }
    public void setColour_id(int colour_id) {
        this.colour_id = colour_id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getComment() {
        return comment;
    }
    public void setComment(String comment) {
        this.comment = comment;
    }

    public boolean getIsComplete() {
        return isComplete;
    }
    public void setIsComplete(boolean complete) {
        isComplete = complete;
    }
}
