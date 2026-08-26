package org.example.json_operations;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.models.Task;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TaskOperations {

    ObjectMapper mapper = new ObjectMapper();
    Scanner scanner = new Scanner(System.in);

    File file = new File("data/tasks.json");

    List<Task> tasks = mapper.readValue(
            file, new TypeReference<List<Task>>() {}
    );


    public TaskOperations() throws IOException {}


    public List<Task> getAllIncompleteTasks() {
        List<Task> incompleteTasks = new ArrayList<>();

        for (Task task : tasks) {
            if (!task.getIsComplete()) {
                incompleteTasks.add(task);
            }
        }
        return incompleteTasks;
    }

    public Task getTask(int task_id) {

        for (Task task : tasks) {
            if (task.getTask_id() == task_id) {
                return task;
            }
        }
        return null;
    }

    public void addNewTask(String name, String comment) throws IOException {
        Task newTask = new Task(
                tasks.size()+1,
                27,
                name,
                "",
                false
        );
        tasks.add(newTask);

        //System.out.println("Task added..");
        saveChangesToJson();
    }

    public void editTaskName(int task_id, String name) throws IOException {
        for(Task task : tasks){
            if(task.getTask_id()==task_id){
                task.setName(name);
            }
        }

        //System.out.println("Task name edited..");
        saveChangesToJson();
    }

    public void editTaskComment(int task_id, String comment) throws IOException{
        for(Task task : tasks){
            if(task.getTask_id()==task_id){
                task.setComment(comment);
            }
        }
        //System.out.println("Task comment edited..")
        saveChangesToJson();
    }

    public void removeTask(int task_id) throws IOException {

        tasks.removeIf(task -> task.getTask_id()==task_id);

        //System.out.println("Task removed..");
        saveChangesToJson();
    }

    public void completeTask(int id) throws IOException {

        for(Task task : tasks){
            if(task.getTask_id()==id){
                task.setIsComplete(true);
            }
        }

        //System.out.println("Task complete..");
        saveChangesToJson();
    }

    public void editTaskColour(int task_id, int colour_id) throws IOException {

        for (Task task : tasks) {
            if (task.getTask_id() == task_id) {
                task.setColour_id(colour_id);
                break;
            }
        }

        saveChangesToJson();
    }

    public void saveChangesToJson() throws IOException {
        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(file, tasks);
    }


}
