package org.application.taskmanager.repository.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import org.application.taskmanager.repository.entities.tasks.FragmentedTask;
import org.application.taskmanager.repository.entities.tasks.Task;
import org.application.taskmanager.repository.entities.time.Day;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class FragmentedTaskDao {
    private EntityManager entityManager;

    @PersistenceContext
    public void setEntityManager(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional
    public void addFragmentedTask(FragmentedTask fragmentedTask, Task task) {
        Task task1 = entityManager.find(Task.class, task.getId());
        fragmentedTask.setTask(task1);
        task1.getFragmentedTasks().add(fragmentedTask);
        entityManager.persist(fragmentedTask);
    }

    @Transactional
    public void deleteFragmentedTask(FragmentedTask fragmentedTask) {
        entityManager.remove(fragmentedTask);
    }


    @Transactional(readOnly=true)
    public List<FragmentedTask> findTaskByDay(Day day) {
        String sql = "SELECT ft FROM FragmentedTask ft WHERE ft.day = :day";
        TypedQuery<FragmentedTask> query = entityManager.createQuery(sql, FragmentedTask.class);
        query.setParameter("day", day);
        return query.getResultList();
    }

    @Transactional
    public void updateFragmentedTask(int fragmentedTaskId, int dayId){
        FragmentedTask fragmentedTask = entityManager.find(FragmentedTask.class, fragmentedTaskId);
        Day day = entityManager.find(Day.class, dayId);
        fragmentedTask.setDay(day);
        day.getTasks().add(fragmentedTask);
        entityManager.merge(fragmentedTask);
    }

    @Transactional(readOnly = true)
    public List<FragmentedTask> getFragmentedTaskByDate(LocalDate localDate){
        String sql = "SELECT ft FROM FragmentedTask ft INNER JOIN Day d ON ft.day.id = d.id " +
                "INNER JOIN Task t ON ft.task.id = t.id JOIN ContentOfTask c ON t.contentOfTaskId.id = c.task.id " +
                "WHERE d.day > :localDate ORDER BY d.day";
        TypedQuery<FragmentedTask> query = entityManager.createQuery(sql, FragmentedTask.class);
        query.setParameter("localDate", localDate);
        return query.getResultList();
    }

    @Transactional(readOnly = true)
    public List<FragmentedTask> getFragmentedTaskByTask(Task task){
        String sql = "SELECT ft FROM FragmentedTask ft where ft.task = :task";
        TypedQuery<FragmentedTask> query = entityManager.createQuery(sql, FragmentedTask.class);
        query.setParameter("task", task);
        return query.getResultList();
    }

    @Transactional
    public void removeLinkFragmentAndDay(Day day){
        String sql = "SELECT ft FROM FragmentedTask ft WHERE ft.day = :day";
        TypedQuery<FragmentedTask> fragmentedTaskTypedQuery = entityManager.createQuery(sql, FragmentedTask.class);
        fragmentedTaskTypedQuery.setParameter("day", day);
        List<FragmentedTask> fragmentedTasks = fragmentedTaskTypedQuery.getResultList();
        for(FragmentedTask fragmentedTask : fragmentedTasks){
            fragmentedTask.setDay(null);
        }
    }

    @Transactional(readOnly = true)
    public ArrayList<FragmentedTask> getNullTasks(){
        String sql = "SELECT ft FROM FragmentedTask ft WHERE ft.day = null";
        TypedQuery<FragmentedTask> query = entityManager.createQuery(sql, FragmentedTask.class);
        return new ArrayList<>(query.getResultList());
    }

    @Transactional
    public void dropTableAndSeq(){
        String sql = "DROP TABLE fragmented_tasks CASCADE";
        Query query = entityManager.createNativeQuery(sql);
        query.executeUpdate();
        String sql2 = "DROP SEQUENCE fragmented_tasks_seq";
        Query query2 = entityManager.createNativeQuery(sql2);
        query2.executeUpdate();
    }
}
