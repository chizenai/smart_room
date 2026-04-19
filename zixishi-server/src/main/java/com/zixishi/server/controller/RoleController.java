package com.zixishi.server.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zixishi.server.annotation.OperationLog;
import com.zixishi.server.annotation.RequiresPermission;
import com.zixishi.server.common.R;
import com.zixishi.server.dto.CreateRoleRequest;
import com.zixishi.server.dto.UpdateRoleRequest;
import com.zixishi.server.entity.SysRole;
import com.zixishi.server.service.PermissionService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private static final Logger logger = LoggerFactory.getLogger(RoleController.class);

    @Resource
    private PermissionService permissionService;

    @GetMapping
    @RequiresPermission("role:view")
    public R<Page<SysRole>> listRoles(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        Page<SysRole> result = permissionService.listRoles(page, size, keyword);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    @RequiresPermission("role:view")
    public R<SysRole> getRoleDetail(@PathVariable Long id) {
        SysRole role = permissionService.getRoleById(id);
        if (role == null) {
            return R.error("角色不存在");
        }
        return R.ok(role);
    }

    @PostMapping
    @RequiresPermission("role:add")
    @OperationLog(module = "角色管理", type = "新增", description = "新增角色")
    public R<SysRole> createRole(@RequestBody CreateRoleRequest request) {
        logger.info("Create role request: roleName={}, roleCode={}", 
                request.getRoleName(), request.getRoleCode());
        try {
            SysRole role = permissionService.createRole(request);
            return R.ok(role);
        } catch (Exception e) {
            logger.error("Create role error: {}", e.getMessage(), e);
            return R.error("创建失败：" + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @RequiresPermission("role:edit")
    @OperationLog(module = "角色管理", type = "修改", description = "修改角色信息")
    public R<SysRole> updateRole(@PathVariable Long id, @RequestBody UpdateRoleRequest request) {
        logger.info("Update role request: id={}", id);
        try {
            SysRole role = permissionService.updateRole(id, request);
            return R.ok(role);
        } catch (Exception e) {
            logger.error("Update role error: {}", e.getMessage(), e);
            return R.error("更新失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("role:delete")
    @OperationLog(module = "角色管理", type = "删除", description = "删除角色")
    public R<Void> deleteRole(@PathVariable Long id) {
        logger.info("Delete role request: id={}", id);
        try {
            permissionService.deleteRole(id);
            return R.ok();
        } catch (Exception e) {
            logger.error("Delete role error: {}", e.getMessage(), e);
            return R.error("删除失败：" + e.getMessage());
        }
    }

    @PutMapping("/{id}/toggle-status")
    @RequiresPermission("role:edit")
    @OperationLog(module = "角色管理", type = "状态切换", description = "切换角色状态")
    public R<Void> toggleRoleStatus(@PathVariable Long id) {
        logger.info("Toggle role status request: id={}", id);
        try {
            permissionService.toggleRoleStatus(id);
            return R.ok();
        } catch (Exception e) {
            logger.error("Toggle role status error: {}", e.getMessage(), e);
            return R.error("操作失败：" + e.getMessage());
        }
    }

    @GetMapping("/permissions/tree")
    @RequiresPermission("permission:view")
    public R<List<Map<String, Object>>> getPermissionTree() {
        List<Map<String, Object>> tree = permissionService.getPermissionTree();
        return R.ok(tree);
    }

    @GetMapping("/{roleId}/permissions")
    @RequiresPermission("role:permission-view")
    public R<List<Long>> getRolePermissions(@PathVariable Long roleId) {
        List<Long> permissionIds = permissionService.getRolePermissionIds(roleId);
        return R.ok(permissionIds);
    }

    @PutMapping("/{roleId}/permissions")
    @RequiresPermission("role:permission-edit")
    @OperationLog(module = "权限分配", type = "修改", description = "分配角色权限")
    public R<Void> assignPermissions(@PathVariable Long roleId, @RequestBody List<Long> permissionIds) {
        logger.info("Assign permissions to role: roleId={}, permissionIds={}", roleId, permissionIds);
        try {
            permissionService.assignPermissionsToRole(roleId, permissionIds);
            return R.ok();
        } catch (Exception e) {
            logger.error("Assign permissions error: {}", e.getMessage(), e);
            return R.error("分配权限失败：" + e.getMessage());
        }
    }
}
