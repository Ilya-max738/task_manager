package org.application.taskmanager.repository.dao;

import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import org.application.taskmanager.repository.entities.time.Day;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class DayDao {

    private EntityManager entityManager;

    @PersistenceContext
    public void setEntityManager(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional
    public void addDayToTable(Day day) {
        entityManager.persist(day);
    }

    @Transactional
    public void mergeDay(Day day, Double newMinutes) {
        Day oldDay = entityManager.find(Day.class, day.getId());
        oldDay.setAvailableHoursAmount(newMinutes);
        entityManager.merge(oldDay);
    }

    @Transactional
    public LocalDate getLastDay(){
        try {
            String jpql = "SELECT d.day FROM Day d ORDER BY d.createdAt DESC";
            return entityManager.createQuery(jpql, LocalDate.class).setMaxResults(1).getSingleResult();
        } catch(NoResultException e){
            return null;
        }
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<Day> getDaysByDate(LocalDate date){
        String sql = "SELECT d FROM Day d WHERE d.day >= :day ORDER BY d.day";
        TypedQuery<Day> query = entityManager.createQuery(sql, Day.class);
        query.setParameter("day", date);
        return query.getResultList();
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public Optional<Day> findDayByDate(LocalDate date){
        String sql = "SELECT d FROM Day d WHERE d.day = :day";
        TypedQuery<Day> query = entityManager.createQuery(sql, Day.class);
        query.setParameter("day", date);
        return Optional.ofNullable(query.getSingleResult());
    }

    @Transactional
    public void reset(Day day){
        Day day1 = entityManager.find(Day.class, day.getId());
        day1.setAvailableHoursAmount(day.getAvailableMinutesFirst());
        entityManager.merge(day1);
    }

    @Transactional
    public void dropTableAndSeq(){
        String sql = "DROP TABLE days CASCADE";
        Query query = entityManager.createNativeQuery(sql);
        query.executeUpdate();
        String sql2 = "DROP SEQUENCE days_seq";
        Query query2 = entityManager.createNativeQuery(sql2);
        query2.executeUpdate();
    }
}
