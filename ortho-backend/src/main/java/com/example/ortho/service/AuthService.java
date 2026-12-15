package com.example.ortho.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.ortho.common.BizException;
import com.example.ortho.dto.LoginDTO;
import com.example.ortho.dto.RegisterDTO;
import com.example.ortho.entity.Patient;
import com.example.ortho.entity.SysUser;
import com.example.ortho.mapper.PatientMapper;
import com.example.ortho.mapper.SysUserMapper;
import com.example.ortho.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final PatientMapper patientMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final OperateLogService logService;

    public Map<String, Object> login(LoginDTO dto) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(401, "账号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(403, "账号已被禁用");
        }
        String token = jwtUtil.generate(user.getId(), user.getUsername(), user.getRole());
        Long patientId = null;
        if ("patient".equals(user.getRole())) {
            Patient p = patientMapper.selectOne(new LambdaQueryWrapper<Patient>()
                    .eq(Patient::getUserId, user.getId()));
            patientId = p == null ? null : p.getId();
        }
        logService.log(user.getUsername(), "用户登录");

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("role", user.getRole());
        data.put("realName", user.getRealName());
        data.put("userId", user.getId());
        data.put("patientId", patientId);
        return data;
    }

    public void register(RegisterDTO dto) {
        Long cnt = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (cnt > 0) {
            throw new BizException("用户名已存在");
        }
        SysUser u = new SysUser();
        u.setUsername(dto.getUsername());
        u.setPassword(passwordEncoder.encode(dto.getPassword()));
        u.setRealName(dto.getRealName());
        u.setRole("patient");   // 公开注册仅限患者角色，医生/管理员由管理员创建
        u.setStatus(1);
        userMapper.insert(u);
        logService.log(dto.getUsername(), "患者注册");
    }
}
