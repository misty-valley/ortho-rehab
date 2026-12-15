package com.example.ortho.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.ortho.common.BizException;
import com.example.ortho.dto.PatientDTO;
import com.example.ortho.entity.Patient;
import com.example.ortho.entity.SysUser;
import com.example.ortho.mapper.PatientMapper;
import com.example.ortho.mapper.SysUserMapper;
import com.example.ortho.util.AuthUser;
import com.example.ortho.util.SecurityUtil;
import com.example.ortho.util.StageUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientMapper patientMapper;
    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final OperateLogService logService;

    @Data
    @AllArgsConstructor
    public static class PatientVO {
        private Long id;
        private String name;
        private String gender;
        private Integer age;
        private String surgeryType;
        private LocalDate surgeryDate;
        private String limbSide;
        private String implant;
        private String allergyHistory;
        private Long doctorId;
        private String username;
        private String stage;
    }

    public Page<PatientVO> page(long page, long size, String keyword) {
        Page<Patient> p = patientMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Patient>()
                        .like(StringUtils.hasText(keyword), Patient::getName, keyword)
                        .orderByDesc(Patient::getId));
        Map<Long, String> userMap = usernameMap(p.getRecords());
        Page<PatientVO> vo = new Page<>(p.getCurrent(), p.getSize(), p.getTotal());
        vo.setRecords(p.getRecords().stream().map(pat -> new PatientVO(
                pat.getId(), pat.getName(), pat.getGender(), pat.getAge(),
                pat.getSurgeryType(), pat.getSurgeryDate(), pat.getLimbSide(),
                pat.getImplant(), pat.getAllergyHistory(), pat.getDoctorId(),
                userMap.get(pat.getUserId()), StageUtil.compute(pat.getSurgeryDate())
        )).toList());
        return vo;
    }

    /** 医生新建患者：创建患者登录账号 + 档案（事务） */
    @Transactional
    public void add(PatientDTO dto) {
        AuthUser doctor = SecurityUtil.currentUser();
        Long cnt = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (cnt > 0) {
            throw new BizException("登录账号已存在");
        }
        SysUser u = new SysUser();
        u.setUsername(dto.getUsername());
        u.setPassword(passwordEncoder.encode(dto.getPassword()));
        u.setRealName(dto.getName());
        u.setRole("patient");
        u.setStatus(1);
        userMapper.insert(u);

        Patient p = new Patient();
        BeanUtils.copyProperties(dto, p, "username", "password");
        p.setUserId(u.getId());
        p.setDoctorId(doctor.id());
        patientMapper.insert(p);
        logService.log(doctor.username(), "新增患者档案：" + dto.getName());
    }

    /** 医生或患者本人可查看详情，防止越权 */
    public Map<String, Object> detail(Long id) {
        Patient p = patientMapper.selectById(id);
        if (p == null) {
            throw new BizException(404, "患者不存在");
        }
        AuthUser u = SecurityUtil.currentUser();
        if (!"doctor".equals(u.role()) && !p.getUserId().equals(u.id())) {
            throw new BizException(403, "无权限查看该患者档案");
        }
        SysUser su = userMapper.selectById(p.getUserId());
        Map<String, Object> m = new HashMap<>();
        m.put("patient", p);
        m.put("username", su == null ? null : su.getUsername());
        m.put("stage", StageUtil.compute(p.getSurgeryDate()));
        return m;
    }

    /** 根据当前登录用户（sys_user.id）解析患者档案 id；医生调用时抛出异常 */
    public Long currentPatientId() {
        AuthUser u = SecurityUtil.currentUser();
        Patient p = patientMapper.selectOne(new LambdaQueryWrapper<Patient>()
                .eq(Patient::getUserId, u.id()));
        if (p == null) {
            throw new BizException(403, "当前账号无患者档案，请联系医生建档");
        }
        return p.getId();
    }

    public Map<Long, String> usernameMap(List<Patient> patients) {
        List<Long> ids = patients.stream().map(Patient::getUserId).toList();
        if (ids.isEmpty()) {
            return Map.of();
        }
        return userMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(SysUser::getId, SysUser::getUsername));
    }

    public Map<Long, String> nameMap(List<Long> patientIds) {
        if (patientIds.isEmpty()) {
            return Map.of();
        }
        return patientMapper.selectBatchIds(patientIds).stream()
                .collect(Collectors.toMap(Patient::getId, Patient::getName));
    }
}
