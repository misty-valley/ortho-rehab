package com.example.ortho.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/** 医生新建患者：同时创建患者登录账号与档案 */
@Data
public class PatientDTO {
    @NotBlank(message = "登录账号不能为空")
    private String username;
    @NotBlank(message = "初始密码不能为空")
    private String password;
    @NotBlank(message = "姓名不能为空")
    private String name;
    private String gender;
    private Integer age;
    private String surgeryType;
    @NotNull(message = "手术日期不能为空")
    private LocalDate surgeryDate;
    private String limbSide;
    private String implant;
    private String allergyHistory;
}
