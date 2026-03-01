package org.application.taskmanager.applicationLogic;

import org.application.taskmanager.TaskManagerException;
import org.application.taskmanager.controllers.dto.AddingTimeDto;
import org.application.taskmanager.controllers.dto.DayDto;
import org.application.taskmanager.repository.dao.DayDao;
import org.application.taskmanager.repository.entities.tasks.Task;
import org.application.taskmanager.repository.entities.tasks.TaskList;
import org.application.taskmanager.repository.entities.time.Day;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@org.springframework.stereotype.Service
public class ServiceTime {
    private final DayDao dayDao;
    private final TaskList taskList;
    private final LogicInterface logicInterface;

    @Autowired
    public ServiceTime(DayDao dayDao,  TaskList taskList, LogicInterface logicInterface) {
        this.dayDao=dayDao;
        this.taskList=taskList;
        this.logicInterface=logicInterface;
    }

    public void merge(Day day, Double newMinutes){
        dayDao.mergeDay(day, newMinutes);
    }


    public void reserve(List<Day> days){
        try {
            LocalDate lastDay = dayDao.getLastDay();
            if (lastDay != null) {
                for (int i = 0; i < days.size(); i++) {
                    if (days.get(i).getDay().isAfter(lastDay)) {
                        try {
                            dayDao.addDayToTable(days.get(i));
                        } catch (Exception e) {
                            logicInterface.setAspect(e.getMessage());
                        }
                    } else throw new TaskManagerException("Date isn't correct");
                }
            } else {
                for (int i = 0; i < days.size(); i++) {
                    try {
                        dayDao.addDayToTable(days.get(i));
                    } catch (Exception e) {
                      logicInterface.setAspect(e.getMessage());
                    }
                }
            }
        } catch (TaskManagerException e) {
            logicInterface.setAspect(e.getMessage());
        }
    }


    public List<Day> getReserveDays(AddingTimeDto   addingTimeDto){
        ServiceTask.flag = false;
        List<Task> tasks = taskList.getTaskList();
        LocalDate endDate = getEndDate(tasks).toLocalDate();
        long numOfDays = ChronoUnit.DAYS.between(addingTimeDto.getStartDate(), endDate) + 1;
        List<LocalDate> dateList = Stream.iterate(addingTimeDto.getStartDate(), localDate ->  localDate.plusDays(1)).limit(numOfDays).toList();
        List<Day> days = getDays(dateList, addingTimeDto);
        if (addingTimeDto.getExcludedDays() != null) {
            for (int i = 0; i < addingTimeDto.getExcludedDays().size(); i++) {
                DayDto currentDate = addingTimeDto.getExcludedDays().get(i);
                for (int j = 0; j < days.size(); j++) {
                    if (currentDate.getDay().equals(days.get(j).getDay())) {
                        days.get(j).setSleep(currentDate.getSleepHours());
                        days.get(j).setEat(currentDate.getEatHours());
                        days.get(j).setBusyHoursAmount(currentDate.getBusyHours());
                        Double availableMin = getAvailableMinutes(days.get(j).getSleep(), days.get(j).getEat(), days.get(j).getBusyHoursAmount());
                        days.get(j).setAvailableHoursAmount(availableMin);
                        days.get(j).setAvailableMinutesFirst(availableMin);
                    }
                }
            }
        }
        return days;
    }


    public List<Day> getUpdatedDays(AddingTimeDto addingTimeDto){
        List<Day> existedDays = dayDao.getDaysByDate(addingTimeDto.getStartDate());
        if (existedDays.isEmpty()) {
            List<Day> days = getReserveDays(addingTimeDto);
            reserve(days);
            return days;
        } else {
            if (taskList.getTaskList().get(taskList.getTaskList().size() - 1).getDeadline().toLocalDate().isAfter(existedDays.get(existedDays.size() - 1).getDay())) {
                List<Day> days = new ArrayList<>(existedDays);
                addingTimeDto.setStartDate(days.get(days.size() - 1).getDay().plusDays(1));
                List<Day> addingDays = getReserveDays(addingTimeDto);
                reserve(addingDays);
                days.addAll(addingDays);
                return days;
            } else {
                return existedDays;
            }
        }
    }


    public Day getDayByDate(LocalDate date){
        if (dayDao.findDayByDate(date).isPresent()) {
            return dayDao.findDayByDate(date).get();
        } else throw new TaskManagerException("Day is not found");
    }


    public List<Day> getDaysAfterDeleting(LocalDate date){
        return dayDao.getDaysByDate(date);
    }

    public void resetAvailableHours(Day day){
        dayDao.reset(day);
    }

    private LocalDateTime getEndDate(List<Task> taskList){
        LocalDateTime temporary = taskList.get(0).getDeadline();
        for (int i = 1; i < taskList.size();) {
            if (taskList.get(i).getDeadline().isAfter(temporary)) {
                temporary = taskList.get(i).getDeadline();
            }
            i++;
        }
        return temporary;
    }

    private List<Day> getDays(List<LocalDate> dateList, AddingTimeDto addingTimeDto){
        List<Day> days = new ArrayList<>();
        for (int i = 0; i < dateList.size(); i++) {
            Day day = new Day(dateList.get(i));
            day.setSleep(addingTimeDto.getSleepMinutes());
            day.setEat(addingTimeDto.getEatMinutes());
            day.setBusyHoursAmount(addingTimeDto.getBusyHoursGeneral());
            Double availableMinutes = getAvailableMinutes(day.getSleep(), day.getEat(),  day.getBusyHoursAmount());
            day.setAvailableHoursAmount(availableMinutes);
            day.setAvailableMinutesFirst(availableMinutes);
            day.setCreatedAt(LocalDateTime.now());
            days.add(day);
        }
        return days;
    }

    private Double getAvailableMinutes(Double sleep, Double eat, Double busy){
        return 1440 - (sleep * 60) - (eat * 60) - (busy * 60);
    }

    public void dropDays(){
        dayDao.dropTableAndSeq();
    }
}
