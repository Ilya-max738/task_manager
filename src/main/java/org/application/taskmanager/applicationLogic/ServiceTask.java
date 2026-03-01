package org.application.taskmanager.applicationLogic;

import org.application.taskmanager.TaskManagerException;
import org.application.taskmanager.controllers.dto.*;
import org.application.taskmanager.repository.dao.ContentDao;
import org.application.taskmanager.repository.dao.FragmentedTaskDao;
import org.application.taskmanager.repository.dao.TaskDao;
import org.application.taskmanager.repository.entities.tasks.*;
import org.application.taskmanager.repository.entities.time.Day;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.security.auth.login.LoginException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ServiceTask{
    private final TaskDao taskDao;
    private final FragmentedTaskDao fragmentedTaskDao;
    private final ContentDao contentDao;
    private final TaskList  taskList;
    private final ServiceTime serviceTime;
    private final LogicInterface logicInterface;
    public static boolean flag = true;
    public static ArrayList<FragmentedTask> problemTasks;

    @Autowired
    public ServiceTask(TaskDao taskDao, FragmentedTaskDao fragmentedTaskDao,ContentDao contentDao, TaskList  taskList,  ServiceTime serviceTime, LogicInterface logicInterface){
        this.taskDao=taskDao;
        this.fragmentedTaskDao=fragmentedTaskDao;
        this.contentDao=contentDao;
        this.taskList = taskList;
        this.serviceTime = serviceTime;
        this.logicInterface = logicInterface;
    }

    public void addTaskService(AddingTaskDto addingTaskDto){
        String title = addingTaskDto.getTitle();
        LocalDateTime deadline = addingTaskDto.getDeadline();
        Boolean importantInfo =  addingTaskDto.getImportantInfo();
        try {
            ContentOfTask contentOfTask = getContent(addingTaskDto.getStepsAmount(), addingTaskDto.getX(), addingTaskDto.getComplexValue());
            Task task = new Task(title, deadline, contentOfTask, importantInfo);
            addTaskToListService(task, flag);
            taskDao.addTaskToTable(task);
            contentDao.addContent(contentOfTask);
            taskDao.connectTaskAndContent(task,  contentOfTask);
        } catch (Exception e) {
            logicInterface.setIntoAspectMethod(e.getMessage());
        }
    }

    @Transactional
    public void planning(List<Day> days){
        List<Task> sortedTaskList = taskList.selectionSort();
        ArrayList<FragmentedTask> fragmentedTaskList = sortByFragmentInfo(sortedTaskList);
        fragmentPlan(fragmentedTaskList, days);
        taskList.removeAllTasks();
        flag = true;
    }

    public String getResult(LocalDate localDate){
        StringBuilder stringBuilder = new StringBuilder();
        List<FragmentedTask> fragmentedTaskList = fragmentedTaskDao.getFragmentedTaskByDate(localDate);
        while (!fragmentedTaskList.isEmpty()) {
            ArrayList<FragmentedTask> currentTasks = new ArrayList<>();
            LocalDate currentDate = fragmentedTaskList.get(0).getDay().getDay();
            for (int i = 0; i < fragmentedTaskList.size(); i++) {
                if (fragmentedTaskList.get(i).getDay().getDay().isEqual(currentDate)){
                    currentTasks.add(fragmentedTaskList.get(i));
                }
            }
            fragmentedTaskList.removeAll(currentTasks);
            stringBuilder.append("---");
            stringBuilder.append(getDistributedDay(currentTasks));
            stringBuilder.append("---");
            stringBuilder.append("\n");
        }
        return stringBuilder.toString();
    }

    @Transactional
    public void updateAuto(List<Day> days){
        flag = false;
        taskList.selectionSort();
        ArrayList<FragmentedTask> fragmentedTasks = sortByFragmentInfo(taskList.getTaskList());
        fragmentPlan(fragmentedTasks, days);
        taskList.removeAllTasks();
        flag = true;
    }

    public void updateManual(PlannedTaskDto plannedTaskDto){
        for (int i = 0; i < plannedTaskDto.getPlannedTasks().size(); i++) {
            try {
                Day currentDay = serviceTime.getDayByDate(plannedTaskDto.getPlannedTasks().get(i).getDeadline().toLocalDate());
                Double duration = plannedTaskDto.getPlannedTasks().get(i).getDuration();
                if (!(duration <= currentDay.getAvailableHoursAmount())){
                    throw new IllegalArgumentException("Duration out of range");
                }
                Task task = new Task();
                task.setTitle(plannedTaskDto.getPlannedTasks().get(i).getTitle());
                task.setDeadline(plannedTaskDto.getPlannedTasks().get(i).getDeadline());
                task.setImportantInfo(plannedTaskDto.getPlannedTasks().get(i).isImportantInfo());
                ContentOfTask content = new  ContentOfTask();
                content.setTask(task);
                content.setStepsAmount(1);
                content.setBasicDuration(duration);
                task.setContentOfTaskId(content);
                taskDao.addTaskToTable(task);
                contentDao.addContent(content);
                taskDao.connectTaskAndContent(task,  content);
                FragmentedTask fragmentedTask = new FragmentedTask();
                fragmentedTask.setTask(task);
                fragmentedTask.setFragmentHoursAmount(duration);
                fragmentedTask.setEisenhowerClassification(getSingleClassification(plannedTaskDto.getPlannedTasks().get(i)));
                fragmentedTaskDao.addFragmentedTask(fragmentedTask, task);
                if (fragmentedTask.getFragmentHoursAmount() - currentDay.getAvailableHoursAmount() < 10){
                    fragmentedTaskDao.updateFragmentedTask(fragmentedTask.getId(), currentDay.getId());
                    serviceTime.merge(currentDay, currentDay.getAvailableHoursAmount() - fragmentedTask.getFragmentHoursAmount());
                } else throw new TaskManagerException("You cannot add this task to this day");
            } catch (Exception e) {
                logicInterface.setIntoAspectMethod(e.getMessage());
            }
        }
    }

    @Transactional
    public void deleteTask(DeleteTaskDto deleteTaskDto){
        Day day = serviceTime.getDayByDate(deleteTaskDto.getLocalDate());
        List<FragmentedTask> fragmentedTasksForSearch = fragmentedTaskDao.findTaskByDay(day);
        Task taskDelete = null;
        for (int i = 0; i < fragmentedTasksForSearch.size(); i++) {
            if (fragmentedTasksForSearch.get(i).getTask().getTitle().contains(deleteTaskDto.getTitle())){
                taskDelete = fragmentedTasksForSearch.get(i).getTask();
            }
        }
        if (taskDelete != null) {
            List<FragmentedTask> fragmentedTaskListForDelete = fragmentedTaskDao.getFragmentedTaskByTask(taskDelete);
            for (int i = 0; i < fragmentedTaskListForDelete.size(); i++) {
                fragmentedTaskDao.deleteFragmentedTask(fragmentedTaskListForDelete.get(i));
            }
            delete(taskDelete.getId());
            LocalDate replaningDate = getMinimumDateForReplaning(fragmentedTaskListForDelete);
            List<Day> days = serviceTime.getDaysAfterDeleting(replaningDate);
            LocalDate minusOneDay = replaningDate.minusDays(1);
            List<FragmentedTask> fragmentedTasksAfterDeleting = fragmentedTaskDao.getFragmentedTaskByDate(minusOneDay);
            List<Task> tasksBasedByFragmented;
            if (taskList.getTaskList().isEmpty()) {
                tasksBasedByFragmented = getTasksByFragments(fragmentedTasksAfterDeleting);
                taskList.setTaskList(tasksBasedByFragmented);
            } else{
                taskList.removeAllTasks();
                tasksBasedByFragmented = getTasksByFragments(fragmentedTasksAfterDeleting);
                taskList.setTaskList(tasksBasedByFragmented);
            }
            taskList.selectionSort();
            ArrayList<FragmentedTask> fragmentedTasks = sortFragmentsWithDeleteFun(taskList.getTaskList());
            clearOldFragments(days);
            fragmentPlan(fragmentedTasks, days);
            taskList.removeAllTasks();
        } else throw new TaskManagerException("You cannot delete this task");
    }


    public ContentOfTask getContent(Integer stepsAmount, List<Double> x, List<Integer> complexValue) throws LoginException{
        if (stepsAmount == 1){
            Double calculatedMinutes = calculate(x.get(0), complexValue.get(0));
            if (calculatedMinutes != null){
                ContentOfTask contentOfTask = new ContentOfTask();
                contentOfTask.setStepsAmount(stepsAmount);
                contentOfTask.setBasicDuration(calculatedMinutes);
                return contentOfTask;
            } else throw new TaskManagerException("Calculated minutes is null");
        } else if (stepsAmount > 1) {
            if (stepsAmount == x.size()) {
                ContentOfTask contentOfTask = new ContentOfTask();
                contentOfTask.setStepsAmount(stepsAmount);
                ArrayList<Double> basicMinutes = new ArrayList<>();
                for (int i = 0; i < x.size(); i++) {
                    Double calculatedMinutes = calculate(x.get(i), complexValue.get(i));
                    if (calculatedMinutes != null){
                        basicMinutes.add(calculatedMinutes);
                    } else throw new TaskManagerException("Calculated minutes is null");
                }
                contentOfTask.setBasicMinutes(basicMinutes);
                double sum = basicMinutes.stream().mapToDouble(Double::doubleValue).sum();
                contentOfTask.setBasicDuration(sum);
                return  contentOfTask;
            } else throw new LoginException("steps amount don't equal list size");
        } else throw new LoginException("steps amount doesn't meet the requirements");
    }

    public void clearOldFragments(List<Day> days){
        for (int i = 0; i < days.size(); i++) {
            serviceTime.resetAvailableHours(days.get(i));
            fragmentedTaskDao.removeLinkFragmentAndDay(days.get(i));
        }
    }

    public String getProblemsFragment(){
        Task[] tasksProblem = new Task[problemTasks.size()];
        for (int i = 0; i < problemTasks.size(); i++) {
            tasksProblem[i] = problemTasks.get(i).getTask();
        }
        return Arrays.toString(tasksProblem);
    }

    public void clearOfDatabase(){
        try {
            fragmentedTaskDao.dropTableAndSeq();
            serviceTime.dropDays();
            contentDao.dropTable();
            taskDao.dropTable();
        } catch (Exception e) {
            logicInterface.setIntoAspectMethod(e.getMessage());
        }
    }

    private Double calculate(Double x, Integer complexValue) throws TaskManagerException {
        Double result = null;
        if (x > 0 && x <= 100){
            double estimation = 15 / (x/100);
            try {
                if (getDifficultyLevel(complexValue) != null) {
                    switch (getDifficultyLevel(complexValue)) {
                        case VeryEasy -> {
                            estimation = estimation * ConstantClass.VERY_EASY;
                            result = estimation + (estimation * 0.1);
                            return result;
                        }
                        case Easy -> {
                            estimation = estimation * ConstantClass.EASY;
                            result = estimation + (estimation * 0.2);
                            return result;
                        }
                        case Medium -> {
                            estimation = estimation * ConstantClass.MEDIUM;
                            result = estimation + (estimation * 0.25);
                            return result;
                        }
                        case Hard -> {
                            estimation = estimation * ConstantClass.HARD;
                            result = estimation + (estimation * 0.35);
                            return result;
                        }
                        case VeryHard -> {
                            estimation = estimation * ConstantClass.VERY_HARD;
                            result = estimation + (estimation * 0.55);
                            return result;
                        }
                    }
                }
            } catch (Exception e) {
                logicInterface.setIntoAspectMethod(e.getMessage());
            }
        } else throw new TaskManagerException("Incorrect x value");
        return result;
    }

    private DifficultyLevel getDifficultyLevel(Integer complexValue){
        switch (complexValue){
            case 1 -> {
                return DifficultyLevel.VeryEasy;
            }
            case 2 -> {
                return DifficultyLevel.Easy;
            }
            case 3 -> {
                return DifficultyLevel.Medium;
            }
            case 4 -> {
                return DifficultyLevel.Hard;
            }
            case 5 -> {
                return DifficultyLevel.VeryHard;
            }
            default -> throw new TaskManagerException("Invalid Difficulty Level");
        }
    }

    private void addTaskToListService(Task task, boolean flag){
        if (flag){
            taskList.addTaskToList(task);
        } else throw new TaskManagerException("Incorrect flag");
    }

    private ArrayList<FragmentedTask> sortByFragmentInfo(List<Task> sortedTaskList){
        ArrayList<FragmentedTask> fragmentedTaskList = new ArrayList<>();
        for (int i = 0; i < sortedTaskList.size(); i++) {
            try {
                if (sortedTaskList.get(i).getContentOfTaskId().getStepsAmount() == 1) {
                    FragmentedTask fragmentedTask = new FragmentedTask(sortedTaskList.get(i).getContentOfTaskId().getBasicDuration());
                    fragmentedTaskList.add(fragmentedTask);
                    Task task = sortedTaskList.get(i);
                    fragmentedTaskDao.addFragmentedTask(fragmentedTask, task);
                } else if (sortedTaskList.get(i).getContentOfTaskId().getStepsAmount() > 1) {
                    for (int j = 0; j < sortedTaskList.get(i).getContentOfTaskId().getStepsAmount(); j++) {
                        FragmentedTask fragmentedTask = new FragmentedTask(sortedTaskList.get(i).getContentOfTaskId().getBasicMinutes().get(j));
                        fragmentedTaskList.add(fragmentedTask);
                        Task task = sortedTaskList.get(i);
                        fragmentedTaskDao.addFragmentedTask(fragmentedTask, task);
                    }
                } else throw new TaskManagerException("steps amount must be 1 or more than 1");
            } catch (Exception e) {
                logicInterface.setIntoAspectMethod(e.getMessage());
            }
        }
        return fragmentedTaskList;
    }

    private ArrayList<FragmentedTask> sortFragmentsWithDeleteFun(List<Task> sortedTaskList){
        ArrayList<FragmentedTask> fragmentedTaskList = new ArrayList<>();
        for (int i = 0; i < sortedTaskList.size(); i++) {
            fragmentedTaskList.addAll(sortedTaskList.get(i).getFragmentedTasks());
        }
        return fragmentedTaskList;
    }

    private boolean checkTaskScannerByDay(Day day, FragmentedTask task){
        List<FragmentedTask> fragmentedTaskList = fragmentedTaskDao.findTaskByDay(day);
        int count = 0;
        for (FragmentedTask fragmentedTask : fragmentedTaskList){
            if (fragmentedTask.getTask().getId().longValue() == task.getTask().getId().longValue()){
                count++;
            }
        }
        return count == 0;
    }

    private String getDistributedDay(ArrayList<FragmentedTask> currentTasks){
        for (int i = 0; i < currentTasks.size(); i++) {
            currentTasks.get(i).setDeadline(currentTasks.get(i).getTask().getDeadline());
        }
        currentTasks.sort(Comparator.comparing(FragmentedTask::getDeadline));
        int index = getSpecialIndex(currentTasks);
        for (int i = 0; i < currentTasks.size(); i++) {
            currentTasks.get(i).setUrgentInfo(i <= index);
        }
        setClassification(currentTasks);
        ArrayList<FragmentedTask> fragmentedTaskListFinal = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < currentTasks.size(); j++) {
                switch (i){
                    case 0 -> {
                        if (currentTasks.get(j).getEisenhowerClassification() == EisenhowerClassification.IMPORTANT_URGENT){
                            fragmentedTaskListFinal.add(currentTasks.get(j));
                        }
                    }
                    case 1 -> {
                        if (currentTasks.get(j).getEisenhowerClassification() == EisenhowerClassification.IMPORTANT_NOT_URGENT){
                            fragmentedTaskListFinal.add(currentTasks.get(j));
                        }
                    }
                    case 2 -> {
                        if (currentTasks.get(j).getEisenhowerClassification() == EisenhowerClassification.NOT_IMPORTANT_URGENT){
                            fragmentedTaskListFinal.add(currentTasks.get(j));
                        }
                    }
                    case 3 -> {
                        if (currentTasks.get(j).getEisenhowerClassification() == EisenhowerClassification.NOT_IMPORTANT_NO_URGENT){
                            fragmentedTaskListFinal.add(currentTasks.get(j));
                        }
                    }
                }
            }
        }
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("\n");
        stringBuilder.append("День: ").append(fragmentedTaskListFinal.get(0).getDay().getDay());
        stringBuilder.append("\n");
        stringBuilder.append("Оставшееся время: ").append(fragmentedTaskListFinal.get(0).getDay().getAvailableHoursAmount());
        stringBuilder.append("\n");
        for (int i = 0; i < fragmentedTaskListFinal.size(); i++) {
            stringBuilder.append("Название задачи: ").append(fragmentedTaskListFinal.get(i).getTask().getTitle());
            stringBuilder.append("\n");
            stringBuilder.append("Задача займет времени: ").append(fragmentedTaskListFinal.get(i).getFragmentHoursAmount());
            stringBuilder.append("\n");
            stringBuilder.append("Дедлайн: ").append(fragmentedTaskListFinal.get(i).getTask().getDeadline());
            stringBuilder.append("\n");
            stringBuilder.append("Классификация по Эйзенхауэру: ").append(fragmentedTaskListFinal.get(i).getEisenhowerClassification());
            stringBuilder.append("\n");
        }
        return stringBuilder.toString();
    }

    private int getSpecialIndex(ArrayList<FragmentedTask> currentTasks){
        long duration1 = Duration.between(LocalDateTime.now(), currentTasks.get(0).getTask().getDeadline()).toHours();
        long duration2 = Duration.between(LocalDateTime.now(), currentTasks.get(currentTasks.size() - 1).getTask().getDeadline()).toHours();
        long averageDuration = (duration1 + duration2) / 2;
        long deductedDuration = duration2;
        for (FragmentedTask currentTask : currentTasks) {
            long currentBetween = Duration.between(LocalDateTime.now(), currentTask.getTask().getDeadline()).toHours();
            long currentDeduction = Math.abs(averageDuration - currentBetween);
            if (currentDeduction < deductedDuration) {
                deductedDuration = currentDeduction;
            }
        }
        for (int i = 0; i < currentTasks.size(); i++) {
            long currentBetween = Duration.between(LocalDateTime.now(), currentTasks.get(i).getTask().getDeadline()).toHours();
            long currentDeduction = Math.abs(averageDuration - currentBetween);
            if (currentDeduction ==  deductedDuration){
                return i;
            }
        }
        return -1;
    }

    private void setClassification(ArrayList<FragmentedTask> currentTasks){
        for (int i = 0; i < currentTasks.size(); i++) {
            if (!currentTasks.get(i).isAddingInfo()) {
                if (currentTasks.get(i).getTask().getImportantInfo() == true && currentTasks.get(i).isUrgentInfo()) {
                    currentTasks.get(i).setEisenhowerClassification(EisenhowerClassification.IMPORTANT_URGENT);
                } else if (currentTasks.get(i).getTask().getImportantInfo() == true && !currentTasks.get(i).isUrgentInfo()) {
                    currentTasks.get(i).setEisenhowerClassification(EisenhowerClassification.IMPORTANT_NOT_URGENT);
                } else if (currentTasks.get(i).getTask().getImportantInfo() == false && currentTasks.get(i).isUrgentInfo()) {
                    currentTasks.get(i).setEisenhowerClassification(EisenhowerClassification.NOT_IMPORTANT_URGENT);
                } else if (currentTasks.get(i).getTask().getImportantInfo() == false && !currentTasks.get(i).isUrgentInfo()) {
                    currentTasks.get(i).setEisenhowerClassification(EisenhowerClassification.NOT_IMPORTANT_NO_URGENT);
                }
            }
        }
    }

    private EisenhowerClassification getSingleClassification(PlannedTask plannedTask){
        if (plannedTask.isImportantInfo() && plannedTask.isUrgentInfo()){
            return EisenhowerClassification.IMPORTANT_URGENT;
        } else if (plannedTask.isImportantInfo()) {
            return EisenhowerClassification.IMPORTANT_NOT_URGENT;
        } else if (plannedTask.isUrgentInfo()) {
            return EisenhowerClassification.NOT_IMPORTANT_URGENT;
        } else{
            return EisenhowerClassification.NOT_IMPORTANT_NO_URGENT;
        }
    }

    @Transactional
    protected void fragmentPlan(ArrayList<FragmentedTask> fragmentedTaskList, List<Day> days) {
        problemTasks = new ArrayList<>();
        for (int i = 0; i < days.size(); i++) {
            boolean isFull = false;
            int index = 0;
            while (!isFull && !fragmentedTaskList.isEmpty()) {
                if (fragmentedTaskList.get(index).getTask().getDeadline().toLocalDate().isAfter(days.get(i).getDay())) {
                    if (fragmentedTaskList.get(index).getFragmentHoursAmount() - days.get(i).getAvailableHoursAmount() < 10) {
                        if (checkTaskScannerByDay(days.get(i), fragmentedTaskList.get(index))) {
                            try {
                                fragmentedTaskDao.updateFragmentedTask(fragmentedTaskList.get(index).getId(), days.get(i).getId());
                                serviceTime.merge(days.get(i), days.get(i).getAvailableHoursAmount() - fragmentedTaskList.get(index).getFragmentHoursAmount() );
                                fragmentedTaskList.remove(index);
                                index = 0;
                            } catch (Exception e) {
                                logicInterface.setIntoAspectMethod(e.getMessage());
                            }
                        } else {
                            if (index == fragmentedTaskList.size() - 1) {
                                isFull = true;
                            } else {
                                index++;
                            }
                        }
                    } else {
                        if (i < days.size() - 1) {
                            if (fragmentedTaskList.get(index).getFragmentHoursAmount() > days.get(i + 1).getAvailableHoursAmount()) {
                                FragmentedTask fragmentedTask = fragmentedTaskList.get(index);
                                fragmentedTaskList.remove(index);
                                problemTasks.add(fragmentedTask);
                            }
                        } else if (i == days.size() - 1) {
                            if (fragmentedTaskList.get(index).getFragmentHoursAmount() > days.get(i).getAvailableHoursAmount()) {
                                FragmentedTask fragmentedTask = fragmentedTaskList.get(index);
                                fragmentedTaskList.remove(index);
                                problemTasks.add(fragmentedTask);
                            }
                        }
                        isFull = true;
                    }
                } else {
                    problemTasks.add(fragmentedTaskList.get(index));
                    fragmentedTaskDao.deleteFragmentedTask(fragmentedTaskList.get(index));
                    fragmentedTaskList.remove(index);
                    index = 0;
                }
            }
        }
        autoflushNullFragments();
    }

    @Transactional
    protected void autoflushNullFragments(){
        ArrayList<FragmentedTask> nullFragmentedTasks = fragmentedTaskDao.getNullTasks();
       logicInterface.loggerPlanning(nullFragmentedTasks);
        for (int i = 0; i < nullFragmentedTasks.size(); i++) {
            FragmentedTask current = nullFragmentedTasks.get(0);
            nullFragmentedTasks.remove(current);
            fragmentedTaskDao.deleteFragmentedTask(current);
            if (checkAmountSteps(nullFragmentedTasks, current.getTask())){
                delete(current.getTask().getId());
            }
        }
    }

    private boolean checkAmountSteps(ArrayList<FragmentedTask> restNullTasks, Task taskCurrent) {
        int count = 1;
        for (int i = 0; i < restNullTasks.size(); i++) {
            if (taskCurrent.getId().longValue() == restNullTasks.get(i).getTask().getId().longValue()) {
                count++;
            }
        }
        return count == taskCurrent.getContentOfTaskId().getStepsAmount();
    }


    @Transactional
    protected void delete(Long id){
        Optional<Task> optionalTask = taskDao.findByIdWithContent(id);
        optionalTask.ifPresent(taskDao::deleteTaskFromTable);
    }

    private LocalDate getMinimumDateForReplaning(List<FragmentedTask> fragmentedTasksForDelete){
        LocalDate localDate = fragmentedTasksForDelete.get(fragmentedTasksForDelete.size() -1).getDay().getDay();
        for (int i = 0; i < fragmentedTasksForDelete.size(); i++) {
            if (fragmentedTasksForDelete.get(i).getDay().getDay().isBefore(localDate)) {
                localDate = fragmentedTasksForDelete.get(i).getDay().getDay();
            }
        }
        return localDate;
    }



    private List<Task> getTasksByFragments(List<FragmentedTask> fragmentedTaskList){
        List<Task> tasks = new ArrayList<>();
        for (int i = 0; i < fragmentedTaskList.size(); i++) {
            if (check(tasks, fragmentedTaskList.get(i))){
                tasks.add(fragmentedTaskList.get(i).getTask());
            }
        }
        return tasks;
    }

    private boolean check(List<Task> tasks, FragmentedTask fragmentedTask){
        int count = 0;
        for (int i = 0; i < tasks.size(); i++) {
            if (fragmentedTask.getTask().getId().longValue() == tasks.get(i).getId().longValue()) {
                count++;
            }
        }
        return count == 0;
    }
}
