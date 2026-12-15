package com.example.ortho.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 看板趋势：单日统计（记录数、平均疼痛评分、平均活动角度） */
@Data
@AllArgsConstructor
public class TrendPoint {
    private LocalDate date;
    private Long cnt;
    private BigDecimal avgVas;
    private BigDecimal avgAngle;
}
