package org.application.taskmanager.repository.entities.tasks;

import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Repository
@Getter
@Setter
public class TaskList {
    private List<Task> taskList;
    private int elements;

    public TaskList() {
        taskList = new ArrayList<>();
        elements = 0;
    }

    public void addTaskToList(Task task){
        taskList.add(task);
        elements++;
    }

    public void removeTaskFromList(Task task){
        taskList.remove(task);
        elements--;
    }

    public void removeAllTasks(){
        taskList.clear();
        elements = 0;
    }

    public List<Task> selectionSort(){
        Task[] tasks = new Task[taskList.size()];
        taskList.toArray(tasks);
        int out, in, min;
        for (out = 0; out < elements - 1 ; out++) {
            min = out;
            for (in = out + 1; in < elements; in++) {
                if (tasks[in].getDeadline().isBefore(tasks[min].getDeadline())) {
                    min = in;
                }
            }
            Task temp = tasks[min];
            tasks[min] = tasks[out];
            tasks[out] = temp;
        }
        return Arrays.stream(tasks).toList();
    }
}
