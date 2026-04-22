package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("group_post")
public class GroupPost {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long groupId;
    private Long studentId;
    private String content;
    private String contentType;
    private String images;
    private Integer studyMinutes;
    private String studyContent;
    private Integer likeCount;
    private Integer commentCount;
    private Integer isVisible;
    private Integer isTop;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
