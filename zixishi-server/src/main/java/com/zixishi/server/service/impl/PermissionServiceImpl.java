package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zixishi.server.dto.CreateRoleRequest;
import com.zixishi.server.dto.UpdateRoleRequest;
import com.zixishi.server.entity.SysPermission;
import com.zixishi.server.entity.SysRole;
import com.zixishi.server.entity.SysRolePermission;
import com.zixishi.server.mapper.SysPermissionMapper;
import com.zixishi.server.mapper.SysRoleMapper;
import com.zixishi.server.mapper.SysRolePermissionMapper;
import com.zixishi.server.service.PermissionService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PermissionServiceImpl implements PermissionService {

    @Resource
    private SysPermissionMapper permissionMapper;

    @Resource
    private SysRoleMapper roleMapper;

    @Resource
    private SysRolePermissionMapper rolePermissionMapper;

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

    @Override
    public Page<SysRole> listRoles(int page, int size, String keyword) {
        Page<SysRole> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysRole::getRoleName, keyword)
                   .or()
                   .like(SysRole::getRoleCode, keyword);
        }
        wrapper.orderByAsc(SysRole::getSortOrder);
        
        return roleMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public SysRole getRoleById(Long roleId) {
        return roleMapper.selectById(roleId);
    }

    @Override
    @Transactional
    public SysRole createRole(CreateRoleRequest request) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleCode, request.getRoleCode());
        if (roleMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("角色代码已存在");
        }
        
        SysRole role = new SysRole();
        role.setRoleName(request.getRoleName());
        role.setRoleCode(request.getRoleCode());
        role.setDescription(request.getDescription());
        role.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        role.setStatus(1);
        
        roleMapper.insert(role);
        return role;
    }

    @Override
    @Transactional
    public SysRole updateRole(Long roleId, UpdateRoleRequest request) {
        SysRole role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new RuntimeException("角色不存在");
        }
        
        if ("SUPER_ADMIN".equals(role.getRoleCode())) {
            throw new RuntimeException("超级管理员角色不可修改");
        }
        
        if (request.getRoleName() != null) {
            role.setRoleName(request.getRoleName());
        }
        if (request.getDescription() != null) {
            role.setDescription(request.getDescription());
        }
        if (request.getSortOrder() != null) {
            role.setSortOrder(request.getSortOrder());
        }
        if (request.getStatus() != null) {
            role.setStatus(request.getStatus());
        }
        
        roleMapper.updateById(role);
        return role;
    }

    @Override
    @Transactional
    public void deleteRole(Long roleId) {
        SysRole role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new RuntimeException("角色不存在");
        }
        
        if ("SUPER_ADMIN".equals(role.getRoleCode())) {
            throw new RuntimeException("超级管理员角色不可删除");
        }
        
        LambdaQueryWrapper<SysRolePermission> rpWrapper = new LambdaQueryWrapper<>();
        rpWrapper.eq(SysRolePermission::getRoleId, roleId);
        rolePermissionMapper.delete(rpWrapper);
        
        roleMapper.deleteById(roleId);
    }

    @Override
    @Transactional
    public void toggleRoleStatus(Long roleId) {
        SysRole role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new RuntimeException("角色不存在");
        }
        
        if ("SUPER_ADMIN".equals(role.getRoleCode())) {
            throw new RuntimeException("超级管理员角色不可禁用");
        }
        
        LambdaUpdateWrapper<SysRole> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SysRole::getId, roleId)
               .set(SysRole::getStatus, role.getStatus() == 1 ? 0 : 1);
        roleMapper.update(null, wrapper);
    }

    @Override
    public List<SysPermission> getAllPermissions() {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getStatus, 1)
               .orderByAsc(SysPermission::getSortOrder);
        return permissionMapper.selectList(wrapper);
    }

    @Override
    public List<Map<String, Object>> getPermissionTree() {
        List<SysPermission> allPermissions = getAllPermissions();
        return buildPermissionTree(allPermissions, 0L);
    }

    private List<Map<String, Object>> buildPermissionTree(List<SysPermission> permissions, Long parentId) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (SysPermission permission : permissions) {
            if (permission.getParentId() != null && permission.getParentId().equals(parentId)) {
                Map<String, Object> node = new HashMap<>();
                node.put("id", permission.getId());
                node.put("label", permission.getPermissionName());
                node.put("permissionCode", permission.getPermissionCode());
                node.put("resourceType", permission.getResourceType());
                node.put("parentId", permission.getParentId());
                
                List<Map<String, Object>> children = buildPermissionTree(permissions, permission.getId());
                if (!children.isEmpty()) {
                    node.put("children", children);
                }
                
                result.add(node);
            }
        }
        
        return result;
    }

    @Override
    public List<Long> getRolePermissionIds(Long roleId) {
        LambdaQueryWrapper<SysRolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRolePermission::getRoleId, roleId);
        List<SysRolePermission> rolePermissions = rolePermissionMapper.selectList(wrapper);
        
        return rolePermissions.stream()
                .map(SysRolePermission::getPermissionId)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void assignPermissionsToRole(Long roleId, List<Long> permissionIds) {
        SysRole role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new RuntimeException("角色不存在");
        }
        
        LambdaQueryWrapper<SysRolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRolePermission::getRoleId, roleId);
        rolePermissionMapper.delete(wrapper);
        
        if (permissionIds != null && !permissionIds.isEmpty()) {
            for (Long permissionId : permissionIds) {
                SysRolePermission rolePermission = new SysRolePermission();
                rolePermission.setRoleId(roleId);
                rolePermission.setPermissionId(permissionId);
                rolePermissionMapper.insert(rolePermission);
            }
        }
    }
}
