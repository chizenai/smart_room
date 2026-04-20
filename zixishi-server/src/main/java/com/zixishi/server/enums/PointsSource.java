package com.zixishi.server.enums;

import lombok.Getter;

@Getter
public enum PointsSource {

    DAILY_CHECKIN("daily_checkin", "每日签到", 5),
    RESERVATION_COMPLETE("reservation_complete", "完成预约", 10),
    CONTINUOUS_STUDY_7_DAYS("continuous_study_7_days", "连续学习7天", 50),
    INVITE_FRIEND("invite_friend", "邀请好友注册", 20),
    SEAT_REVIEW("seat_review", "填写座位评价", 5),
    GOAL_ACHIEVEMENT("goal_achievement", "学习目标达成", 15),
    WEEKLY_GOAL_COMPLETE("weekly_goal_complete", "周目标完成", 30),
    MONTHLY_GOAL_COMPLETE("monthly_goal_complete", "月目标完成", 50);

    private final String code;
    private final String description;
    private final Integer points;

    PointsSource(String code, String description, Integer points) {
        this.code = code;
        this.description = description;
        this.points = points;
    }

    public static PointsSource fromCode(String code) {
        for (PointsSource source : values()) {
            if (source.getCode().equals(code)) {
                return source;
            }
        }
        return null;
    }
}
