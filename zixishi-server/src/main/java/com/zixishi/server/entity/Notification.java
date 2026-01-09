package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("notification")
public class Notification {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long studentId;
    
    private String title;
    
    private String content;
    
    /**
     * 消息类型：0-系统通知，1-座位通知，2-预约通知
     */
    private Integer type;
    
    /**
     * 关联ID（如座位ID、预约ID）
     */
    private Long relatedId;
    
    /**
     * 是否已读：0-未读，1-已读
     */
    private Integer isRead;
    
    private LocalDateTime createTime;
    
    private LocalDateTime readTime;
}
