package org.application.taskmanager.repository.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.application.taskmanager.repository.entities.tasks.ContentOfTask;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ContentDao {
    private EntityManager entityManager;

    @PersistenceContext
    public void setEntityManager(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional
    public void addContent(ContentOfTask content) {
        entityManager.persist(content);
    }

    @Transactional
    public void dropTable(){
        String sql = "DROP TABLE contents CASCADE";
        Query query = entityManager.createNativeQuery(sql);
        query.executeUpdate();
    }
}
