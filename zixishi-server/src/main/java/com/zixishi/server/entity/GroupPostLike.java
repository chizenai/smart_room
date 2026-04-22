package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("group_post_like")
public class GroupPostLike {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long postId;
    private Long studentId;
    private LocalDateTime createTime;
}
