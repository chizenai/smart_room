package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zixishi.server.dto.CreateRoleRequest;
import com.zixishi.server.dto.UpdateRoleRequest;
import com.zixishi.server.entity.SysPermission;
import com.zixishi.server.entity.SysRole;

import java.util.List;
import java.util.Map;

public interface PermissionService {
    
    List<String> getUserPermissions(Long adminId);
    
    List<SysRole> getUserRoles(Long adminId);
    
    List<SysPermission> getUserMenus(Long adminId);
    
    boolean hasPermission(Long adminId, String permissionCode);
    
    boolean isSuperAdmin(Long adminId);
    
    Page<SysRole> listRoles(int page, int size, String keyword);
    
    SysRole getRoleById(Long roleId);
    
    SysRole createRole(CreateRoleRequest request);
    
    SysRole updateRole(Long roleId, UpdateRoleRequest request);
    
    void deleteRole(Long roleId);
    
    void toggleRoleStatus(Long roleId);
    
    List<SysPermission> getAllPermissions();
    
    List<Map<String, Object>> getPermissionTree();
    
    List<Long> getRolePermissionIds(Long roleId);
    
    void assignPermissionsToRole(Long roleId, List<Long> permissionIds);
}
