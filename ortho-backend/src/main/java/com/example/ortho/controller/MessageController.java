package com.example.ortho.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.ortho.common.R;
import com.example.ortho.dto.MessageDTO;
import com.example.ortho.dto.ReplyDTO;
import com.example.ortho.service.MessageService;
import com.example.ortho.service.WarningService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final WarningService warningService;

    /** 留言列表：患者见本人留言，医生见全部 */
    @GetMapping("/message/list")
    public R<List<MessageService.MessageVO>> list(@RequestParam(required = false) Long patientId) {
        return R.ok(messageService.list(patientId));
    }

    /** 患者留言 */
    @PostMapping("/message")
    public R<Void> create(@Valid @RequestBody MessageDTO dto) {
        messageService.create(dto);
        return R.ok();
    }

    /** 医生回复 */
    @PostMapping("/message/{id}/reply")
    public R<Void> reply(@PathVariable Long id, @Valid @RequestBody ReplyDTO dto) {
        messageService.reply(id, dto);
        return R.ok();
    }

    /** 预警列表（医生） */
    @GetMapping("/warning/list")
    public R<Page<MessageService.WarningVO>> warnings(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Integer handled) {
        return R.ok(messageService.warningPage(page, size, handled));
    }

    /** 医生处理预警 */
    @PostMapping("/warning/{id}/handle")
    public R<Void> handle(@PathVariable Long id) {
        warningService.handle(id);
        return R.ok();
    }
}
