package com.example.ortho.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("patient")
public class Patient {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String name;
    private String gender;
    private Integer age;
    private String surgeryType;
    private LocalDate surgeryDate;
    private String limbSide;
    private String implant;
    private String allergyHistory;
    private Long doctorId;
    private LocalDateTime createTime;
}
