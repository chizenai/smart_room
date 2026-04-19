package com.zixishi.server.dto;

import lombok.Data;

@Data
public class UpdateAdminRequest {
    
    private String name;
    private String avatarUrl;
    private String roleCode;
    private Integer status;
}
