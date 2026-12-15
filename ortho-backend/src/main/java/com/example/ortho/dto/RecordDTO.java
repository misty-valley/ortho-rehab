package com.example.ortho.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RecordDTO {
    private Long planId;
    private Integer repsDone;
    @DecimalMin(value = "0", message = "关节活动角度不能为负")
    @DecimalMax(value = "360", message = "关节活动角度不能超过 360")
    private BigDecimal angle;
    @NotNull(message = "VAS 疼痛评分不能为空")
    @DecimalMin(value = "0", message = "VAS 评分范围 0-10")
    @DecimalMax(value = "10", message = "VAS 评分范围 0-10")
    private BigDecimal vasScore;
    @Size(max = 200, message = "备注最长 200 字")
    private String remark;
}
