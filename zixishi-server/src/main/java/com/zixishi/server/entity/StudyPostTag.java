package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("study_post_tag")
public class StudyPostTag {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long postId;
    private Long tagId;
    private String tagName;
    private LocalDateTime createTime;
}
