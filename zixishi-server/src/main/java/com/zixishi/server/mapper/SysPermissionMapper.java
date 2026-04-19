package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.SysPermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysPermissionMapper extends BaseMapper<SysPermission> {

    @Select("SELECT DISTINCT p.* FROM sys_permission p " +
            "INNER JOIN sys_role_permission rp ON p.id = rp.permission_id " +
            "INNER JOIN sys_admin_role ar ON rp.role_id = ar.role_id " +
            "WHERE ar.admin_id = #{adminId} AND p.status = 1 " +
            "ORDER BY p.sort_order ASC")
    List<SysPermission> selectPermissionsByAdminId(@Param("adminId") Long adminId);

    @Select("SELECT DISTINCT p.permission_code FROM sys_permission p " +
            "INNER JOIN sys_role_permission rp ON p.id = rp.permission_id " +
            "INNER JOIN sys_admin_role ar ON rp.role_id = ar.role_id " +
            "WHERE ar.admin_id = #{adminId} AND p.status = 1")
    List<String> selectPermissionCodesByAdminId(@Param("adminId") Long adminId);

    @Select("SELECT p.* FROM sys_permission p " +
            "WHERE p.resource_type = 'menu' AND p.status = 1 " +
            "ORDER BY p.sort_order ASC")
    List<SysPermission> selectAllMenus();

    @Select("SELECT DISTINCT p.* FROM sys_permission p " +
            "INNER JOIN sys_role_permission rp ON p.id = rp.permission_id " +
            "INNER JOIN sys_admin_role ar ON rp.role_id = ar.role_id " +
            "WHERE ar.admin_id = #{adminId} AND p.resource_type = 'menu' AND p.status = 1 " +
            "ORDER BY p.sort_order ASC")
    List<SysPermission> selectMenusByAdminId(@Param("adminId") Long adminId);
}
