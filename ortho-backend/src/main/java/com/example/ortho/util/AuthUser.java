package com.example.ortho.util;

/** 当前登录用户信息，由 JwtAuthFilter 写入 SecurityContext */
public record AuthUser(Long id, String username, String role) {
}
