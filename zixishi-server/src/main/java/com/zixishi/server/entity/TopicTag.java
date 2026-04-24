package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("topic_tag")
public class TopicTag {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String tagName;
    private String tagColor;
    private String description;
    private Integer useCount;
    private Integer postCount;
    private Integer isHot;
    private Integer sortOrder;
    private Integer isActive;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
