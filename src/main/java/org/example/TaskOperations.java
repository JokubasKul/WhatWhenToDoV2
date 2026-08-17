package org.example;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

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


}
