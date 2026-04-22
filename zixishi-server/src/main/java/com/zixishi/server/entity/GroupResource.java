package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("group_resource")
public class GroupResource {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long groupId;
    private Long studentId;
    private String resourceName;
    private String resourceType;
    private String resourceUrl;
    private Long resourceSize;
    private String description;
    private Integer downloadCount;
    private Integer isVisible;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
