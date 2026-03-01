package org.application.taskmanager.repository.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.application.taskmanager.repository.entities.tasks.ContentOfTask;
import org.application.taskmanager.repository.entities.tasks.Task;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


import java.util.Map;
import java.util.Optional;

@Repository
public class TaskDao {
    private EntityManager entityManager;

    @PersistenceContext
    public void setEntityManager(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional
    public void addTaskToTable(Task task) {
        entityManager.persist(task);
    }

    @Transactional
    public void deleteTaskFromTable(Task task) {
        entityManager.remove(task);
    }


    @Transactional()
    public void connectTaskAndContent(Task task, ContentOfTask content) {
        Task task1 = entityManager.find(Task.class, task.getId());
        ContentOfTask content1 = entityManager.find(ContentOfTask.class, content.getId());
        content.setTask(task1);
        entityManager.merge(content1);
    }

    @Transactional(readOnly = true)
    public Optional<Task> findByIdWithContent(Long id) {
        Task task = entityManager.find(Task.class, id,
                Map.of(
                        "jakarta.persistence.fetchgraph",
                        entityManager.getEntityGraph("task.content")
                ));
        return Optional.ofNullable(task);
    }

    @Transactional
    public void dropTable(){
        String sql = "DROP TABLE tasks";
        Query query = entityManager.createNativeQuery(sql);
        query.executeUpdate();
    }
}
