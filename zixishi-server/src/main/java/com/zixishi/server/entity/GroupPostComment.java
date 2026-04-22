package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("group_post_comment")
public class GroupPostComment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long postId;
    private Long studentId;
    private Long parentId;
    private Long replyToId;
    private String content;
    private Integer likeCount;
    private Integer isVisible;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
