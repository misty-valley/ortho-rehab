package com.example.ortho.controller;

import com.example.ortho.common.R;
import com.example.ortho.dto.PlanDTO;
import com.example.ortho.service.PlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/plan")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    /** 计划列表：患者仅见本人已发布计划，医生可见全部 */
    @GetMapping("/list")
    public R<List<PlanService.PlanVO>> list(@RequestParam(required = false) Long patientId) {
        return R.ok(planService.list(patientId));
    }

    /** 医生制定康复计划 */
    @PostMapping
    public R<Void> create(@Valid @RequestBody PlanDTO dto) {
        planService.create(dto);
        return R.ok();
    }

    /** 医生发布/撤回计划 */
    @PutMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id, @RequestParam String status) {
        planService.updateStatus(id, status);
        return R.ok();
    }
}
