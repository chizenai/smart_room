package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("group_announcement_read")
public class GroupAnnouncementRead {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long announcementId;
    private Long studentId;
    private LocalDateTime readTime;
    private LocalDateTime createTime;
}
