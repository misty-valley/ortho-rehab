package com.example.ortho.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.ortho.entity.Message;
import com.example.ortho.entity.TrainingRecord;
import com.example.ortho.entity.Warning;
import com.example.ortho.mapper.MessageMapper;
import com.example.ortho.mapper.PatientMapper;
import com.example.ortho.mapper.RehabPlanMapper;
import com.example.ortho.mapper.TrainingRecordMapper;
import com.example.ortho.mapper.WarningMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** 医生统计看板：完成率、疼痛评分趋势、活动度变化、预警汇总 */
@Service
@RequiredArgsConstructor
public class StatsService {

    private final PatientMapper patientMapper;
    private final RehabPlanMapper planMapper;
    private final TrainingRecordMapper recordMapper;
    private final WarningMapper warningMapper;
    private final MessageMapper messageMapper;

    public Map<String, Object> overview() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("patientCount", patientMapper.selectCount(null));
        m.put("planCount", planMapper.selectCount(null));
        m.put("todayRecordCount", recordMapper.selectCount(new LambdaQueryWrapper<TrainingRecord>()
                .eq(TrainingRecord::getRecordDate, LocalDate.now())));
        m.put("totalRecordCount", recordMapper.selectCount(null));
        m.put("unhandledWarningCount", warningMapper.selectCount(new LambdaQueryWrapper<Warning>()
                .eq(Warning::getHandled, 0)));
        m.put("pendingMessageCount", messageMapper.selectCount(new LambdaQueryWrapper<Message>()
                .isNull(Message::getReply)));
        return m;
    }
}
