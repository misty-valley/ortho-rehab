package com.example.ortho.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("training_record")
public class TrainingRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long patientId;
    private Long planId;
    private Integer repsDone;
    private BigDecimal angle;
    private BigDecimal vasScore;
    private String remark;
    private LocalDate recordDate;
    private LocalDateTime createTime;
}
