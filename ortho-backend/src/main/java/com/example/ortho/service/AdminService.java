package com.example.ortho.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.ortho.common.BizException;
import com.example.ortho.entity.OperateLog;
import com.example.ortho.entity.SysUser;
import com.example.ortho.mapper.OperateLogMapper;
import com.example.ortho.mapper.SysUserMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/** 管理员：用户管理与日志审计 */
@Service
@RequiredArgsConstructor
public class AdminService {

    private final SysUserMapper userMapper;
    private final OperateLogMapper logMapper;

    @Data
    @AllArgsConstructor
    public static class UserVO {
        private Long id;
        private String username;
        private String realName;
        private String role;
        private String phone;
        private Integer status;
        private LocalDateTime createTime;
    }

    /** 用户列表（分页），绝不返回密码哈希 */
    public Page<UserVO> pageUsers(long page, long size, String keyword) {
        Page<SysUser> p = userMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<SysUser>()
                        .like(StringUtils.hasText(keyword), SysUser::getUsername, keyword)
                        .orderByAsc(SysUser::getId));
        Page<UserVO> vo = new Page<>(p.getCurrent(), p.getSize(), p.getTotal());
        vo.setRecords(p.getRecords().stream().map(u -> new UserVO(
                u.getId(), u.getUsername(), u.getRealName(), u.getRole(),
                u.getPhone(), u.getStatus(), u.getCreateTime()
        )).toList());
        return vo;
    }

    public void setUserStatus(Long id, Integer status) {
        SysUser u = userMapper.selectById(id);
        if (u == null) {
            throw new BizException(404, "用户不存在");
        }
        if ("admin".equals(u.getRole())) {
            throw new BizException("不能禁用管理员账号");
        }
        u.setStatus(status);
        userMapper.updateById(u);
    }

    /** 操作日志审计（分页） */
    public Page<OperateLog> pageLogs(long page, long size) {
        return logMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<OperateLog>().orderByDesc(OperateLog::getId));
    }
}
