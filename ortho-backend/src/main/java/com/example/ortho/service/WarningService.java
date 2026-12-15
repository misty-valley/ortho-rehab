package com.example.ortho.service;

import com.example.ortho.entity.Warning;
import com.example.ortho.mapper.WarningMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 预警服务：由打卡服务在满足规则时调用；医生在看板查看与处理 */
@Service
@RequiredArgsConstructor
public class WarningService {

    private final WarningMapper warningMapper;

    public void create(Long patientId, String type, String detail, String level) {
        Warning w = new Warning();
        w.setPatientId(patientId);
        w.setType(type);
        w.setDetail(detail);
        w.setLevel(level);
        w.setHandled(0);
        warningMapper.insert(w);
    }

    public void handle(Long id) {
        Warning w = warningMapper.selectById(id);
        if (w != null) {
            w.setHandled(1);
            warningMapper.updateById(w);
        }
    }
}
