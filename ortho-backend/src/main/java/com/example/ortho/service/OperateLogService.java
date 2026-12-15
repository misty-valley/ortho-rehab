package com.example.ortho.service;

import com.example.ortho.entity.OperateLog;
import com.example.ortho.mapper.OperateLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** 关键操作日志：登录、打卡、计划变更、留言等（任务书"应用关键操作日志"要求） */
@Service
@RequiredArgsConstructor
public class OperateLogService {

    private final OperateLogMapper logMapper;

    public void log(String username, String operation) {
        OperateLog l = new OperateLog();
        l.setUsername(username);
        l.setOperation(operation);
        l.setIp(clientIp());
        logMapper.insert(l);
    }

    private static String clientIp() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return "-";
        }
        HttpServletRequest req = attrs.getRequest();
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        String real = req.getHeader("X-Real-IP");
        return real != null ? real : req.getRemoteAddr();
    }
}
