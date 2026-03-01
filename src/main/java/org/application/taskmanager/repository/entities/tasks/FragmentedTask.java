package org.application.taskmanager.repository.entities.tasks;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.application.taskmanager.repository.entities.time.Day;

import java.time.LocalDateTime;

@Setter
@Getter
@Entity
@Table(name = "fragmented_tasks")
public class FragmentedTask {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private int id;

    @Column(nullable = false)
    private Double fragmentHoursAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    private Task task;

    @ManyToOne(fetch = FetchType.LAZY)
    private Day day;

    @Transient
    private EisenhowerClassification EisenhowerClassification;

    @Transient
    private boolean urgentInfo;

    @Transient
    private LocalDateTime deadline;

    @Transient
    private boolean addingInfo = false;

    public FragmentedTask() {}

    public FragmentedTask(Double fragmentHoursAmount) {
        this.fragmentHoursAmount = fragmentHoursAmount;
    }

    @Override
    public String toString() {
        return "FragmentedTask{" +
                "id=" + id +
                ", fragmentHoursAmount=" + fragmentHoursAmount +
                '}';
    }
}
