package com.example.ortho.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("warning")
public class Warning {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long patientId;
    private String type;
    private String detail;
    private String level;
    private Integer handled;
    private LocalDateTime createTime;
}
