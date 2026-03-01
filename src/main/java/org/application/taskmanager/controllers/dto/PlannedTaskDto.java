package org.application.taskmanager.controllers.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
@Schema(description = "Список запланированных задач")
@Getter
@Setter
public class PlannedTaskDto {
    @Schema
    private List<PlannedTask>  plannedTasks;

    public PlannedTaskDto(List<PlannedTask> plannedTasks) {
        this.plannedTasks = plannedTasks;
    }
}
