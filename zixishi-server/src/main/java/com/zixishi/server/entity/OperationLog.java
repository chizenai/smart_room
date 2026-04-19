package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("operation_log")
public class OperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long adminId;
    private String adminUsername;
    private String adminName;

    private String operationType;
    private String operationModule;
    private String operationDescription;

    private String requestMethod;
    private String requestUrl;
    private String requestParams;

    private Integer status;
    private String errorMessage;

    private String ipAddress;
    private String userAgent;

    private Long executeTime;
    private LocalDateTime createTime;
}
