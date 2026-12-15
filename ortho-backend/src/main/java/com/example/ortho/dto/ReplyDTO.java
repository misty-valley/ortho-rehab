package com.example.ortho.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReplyDTO {
    @NotBlank(message = "回复内容不能为空")
    @Size(max = 500, message = "回复最长 500 字")
    private String reply;
}
