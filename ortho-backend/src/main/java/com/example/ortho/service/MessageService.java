package com.example.ortho.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.ortho.common.BizException;
import com.example.ortho.entity.Message;
import com.example.ortho.entity.Warning;
import com.example.ortho.dto.MessageDTO;
import com.example.ortho.dto.ReplyDTO;
import com.example.ortho.mapper.MessageMapper;
import com.example.ortho.mapper.WarningMapper;
import com.example.ortho.util.AuthUser;
import com.example.ortho.util.SecurityUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageMapper messageMapper;
    private final WarningMapper warningMapper;
    private final PatientService patientService;
    private final OperateLogService logService;

    @Data
    @AllArgsConstructor
    public static class MessageVO {
        private Long id;
        private Long patientId;
        private String patientName;
        private Long doctorId;
        private String content;
        private String reply;
        private LocalDateTime createTime;
        private LocalDateTime replyTime;
    }

    /** 患者留言：patientId 从 JWT 解析 */
    public void create(MessageDTO dto) {
        AuthUser u = SecurityUtil.currentUser();
        Message m = new Message();
        m.setPatientId(patientService.currentPatientId());
        m.setContent(dto.getContent());
        messageMapper.insert(m);
        logService.log(u.username(), "患者留言：" + dto.getContent());
    }

    /** 医生回复 */
    public void reply(Long id, ReplyDTO dto) {
        AuthUser u = SecurityUtil.currentUser();
        Message m = messageMapper.selectById(id);
        if (m == null) {
            throw new BizException(404, "留言不存在");
        }
        m.setDoctorId(u.id());
        m.setReply(dto.getReply());
        m.setReplyTime(LocalDateTime.now());
        messageMapper.updateById(m);
        logService.log(u.username(), "回复留言 #" + id);
    }

    /**
     * 留言可见性业务规则：
     * - 患者：仅能看到本人留言及医生回复
     * - 医生：可见全部留言，可按患者筛选
     */
    public List<MessageVO> list(Long patientId) {
        AuthUser u = SecurityUtil.currentUser();
        LambdaQueryWrapper<Message> qw = new LambdaQueryWrapper<>();
        if ("patient".equals(u.role())) {
            qw.eq(Message::getPatientId, patientService.currentPatientId());
        } else if (patientId != null) {
            qw.eq(Message::getPatientId, patientId);
        }
        qw.orderByDesc(Message::getId);
        List<Message> list = messageMapper.selectList(qw);
        Map<Long, String> nameMap = patientService.nameMap(
                list.stream().map(Message::getPatientId).distinct().toList());
        return list.stream().map(m -> new MessageVO(
                m.getId(), m.getPatientId(), nameMap.get(m.getPatientId()),
                m.getDoctorId(), m.getContent(), m.getReply(),
                m.getCreateTime(), m.getReplyTime()
        )).toList();
    }

    @Data
    @AllArgsConstructor
    public static class WarningVO {
        private Long id;
        private Long patientId;
        private String patientName;
        private String type;
        private String detail;
        private String level;
        private Integer handled;
        private LocalDateTime createTime;
    }

    public Page<WarningVO> warningPage(long page, long size, Integer handled) {
        LambdaQueryWrapper<Warning> qw = new LambdaQueryWrapper<>();
        if (handled != null) {
            qw.eq(Warning::getHandled, handled);
        }
        qw.orderByDesc(Warning::getId);
        Page<Warning> p = warningMapper.selectPage(new Page<>(page, size), qw);
        Map<Long, String> nameMap = patientService.nameMap(
                p.getRecords().stream().map(Warning::getPatientId).distinct().toList());
        Page<WarningVO> vo = new Page<>(p.getCurrent(), p.getSize(), p.getTotal());
        vo.setRecords(p.getRecords().stream().map(w -> new WarningVO(
                w.getId(), w.getPatientId(), nameMap.get(w.getPatientId()),
                w.getType(), w.getDetail(), w.getLevel(), w.getHandled(), w.getCreateTime()
        )).toList());
        return vo;
    }
}
