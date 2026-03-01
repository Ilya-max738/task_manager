package org.application.taskmanager.controllers.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "Данные для создания задачи и содержания")
@Setter
@Getter
public class AddingTaskDto {
    @Schema(description = "Название задачи", example = "Сделать отчет или сходить а магазин")
    @NotBlank
    private String title;
    @Schema(description = "Срок завершения выполнения задачи")
    private LocalDateTime deadline;
    @Schema(description = "Степень важности задачи (либо да, либо нет)")
    private Boolean importantInfo;
    @NotBlank
    @Schema(description = "Количество шагов, необходимых для выполнения задачи", example = "Допускаются любые целые положительные числа в разумных пределах")
    private Integer stepsAmount;
    @NotBlank
    @Schema(description = "Сколько процентов от фрагмента задачи будет сделано через 15 минут? Указывается для каждого фрагмента отдельно", example = "3, 10, 15, 25, 50 или любое другое положительное число, максимум 100")
    private List<Double> x;
    @NotBlank
    @Schema(description = "Степень сложности фрагмента задачи. Где 1 - очень легкая, 2 - легкая, 3 - средняя, 4 - сложная, 5 - очень сложная. Указывается для каждого фрагмента отдельно", example = "1, 2, 3, 4, 5")
    private List<Integer> complexValue;

    public AddingTaskDto(String title, LocalDateTime deadline, Boolean importantInfo, Integer stepsAmount, List<Double> x, List<Integer> complexValue) {
        this.title = title;
        this.deadline = deadline;
        this.importantInfo = importantInfo;
        this.stepsAmount = stepsAmount;
        this.x = x;
        this.complexValue = complexValue;
    }
}
