package org.application.taskmanager.repository.entities.tasks;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Entity
@Table(name = "contents")
public class ContentOfTask {
    @Setter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Setter
    @OneToOne(cascade = CascadeType.ALL)
    private Task task;
    @Column
    private Integer stepsAmount;
    @Setter
    @Column
    private Double basicDuration;
    @Setter
    @Transient
    private ArrayList<Double> basicMinutes;

    @Setter
    @Transient
    private List<FragmentedTask> fragmentedTasks;

    public ContentOfTask() {}

    public void setStepsAmount(Integer stepsAmount) {
        if (stepsAmount > 0 && stepsAmount <= 100) {
            this.stepsAmount = stepsAmount;
        }  else {
            throw new  IllegalArgumentException("Steps amount must be between 1 and 100");
        }
    }
}
