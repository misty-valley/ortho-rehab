package com.example.ortho.service;

import com.example.ortho.entity.Message;
import com.example.ortho.entity.Patient;
import com.example.ortho.entity.RehabPlan;
import com.example.ortho.entity.SysUser;
import com.example.ortho.entity.TrainingRecord;
import com.example.ortho.entity.Warning;
import com.example.ortho.mapper.MessageMapper;
import com.example.ortho.mapper.PatientMapper;
import com.example.ortho.mapper.RehabPlanMapper;
import com.example.ortho.mapper.SysUserMapper;
import com.example.ortho.mapper.TrainingRecordMapper;
import com.example.ortho.mapper.WarningMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 首次启动自动写入模拟演示数据（全部模拟生成，不含真实患者信息）。
 * 模拟账号密码统一为 123456（仅课程环境），密码以 BCrypt 加盐哈希存储。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SysUserMapper userMapper;
    private final PatientMapper patientMapper;
    private final RehabPlanMapper planMapper;
    private final TrainingRecordMapper recordMapper;
    private final MessageMapper messageMapper;
    private final WarningMapper warningMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userMapper.selectCount(null) > 0) {
            return; // 已有数据则跳过
        }
        String hash = passwordEncoder.encode("123456");

        // 用户
        SysUser admin = user("admin", hash, "系统管理员", "admin");
        SysUser doctor = user("doctor01", hash, "李医生", "doctor");
        SysUser p1 = user("patient01", hash, "张建国", "patient");
        SysUser p2 = user("patient02", hash, "王秀兰", "patient");

        // 患者档案
        Patient pat1 = patient(p1.getId(), "张建国", "男", 68, "全髋关节置换",
                LocalDate.of(2026, 10, 20), "左肢", "生物型假体", "青霉素过敏", doctor.getId());
        Patient pat2 = patient(p2.getId(), "王秀兰", "女", 61, "膝关节置换",
                LocalDate.of(2026, 11, 5), "右肢", "骨水泥型假体", "无", doctor.getId());

        // 康复计划
        plan(pat1.getId(), "0-2周", "踝泵训练", 3, 20, "每日 3 次", "published");
        plan(pat1.getId(), "2-6周", "直腿抬高", 3, 15, "每日 3 次", "published");
        plan(pat1.getId(), "2-6周", "股四头肌等长收缩", 3, 10, "每日 2 次", "published");
        plan(pat1.getId(), "6-12周", "扶拐部分负重行走", 2, 5, "每日 1 次", "draft");
        plan(pat2.getId(), "0-2周", "踝泵训练", 3, 20, "每日 3 次", "published");
        plan(pat2.getId(), "2-6周", "坐位伸膝训练", 3, 12, "每日 2 次", "published");

        // 训练记录：张建国近 10 天，疼痛递减、活动度递增（模拟康复过程）
        recordSeries(pat1.getId(), 1L, LocalDate.now().minusDays(9), new BigDecimal("7.5"), new BigDecimal("35"));
        recordSeries(pat1.getId(), 1L, LocalDate.now().minusDays(7), new BigDecimal("6.8"), new BigDecimal("42"));
        recordSeries(pat1.getId(), 2L, LocalDate.now().minusDays(5), new BigDecimal("5.5"), new BigDecimal("50"));
        recordSeries(pat1.getId(), 2L, LocalDate.now().minusDays(3), new BigDecimal("4.2"), new BigDecimal("58"));
        recordSeries(pat1.getId(), 2L, LocalDate.now().minusDays(1), new BigDecimal("3.6"), new BigDecimal("65"));
        // 王秀兰近 3 天
        recordSeries(pat2.getId(), 5L, LocalDate.now().minusDays(2), new BigDecimal("6.5"), new BigDecimal("40"));
        recordSeries(pat2.getId(), 5L, LocalDate.now().minusDays(1), new BigDecimal("6.6"), new BigDecimal("45"));
        recordSeries(pat2.getId(), 6L, LocalDate.now(), new BigDecimal("6.4"), new BigDecimal("48"));

        // 预警：王秀兰连续 3 次 VAS >= 6
        Warning w = new Warning();
        w.setPatientId(pat2.getId());
        w.setType("pain");
        w.setDetail("连续三次疼痛评分≥6，请及时关注");
        w.setLevel("danger");
        w.setHandled(0);
        warningMapper.insert(w);

        // 留言示例
        Message m = new Message();
        m.setPatientId(pat1.getId());
        m.setContent("医生您好，最近直腿抬高时膝盖有点酸，需要减少次数吗？");
        m.setDoctorId(doctor.getId());
        m.setReply("轻微酸胀属正常反应，保持当前强度，训练后冰敷 15 分钟即可。若疼痛加剧请及时留言。");
        m.setReplyTime(java.time.LocalDateTime.now().minusDays(1));
        messageMapper.insert(m);

        log.info("演示数据初始化完成：admin / doctor01 / patient01 / patient02（密码 123456，仅课程演示）");
    }

    private SysUser user(String username, String hash, String realName, String role) {
        SysUser u = new SysUser();
        u.setUsername(username);
        u.setPassword(hash);
        u.setRealName(realName);
        u.setRole(role);
        u.setStatus(1);
        userMapper.insert(u);
        return u;
    }

    private Patient patient(Long userId, String name, String gender, int age, String surgeryType,
                            LocalDate surgeryDate, String limbSide, String implant,
                            String allergy, Long doctorId) {
        Patient p = new Patient();
        p.setUserId(userId);
        p.setName(name);
        p.setGender(gender);
        p.setAge(age);
        p.setSurgeryType(surgeryType);
        p.setSurgeryDate(surgeryDate);
        p.setLimbSide(limbSide);
        p.setImplant(implant);
        p.setAllergyHistory(allergy);
        p.setDoctorId(doctorId);
        patientMapper.insert(p);
        return p;
    }

    private void plan(Long patientId, String stage, String action, int sets, int reps,
                      String frequency, String status) {
        RehabPlan p = new RehabPlan();
        p.setPatientId(patientId);
        p.setStage(stage);
        p.setActionName(action);
        p.setSets(sets);
        p.setReps(reps);
        p.setFrequency(frequency);
        p.setStartDate(LocalDate.now().minusDays(7));
        p.setEndDate(LocalDate.now().plusDays(21));
        p.setStatus(status);
        planMapper.insert(p);
    }

    private void recordSeries(Long patientId, Long planId, LocalDate date,
                              BigDecimal vas, BigDecimal angle) {
        TrainingRecord r = new TrainingRecord();
        r.setPatientId(patientId);
        r.setPlanId(planId);
        r.setRepsDone(15);
        r.setAngle(angle);
        r.setVasScore(vas);
        r.setRemark("模拟数据");
        r.setRecordDate(date);
        recordMapper.insert(r);
    }
}
