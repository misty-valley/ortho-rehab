package com.example.ortho.controller;

import com.example.ortho.common.R;
import com.example.ortho.dto.TrendPoint;
import com.example.ortho.service.RecordService;
import com.example.ortho.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** 医生统计看板（SecurityConfig 限制仅医生可访问） */
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;
    private final RecordService recordService;

    @GetMapping("/overview")
    public R<Map<String, Object>> overview() {
        return R.ok(statsService.overview());
    }

    /** 近 N 天趋势：记录数、平均疼痛评分、平均活动角度 */
    @GetMapping("/trend")
    public R<List<TrendPoint>> trend(@RequestParam(defaultValue = "14") int days) {
        return R.ok(recordService.trend(Math.min(Math.max(days, 1), 30)));
    }
}
