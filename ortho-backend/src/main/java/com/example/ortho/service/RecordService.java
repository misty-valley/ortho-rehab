package com.example.ortho.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.ortho.dto.RecordDTO;
import com.example.ortho.dto.TrendPoint;
import com.example.ortho.entity.RehabPlan;
import com.example.ortho.entity.TrainingRecord;
import com.example.ortho.mapper.RehabPlanMapper;
import com.example.ortho.mapper.TrainingRecordMapper;
import com.example.ortho.util.AuthUser;
import com.example.ortho.util.SecurityUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecordService {

    private final TrainingRecordMapper recordMapper;
    private final RehabPlanMapper planMapper;
    private final PatientService patientService;
    private final WarningService warningService;
    private final OperateLogService logService;

    @Data
    @AllArgsConstructor
    public static class RecordVO {
        private Long id;
        private Long patientId;
        private String patientName;
        private Long planId;
        private String actionName;
        private Integer repsDone;
        private BigDecimal angle;
        private BigDecimal vasScore;
        private String remark;
        private LocalDate recordDate;
        private LocalDateTime createTime;
    }

    /** 患者打卡：patientId 从 JWT 解析，不接受前端传入，防止越权 */
    @Transactional
    public void addRecord(RecordDTO dto) {
        AuthUser u = SecurityUtil.currentUser();
        Long patientId = patientService.currentPatientId();

        TrainingRecord r = new TrainingRecord();
        r.setPatientId(patientId);
        r.setPlanId(dto.getPlanId());
        r.setRepsDone(dto.getRepsDone());
        r.setAngle(dto.getAngle());
        r.setVasScore(dto.getVasScore());
        r.setRemark(dto.getRemark());
        r.setRecordDate(LocalDate.now());
        recordMapper.insert(r);   // MyBatis-Plus 参数化写入，防注入

        // 业务规则：同一患者连续 3 次 VAS >= 6 → 写入预警
        List<BigDecimal> last3 = recordMapper.selectLastVasScores(patientId, 3);
        if (last3.size() == 3 && last3.stream()
                .allMatch(s -> s.compareTo(BigDecimal.valueOf(6)) >= 0)) {
            warningService.create(patientId, "pain", "连续三次疼痛评分≥6，请及时关注", "danger");
        }
        logService.log(u.username(), "提交训练打卡，VAS=" + dto.getVasScore());
    }

    public Page<RecordVO> page(long page, long size, Long patientId) {
        AuthUser u = SecurityUtil.currentUser();
        LambdaQueryWrapper<TrainingRecord> qw = new LambdaQueryWrapper<>();
        if ("patient".equals(u.role())) {
            qw.eq(TrainingRecord::getPatientId, patientService.currentPatientId());
        } else if (patientId != null) {
            qw.eq(TrainingRecord::getPatientId, patientId);
        }
        qw.orderByDesc(TrainingRecord::getRecordDate)
          .orderByDesc(TrainingRecord::getId);
        Page<TrainingRecord> p = recordMapper.selectPage(new Page<>(page, size), qw);

        Map<Long, String> nameMap = patientService.nameMap(
                p.getRecords().stream().map(TrainingRecord::getPatientId).distinct().toList());
        List<Long> planIds = p.getRecords().stream()
                .map(TrainingRecord::getPlanId).filter(java.util.Objects::nonNull).distinct().toList();
        Map<Long, String> actionMap = planIds.isEmpty() ? Map.of() :
                planMapper.selectBatchIds(planIds).stream()
                        .collect(Collectors.toMap(RehabPlan::getId, RehabPlan::getActionName));

        Page<RecordVO> vo = new Page<>(p.getCurrent(), p.getSize(), p.getTotal());
        vo.setRecords(p.getRecords().stream().map(r -> new RecordVO(
                r.getId(), r.getPatientId(), nameMap.get(r.getPatientId()),
                r.getPlanId(), actionMap.get(r.getPlanId()),
                r.getRepsDone(), r.getAngle(), r.getVasScore(),
                r.getRemark(), r.getRecordDate(), r.getCreateTime()
        )).toList());
        return vo;
    }

    /** 看板趋势：近 N 天每日统计 */
    public List<TrendPoint> trend(int days) {
        LocalDate start = LocalDate.now().minusDays(days - 1L);
        Map<LocalDate, TrendPoint> byDate = recordMapper.selectDailyStats(start).stream()
                .collect(Collectors.toMap(TrendPoint::getDate, t -> t));
        java.util.ArrayList<TrendPoint> result = new java.util.ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate d = LocalDate.now().minusDays(i);
            result.add(byDate.getOrDefault(d, new TrendPoint(d, 0L, BigDecimal.ZERO, BigDecimal.ZERO)));
        }
        return result;
    }
}
