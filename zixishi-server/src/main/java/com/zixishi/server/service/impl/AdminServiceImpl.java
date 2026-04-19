package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.dto.CreateAdminRequest;
import com.zixishi.server.dto.UpdateAdminRequest;
import com.zixishi.server.entity.Admin;
import com.zixishi.server.entity.SysAdminRole;
import com.zixishi.server.entity.SysRole;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.AdminMapper;
import com.zixishi.server.mapper.SysAdminRoleMapper;
import com.zixishi.server.mapper.SysRoleMapper;
import com.zixishi.server.service.AdminService;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {

    @Resource
    private PasswordEncoder passwordEncoder;

    @Resource
    private SysRoleMapper roleMapper;

    @Resource
    private SysAdminRoleMapper adminRoleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Admin createAdmin(CreateAdminRequest request) {
        Admin existingAdmin = lambdaQuery()
                .eq(Admin::getUsername, request.getUsername())
                .one();
        if (existingAdmin != null) {
            throw new BusinessException("用户名已存在");
        }

        SysRole role = null;
        if (StringUtils.hasText(request.getRoleCode())) {
            role = roleMapper.selectOne(
                    new LambdaQueryWrapper<SysRole>()
                            .eq(SysRole::getRoleCode, request.getRoleCode())
            );
            if (role == null) {
                throw new BusinessException("角色不存在");
            }
        }

        Admin admin = new Admin();
        admin.setUsername(request.getUsername());
        admin.setPassword(passwordEncoder.encode(request.getPassword()));
        admin.setName(request.getName());
        admin.setAvatarUrl(request.getAvatarUrl());
        admin.setRole(role != null ? role.getRoleCode() : "ADMIN");
        admin.setStatus(1);
        admin.setCreateTime(LocalDateTime.now());
        admin.setUpdateTime(LocalDateTime.now());

        save(admin);

        if (role != null) {
            SysAdminRole adminRole = new SysAdminRole();
            adminRole.setAdminId(admin.getId());
            adminRole.setRoleId(role.getId());
            adminRole.setCreateTime(LocalDateTime.now());
            adminRoleMapper.insert(adminRole);
        }

        return admin;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Admin updateAdmin(Long id, UpdateAdminRequest request) {
        Admin admin = getById(id);
        if (admin == null) {
            throw new BusinessException("管理员不存在");
        }

        if (request.getName() != null) {
            admin.setName(request.getName());
        }
        if (request.getAvatarUrl() != null) {
            admin.setAvatarUrl(request.getAvatarUrl());
        }
        if (request.getStatus() != null) {
            admin.setStatus(request.getStatus());
        }

        if (StringUtils.hasText(request.getRoleCode())) {
            SysRole role = roleMapper.selectOne(
                    new LambdaQueryWrapper<SysRole>()
                            .eq(SysRole::getRoleCode, request.getRoleCode())
            );
            if (role == null) {
                throw new BusinessException("角色不存在");
            }
            admin.setRole(role.getRoleCode());

            adminRoleMapper.delete(
                    new LambdaQueryWrapper<SysAdminRole>()
                            .eq(SysAdminRole::getAdminId, id)
            );

            SysAdminRole adminRole = new SysAdminRole();
            adminRole.setAdminId(id);
            adminRole.setRoleId(role.getId());
            adminRole.setCreateTime(LocalDateTime.now());
            adminRoleMapper.insert(adminRole);
        }

        admin.setUpdateTime(LocalDateTime.now());
        updateById(admin);

        return admin;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id, String newPassword) {
        Admin admin = getById(id);
        if (admin == null) {
            throw new BusinessException("管理员不存在");
        }

        admin.setPassword(passwordEncoder.encode(newPassword));
        admin.setUpdateTime(LocalDateTime.now());
        updateById(admin);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long id) {
        Admin admin = getById(id);
        if (admin == null) {
            throw new BusinessException("管理员不存在");
        }

        admin.setStatus(admin.getStatus() == 1 ? 0 : 1);
        admin.setUpdateTime(LocalDateTime.now());
        updateById(admin);
    }

    @Override
    public Page<Admin> listAdmins(int page, int size, String keyword) {
        Page<Admin> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.like(Admin::getUsername, keyword)
                    .or()
                    .like(Admin::getName, keyword);
        }

        wrapper.orderByDesc(Admin::getCreateTime);
        return page(pageParam, wrapper);
    }

    @Override
    public Admin getAdminDetail(Long id) {
        return getById(id);
    }
}
