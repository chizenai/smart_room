package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("group_announcement")
public class GroupAnnouncement {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long groupId;
    private Long creatorId;
    private String title;
    private String content;
    private String announcementType;
    private Integer isTop;
    private Integer topOrder;
    private Integer isPinned;
    private LocalDateTime expireTime;
    private Integer viewCount;
    private Integer isDeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
