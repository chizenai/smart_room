package com.zixishi.server.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zixishi.server.annotation.OperationLog;
import com.zixishi.server.annotation.RequiresPermission;
import com.zixishi.server.common.R;
import com.zixishi.server.context.UserContext;
import com.zixishi.server.dto.CreateAdminRequest;
import com.zixishi.server.dto.ResetPasswordRequest;
import com.zixishi.server.dto.UpdateAdminRequest;
import com.zixishi.server.entity.Admin;
import com.zixishi.server.entity.SysPermission;
import com.zixishi.server.entity.SysRole;
import com.zixishi.server.service.AdminService;
import com.zixishi.server.service.PermissionService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admins")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Resource
    private AdminService adminService;

    @Resource
    private PermissionService permissionService;

    @GetMapping("/current")
    public R<Map<String, Object>> getCurrentAdminInfo() {
        Long adminId = UserContext.getUserId();
        if (adminId == null) {
            return R.error("未登录");
        }

        Admin admin = adminService.getById(adminId);
        if (admin == null) {
            return R.error("管理员不存在");
        }

        List<SysRole> roles = permissionService.getUserRoles(adminId);
        List<String> permissions = permissionService.getUserPermissions(adminId);
        List<SysPermission> menus = permissionService.getUserMenus(adminId);

        Map<String, Object> result = new HashMap<>();
        result.put("admin", admin);
        result.put("roles", roles);
        result.put("permissions", permissions);
        result.put("menus", menus);

        return R.ok(result);
    }

    @GetMapping
    @RequiresPermission("admin:view")
    public R<Page<Admin>> listAdmins(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        Page<Admin> result = adminService.listAdmins(page, size, keyword);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    @RequiresPermission("admin:view")
    public R<Admin> getAdminDetail(@PathVariable Long id) {
        Admin admin = adminService.getAdminDetail(id);
        if (admin == null) {
            return R.error("管理员不存在");
        }
        return R.ok(admin);
    }

    @PostMapping
    @RequiresPermission("admin:add")
    @OperationLog(module = "账号管理", type = "新增", description = "新增管理员")
    public R<Admin> createAdmin(@RequestBody CreateAdminRequest request) {
        logger.info("Create admin request: username={}, name={}, roleCode={}", 
                request.getUsername(), request.getName(), request.getRoleCode());
        try {
            Admin admin = adminService.createAdmin(request);
            return R.ok(admin);
        } catch (Exception e) {
            logger.error("Create admin error: {}", e.getMessage(), e);
            return R.error("创建失败：" + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @RequiresPermission("admin:edit")
    @OperationLog(module = "账号管理", type = "修改", description = "修改管理员信息")
    public R<Admin> updateAdmin(@PathVariable Long id, @RequestBody UpdateAdminRequest request) {
        logger.info("Update admin request: id={}, name={}, roleCode={}, status={}",
                id, request.getName(), request.getRoleCode(), request.getStatus());
        try {
            Admin admin = adminService.updateAdmin(id, request);
            return R.ok(admin);
        } catch (Exception e) {
            logger.error("Update admin error: {}", e.getMessage(), e);
            return R.error("更新失败：" + e.getMessage());
        }
    }

    @PutMapping("/{id}/reset-password")
    @RequiresPermission("admin:reset-password")
    @OperationLog(module = "账号管理", type = "重置密码", description = "重置管理员密码")
    public R<Void> resetPassword(@PathVariable Long id, @RequestBody ResetPasswordRequest request) {
        logger.info("Reset password request: adminId={}", id);
        try {
            adminService.resetPassword(id, request.getNewPassword());
            return R.ok();
        } catch (Exception e) {
            logger.error("Reset password error: {}", e.getMessage(), e);
            return R.error("重置密码失败：" + e.getMessage());
        }
    }

    @PutMapping("/{id}/toggle-status")
    @RequiresPermission("admin:toggle-status")
    @OperationLog(module = "账号管理", type = "状态切换", description = "切换管理员状态")
    public R<Void> toggleStatus(@PathVariable Long id) {
        logger.info("Toggle admin status request: adminId={}", id);
        try {
            adminService.toggleStatus(id);
            return R.ok();
        } catch (Exception e) {
            logger.error("Toggle status error: {}", e.getMessage(), e);
            return R.error("操作失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("admin:delete")
    @OperationLog(module = "账号管理", type = "删除", description = "删除管理员")
    public R<Void> deleteAdmin(@PathVariable Long id) {
        logger.info("Delete admin request: adminId={}", id);
        try {
            Admin currentAdmin = adminService.getById(UserContext.getUserId());
            if (currentAdmin != null && currentAdmin.getId().equals(id)) {
                return R.error("不能删除自己的账号");
            }
            boolean removed = adminService.removeById(id);
            if (!removed) {
                return R.error("管理员不存在");
            }
            return R.ok();
        } catch (Exception e) {
            logger.error("Delete admin error: {}", e.getMessage(), e);
            return R.error("删除失败：" + e.getMessage());
        }
    }
}
