package com.zixishi.server.service;

import com.zixishi.server.entity.SysPermission;
import com.zixishi.server.entity.SysRole;

import java.util.List;

public interface PermissionService {
    
    List<String> getUserPermissions(Long adminId);
    
    List<SysRole> getUserRoles(Long adminId);
    
    List<SysPermission> getUserMenus(Long adminId);
    
    boolean hasPermission(Long adminId, String permissionCode);
    
    boolean isSuperAdmin(Long adminId);
}
