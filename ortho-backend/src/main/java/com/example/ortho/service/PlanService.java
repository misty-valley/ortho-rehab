package com.example.ortho.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.ortho.common.BizException;
import com.example.ortho.dto.PlanDTO;
import com.example.ortho.entity.RehabPlan;
import com.example.ortho.mapper.RehabPlanMapper;
import com.example.ortho.util.AuthUser;
import com.example.ortho.util.SecurityUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final RehabPlanMapper planMapper;
    private final PatientService patientService;
    private final OperateLogService logService;

    @Data
    @AllArgsConstructor
    public static class PlanVO {
        private Long id;
        private Long patientId;
        private String patientName;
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

    /**
     * 计划列表：
     * - 患者：仅能看到本人【已发布】的计划（业务规则）
     * - 医生：全部计划，可按患者筛选
     */
    public List<PlanVO> list(Long patientId) {
        AuthUser u = SecurityUtil.currentUser();
        LambdaQueryWrapper<RehabPlan> qw = new LambdaQueryWrapper<>();
        if ("patient".equals(u.role())) {
            qw.eq(RehabPlan::getPatientId, patientService.currentPatientId())
              .eq(RehabPlan::getStatus, "published");
        } else if (patientId != null) {
            qw.eq(RehabPlan::getPatientId, patientId);
        }
        qw.orderByDesc(RehabPlan::getId);
        List<RehabPlan> plans = planMapper.selectList(qw);
        Map<Long, String> nameMap = patientService.nameMap(
                plans.stream().map(RehabPlan::getPatientId).distinct().toList());
        return plans.stream().map(p -> new PlanVO(
                p.getId(), p.getPatientId(), nameMap.get(p.getPatientId()),
                p.getStage(), p.getActionName(), p.getSets(), p.getReps(),
                p.getFrequency(), p.getStartDate(), p.getEndDate(),
                p.getStatus(), p.getCreateTime()
        )).toList();
    }

    public void create(PlanDTO dto) {
        AuthUser u = SecurityUtil.currentUser();
        RehabPlan p = new RehabPlan();
        p.setPatientId(dto.getPatientId());
        p.setStage(dto.getStage());
        p.setActionName(dto.getActionName());
        p.setSets(dto.getSets());
        p.setReps(dto.getReps());
        p.setFrequency(dto.getFrequency());
        p.setStartDate(dto.getStartDate());
        p.setEndDate(dto.getEndDate());
        p.setStatus(dto.getStatus() == null ? "published" : dto.getStatus());
        planMapper.insert(p);
        logService.log(u.username(), "制定康复计划：" + dto.getActionName());
    }

    /** 计划状态切换（草稿↔发布） */
    public void updateStatus(Long id, String status) {
        RehabPlan p = planMapper.selectById(id);
        if (p == null) {
            throw new BizException(404, "计划不存在");
        }
        p.setStatus(status);
        planMapper.updateById(p);
        logService.log(SecurityUtil.currentUser().username(),
                "计划状态变更 #" + id + " -> " + status);
    }
}
