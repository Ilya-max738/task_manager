package org.application.taskmanager.controllers.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Data
@Schema(description = "Данные для дней-исключений")
@Getter
@Setter
public class DayDto {
    @NotBlank
    @Schema(description = "Дата конкретного дня исключения")
    private LocalDate day;
    @NotBlank
    @Schema(description = "Необходимо указать, даже в том случае, если имеется совпадение с общим количеством часов сна")
    private Double sleepHours;
    @NotBlank
    @Schema(description = "Необходимо указать, даже в том случае, если имеется совпадение с общим количеством часов работы")
    private Double busyHours;
    @NotBlank
    @Schema(description = "Необходимо указать, даже в том случае, если имеется совпадение с общим количеством часов приема пищи")
    private Double eatHours;

    public DayDto(LocalDate day, Double sleepHours, Double busyHours,  Double eatHours) {
        this.day = day;
        this.sleepHours = sleepHours;
        this.busyHours = busyHours;
        this.eatHours = eatHours;
    }
}
