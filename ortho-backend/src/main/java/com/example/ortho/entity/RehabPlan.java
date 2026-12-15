package com.example.ortho.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("rehab_plan")
public class RehabPlan {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long patientId;
    private String stage;
    private String actionName;
    private Integer sets;
    private Integer reps;
    private String frequency;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private LocalDateTime createTime;
}
