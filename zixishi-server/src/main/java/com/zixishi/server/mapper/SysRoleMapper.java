package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

    @Select("SELECT r.* FROM sys_role r " +
            "INNER JOIN sys_admin_role ar ON r.id = ar.role_id " +
            "WHERE ar.admin_id = #{adminId} AND r.status = 1")
    List<SysRole> selectRolesByAdminId(@Param("adminId") Long adminId);
}
