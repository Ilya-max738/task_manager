package org.application.taskmanager.controllers.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Data
@Schema(description = "Данные, необходимые для удаления задачи")
@Getter
@Setter
public class DeleteTaskDto {
    @NotBlank
    @Schema(description = "День, в котором находится фрагмент удаляемой задачи")
    private LocalDate localDate;
    @NotBlank
    @Schema(description = "Название удаляемой задачи")
    private String title;

    public DeleteTaskDto(LocalDate localDate, String title) {
        this.localDate = localDate;
        this.title = title;
    }
}
