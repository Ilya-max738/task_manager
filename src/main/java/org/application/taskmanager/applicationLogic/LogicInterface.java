package org.application.taskmanager.applicationLogic;

import org.application.taskmanager.repository.entities.tasks.FragmentedTask;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class LogicInterface {
    public void setIntoAspectMethod(String message) {}

    public void loggerPlanning(ArrayList<FragmentedTask> fragmentedTasks) {}

    public void setAspect(String message) {}
}
