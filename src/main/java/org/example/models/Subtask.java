package org.example.models;

public class Subtask {

    private int subtask_id;
    private int task_id;
    private String name;
    private boolean isComplete;

    public Subtask(){}

    public Subtask(int subtask_id, int task_id, String name, boolean isComplete){
        this.subtask_id=subtask_id;
        this.task_id=task_id;
        this.name=name;
        this.isComplete=isComplete;
    }

    public int getSubtask_id() {
        return subtask_id;
    }
    public void setSubtask_id(int subtask_id) {
        this.subtask_id = subtask_id;
    }

    public int getTask_id() {
        return task_id;
    }
    public void setTask_id(int task_id) {
        this.task_id = task_id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public boolean getIsComplete() {
        return isComplete;
    }
    public void setIsComplete(boolean complete) {
        isComplete = complete;
    }
}
