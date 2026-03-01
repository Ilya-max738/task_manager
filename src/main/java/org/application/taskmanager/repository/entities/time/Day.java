package org.application.taskmanager.repository.entities.time;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.application.taskmanager.repository.entities.tasks.FragmentedTask;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@Entity
@Table(name = "days")
public class Day {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "day_seq")
    @SequenceGenerator(name = "day_seq", sequenceName = "day_sequence", allocationSize = 1)
    private int id;
    @Column(name = "day_date", nullable = false)
    private LocalDate day;
    @Column
    private Double availableHoursAmount;
    @Column
    private Double busyHoursAmount;
    @Column
    private Double sleep;
    @Column
    private Double eat;
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "day", cascade = CascadeType.ALL)
    private List<FragmentedTask> tasks = new ArrayList<>();
    @Column
    private Double availableMinutesFirst;

    public Day() {}

    public Day(LocalDate localDate) {
        this.day = localDate;
    }

    public void setBusyHoursAmount(Double busyHoursAmount) {
        if (busyHoursAmount >= 0 && busyHoursAmount <= 24) {
            this.busyHoursAmount = busyHoursAmount;
        } else throw new  IllegalArgumentException("BusyHoursAmount must be between 0 and 24");
    }

    public void setSleep(Double sleep) {
        if (sleep > 0 && sleep <= 24) {
            this.sleep = sleep;
        } else throw new  IllegalArgumentException("Sleep must be between 0 and 24");
    }

    public void setEat(Double eat) {
        if (eat > 0 && eat <= 24) {
            this.eat = eat;
        }  else throw new  IllegalArgumentException("Eat must be between 0 and 24");
    }

    @Override
    public String toString() {
        return "Day{" +
                "id=" + id +
                ", day=" + day +
                ", availableHoursAmount=" + availableHoursAmount;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Day day1)) return false;
        return Objects.equals(id, day1.id) && Objects.equals(day, day1.day) && Objects.equals(availableHoursAmount, day1.availableHoursAmount) && Objects.equals(tasks, day1.tasks);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, day, availableHoursAmount, tasks);
    }
}
