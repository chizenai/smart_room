package com.zixishi.server.enums;

/**
 * 预约状态枚举
 */
public enum ReservationStatus {

    /**
     * 待签到/已预约
     */
    PENDING(0, "待签到"),

    /**
     * 已签到/使用中
     */
    CHECKED_IN(1, "已签到"),

    /**
     * 已结束/签退
     */
    FINISHED(2, "已结束"),

    /**
     * 用户取消
     */
    CANCELLED(3, "已取消"),

    /**
     * 违约/超时未签到
     */
    VIOLATION(4, "违约");

    private final Integer code;
    private final String description;

    ReservationStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据code获取枚举
     */
    public static ReservationStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ReservationStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
