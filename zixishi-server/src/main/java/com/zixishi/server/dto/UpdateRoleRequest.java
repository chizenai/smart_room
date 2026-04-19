package com.zixishi.server.dto;

import lombok.Data;

@Data
public class UpdateRoleRequest {
    
    private String roleName;
    private String description;
    private Integer sortOrder;
    private Integer status;
}
