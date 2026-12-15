package com.example.ortho.util;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** 康复阶段自动计算：按手术日期与当前日期差值映射阶段 */
public final class StageUtil {

    private StageUtil() {
    }

    /** 返回 "0-2周" / "2-6周" / "6-12周" / "3-6月" / "6月以上" */
    public static String compute(LocalDate surgeryDate) {
        if (surgeryDate == null) {
            return "未知";
        }
        long days = ChronoUnit.DAYS.between(surgeryDate, LocalDate.now());
        if (days < 14) return "0-2周";
        if (days < 42) return "2-6周";
        if (days < 84) return "6-12周";
        if (days < 180) return "3-6月";
        return "6月以上";
    }
}
