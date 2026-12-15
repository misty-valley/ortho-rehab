package com.example.ortho.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.ortho.common.R;
import com.example.ortho.dto.PatientDTO;
import com.example.ortho.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/patient")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    /** 患者列表（分页/筛选），医生专属（SecurityConfig 控制，患者访问返回 403） */
    @GetMapping("/list")
    public R<Page<PatientService.PatientVO>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword) {
        return R.ok(patientService.page(page, size, keyword));
    }

    /** 患者详情：医生或本人 */
    @GetMapping("/{id}")
    public R<Map<String, Object>> detail(@PathVariable Long id) {
        return R.ok(patientService.detail(id));
    }

    /** 医生新建患者档案（含登录账号） */
    @PostMapping
    public R<Void> add(@Valid @RequestBody PatientDTO dto) {
        patientService.add(dto);
        return R.ok();
    }
}
