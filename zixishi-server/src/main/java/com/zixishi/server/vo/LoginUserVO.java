package com.zixishi.server.vo;

import lombok.Data;

@Data
public class LoginUserVO {

    private Long id;
    private String name;
    private String avatarUrl;
    private String role;       // 角色：student/admin/super_admin
    private String userType;   // STUDENT / ADMIN
    private String studentNo;  // 学号（学生登录时有值）
    private String username;   // 管理员登录名
}
