package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("private_chat_relation")
public class PrivateChatRelation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sessionId;
    private Long user1Id;
    private Long user2Id;
    private LocalDateTime createTime;
}
