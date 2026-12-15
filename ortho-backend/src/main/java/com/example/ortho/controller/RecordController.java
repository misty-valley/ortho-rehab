package com.example.ortho.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.ortho.common.R;
import com.example.ortho.dto.RecordDTO;
import com.example.ortho.service.RecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/record")
@RequiredArgsConstructor
public class RecordController {

    private final RecordService recordService;

    /** 训练记录列表：患者见本人，医生可按患者筛选 */
    @GetMapping("/list")
    public R<Page<RecordService.RecordVO>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Long patientId) {
        return R.ok(recordService.page(page, size, patientId));
    }

    /** 患者新增训练打卡：患者 id 从 JWT 解析，防止越权篡改 */
    @PostMapping
    public R<Void> add(@Valid @RequestBody RecordDTO dto) {
        recordService.addRecord(dto);
        return R.ok();
    }
}
