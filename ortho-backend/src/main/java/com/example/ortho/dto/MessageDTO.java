package com.example.ortho.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MessageDTO {
    @NotBlank(message = "留言内容不能为空")
    @Size(max = 500, message = "留言最长 500 字")
    private String content;
}
