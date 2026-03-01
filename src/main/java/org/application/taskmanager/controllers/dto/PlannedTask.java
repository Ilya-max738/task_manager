package org.application.taskmanager.controllers.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Data
@Schema(description = "Данные, необходимые для ручного добавления задачи")
@Getter
@Setter
public class PlannedTask {
    @NotBlank
    @Schema(description = "Название фрагмента")
    private String title;
    @NotBlank
    @Schema(description = "Конкретное время и дата выполнения задачи")
    private LocalDateTime deadline;
    @NotBlank
    @Schema(description = "Примерное время необходимое для выполнения задачи")
    private Double duration;
    @NotBlank
    @Schema(description = "Срочно или нет")
    private boolean urgentInfo;
    @NotBlank
    @Schema(description = "Важно или нет")
    private boolean importantInfo;

    public  PlannedTask(String title, LocalDateTime executeTime, Double duration, boolean urgentInfo, boolean importantInfo) {
        this.title = title;
        this.deadline = executeTime;
        this.duration = duration;
        this.urgentInfo = urgentInfo;
        this.importantInfo = importantInfo;
    }
}
