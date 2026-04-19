package com.zixishi.server.dto;

import lombok.Data;

@Data
public class CreateRoleRequest {
    
    private String roleName;
    private String roleCode;
    private String description;
    private Integer sortOrder;
}
