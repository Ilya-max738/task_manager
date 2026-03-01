package org.application.taskmanager.controllers.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "Данные для резервирования дней")
@Getter
@Setter
public class AddingTimeDto {
    @NotBlank
    @Schema(description = "С какого дня начать заполнять задачи")
    private LocalDate startDate;
    @Positive
    @NotNull
    @Schema(description = "Общее планируемое количество часов сна", example = "8.0 hours")
    private Double sleepMinutes;
    @NotBlank
    @Positive
    @Min(1)
    @Schema(description = "Общее примерное количество часов приема пищи в день", example = "3.0 hours")
    private Double eatMinutes;
    @Positive
    @NotNull
    @Schema(description = "Общее примерное количество рабочих часов в день", example = "5.0 hours")
    private Double busyHoursGeneral;
    @Schema
    private List<DayDto> excludedDays;

    public AddingTimeDto(Double sleepMinutes,  Double eatMinutes, Double busyHoursGeneral, List<DayDto> excludedDays) {
        this.sleepMinutes = sleepMinutes;
        this.eatMinutes = eatMinutes;
        this.busyHoursGeneral = busyHoursGeneral;
        this.excludedDays = excludedDays;
    }

}
