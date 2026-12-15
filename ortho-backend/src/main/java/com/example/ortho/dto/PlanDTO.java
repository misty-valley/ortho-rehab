package com.example.ortho.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PlanDTO {
    @NotNull(message = "患者不能为空")
    private Long patientId;
    @NotBlank(message = "康复阶段不能为空")
    private String stage;
    @NotBlank(message = "训练动作不能为空")
    private String actionName;
    private Integer sets;
    private Integer reps;
    private String frequency;
    private LocalDate startDate;
    private LocalDate endDate;
    /** draft=草稿，published=已发布；患者端仅能看到已发布 */
    private String status;
}
