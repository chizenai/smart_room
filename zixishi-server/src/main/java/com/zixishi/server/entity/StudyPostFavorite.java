package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("study_post_favorite")
public class StudyPostFavorite {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;
    private Long postId;
    private Long folderId;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
