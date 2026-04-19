package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.dto.CreateAdminRequest;
import com.zixishi.server.dto.UpdateAdminRequest;
import com.zixishi.server.entity.Admin;

public interface AdminService extends IService<Admin> {
    
    Admin createAdmin(CreateAdminRequest request);
    
    Admin updateAdmin(Long id, UpdateAdminRequest request);
    
    void resetPassword(Long id, String newPassword);
    
    void toggleStatus(Long id);
    
    Page<Admin> listAdmins(int page, int size, String keyword);
    
    Admin getAdminDetail(Long id);
}
