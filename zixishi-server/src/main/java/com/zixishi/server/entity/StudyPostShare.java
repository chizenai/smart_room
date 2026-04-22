package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("study_post_share")
public class StudyPostShare {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long originalPostId;
    private Long sharerId;
    private String shareContent;
    private LocalDateTime createTime;
}
