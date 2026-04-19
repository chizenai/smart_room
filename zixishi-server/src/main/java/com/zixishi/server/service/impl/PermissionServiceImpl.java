package com.zixishi.server.service.impl;

import com.zixishi.server.entity.SysPermission;
import com.zixishi.server.entity.SysRole;
import com.zixishi.server.mapper.SysPermissionMapper;
import com.zixishi.server.mapper.SysRoleMapper;
import com.zixishi.server.service.PermissionService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PermissionServiceImpl implements PermissionService {

    @Resource
    private SysPermissionMapper permissionMapper;

    @Resource
    private SysRoleMapper roleMapper;

    @Override
    public List<String> getUserPermissions(Long adminId) {
        return permissionMapper.selectPermissionCodesByAdminId(adminId);
    }

    @Override
    public List<SysRole> getUserRoles(Long adminId) {
        return roleMapper.selectRolesByAdminId(adminId);
    }

    @Override
    public List<SysPermission> getUserMenus(Long adminId) {
        return permissionMapper.selectMenusByAdminId(adminId);
    }

    @Override
    public boolean hasPermission(Long adminId, String permissionCode) {
        List<String> permissions = getUserPermissions(adminId);
        return permissions != null && permissions.contains(permissionCode);
    }

    @Override
    public boolean isSuperAdmin(Long adminId) {
        List<SysRole> roles = getUserRoles(adminId);
        if (roles == null || roles.isEmpty()) {
            return false;
        }
        return roles.stream()
                .anyMatch(role -> "SUPER_ADMIN".equals(role.getRoleCode()));
    }
}
