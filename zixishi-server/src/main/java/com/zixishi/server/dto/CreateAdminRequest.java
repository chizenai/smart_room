package com.zixishi.server.dto;

import lombok.Data;

@Data
public class CreateAdminRequest {
    
    private String username;
    private String password;
    private String name;
    private String avatarUrl;
    private String roleCode;
}
