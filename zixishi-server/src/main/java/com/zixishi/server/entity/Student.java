package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("student")
public class Student {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String studentNo;
    private String password;
    private String name;
    private String avatarUrl;
    private Integer gender;
    private String major;
    private String grade;
    private String className;
    private String phone;
    private String email;
    private Integer status;
    private Integer violationCount;
    private LocalDateTime banStartTime;
    private LocalDateTime banEndTime;

    /**
     * 信用分，默认100分
     */
    private Integer creditScore;

    /**
     * 学习积分，用于游戏化机制
     */
    private Integer studyPoints;

    /**
     * 专属座位标识图标URL
     */
    private String specialSeatIcon;

    /**
     * 是否有专属座位标识：1-是，0-否
     */
    private Integer hasSpecialSeatMark;

    /**
     * 可延长预约时长（小时）
     */
    private Integer extendReservationHours;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
