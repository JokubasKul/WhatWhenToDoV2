package org.example.json_operations;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.models.Subtask;
import org.example.models.Task;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class SubtaskOperations {

    ObjectMapper mapper = new ObjectMapper();
    Scanner scanner = new Scanner(System.in);

    File file = new File("data/subtasks.json");

    List<Subtask> subtasks = mapper.readValue(
            file, new TypeReference<List<Subtask>>() {}
    );


    public SubtaskOperations() throws IOException {
    }


    public List<Subtask> getAllSubtasks(int task_id) {
        List<Subtask> allSubtasks = new ArrayList<>();

        for (Subtask subtask : subtasks) {
            if (subtask.getTask_id()==task_id) {
                allSubtasks.add(subtask);
            }
        }
        return allSubtasks;
    }

    public void addNewSubtask(int task_id, String name) throws IOException {
        Subtask newSubtask = new Subtask(
                subtasks.size()+1,
                task_id,
                name,
                false
        );
        subtasks.add(newSubtask);

        //System.out.println("Subtask added..");
        saveChangesToJson();
    }

    public void editSubtaskName(int subtask_id, String name) throws IOException {
        for(Subtask subtask : subtasks){
            if(subtask.getSubtask_id()==subtask_id){
                subtask.setName(name);
                break;
            }
        }

        //System.out.println("Subtask name edited..");
        saveChangesToJson();
    }

    public void removeSubtask(int subtask_id) throws IOException {
        subtasks.removeIf(subtask -> subtask.getSubtask_id()==subtask_id);

        //System.out.println("Subtask removed..");
        saveChangesToJson();
    }

    public void completeSubtask(int subtask_id) throws IOException {
        for(Subtask subtask : subtasks){
            if(subtask.getSubtask_id()==subtask_id){
                subtask.setIsComplete(true);
            }
        }

        //System.out.println("Subtask complete..");
        saveChangesToJson();
    }

    public void saveChangesToJson() throws IOException {
        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(file, subtasks);
    }
}
