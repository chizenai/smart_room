package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("announcement")
public class Announcement {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;
    private String content;
    private Integer type;
    private Integer target;
    private Integer status;
    private LocalDateTime publishTime;
    private LocalDateTime expireTime;
    private Long creatorAdminId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
