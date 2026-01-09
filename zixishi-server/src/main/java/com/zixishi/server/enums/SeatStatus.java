package com.zixishi.server.enums;

/**
 * 座位状态枚举
 */
public enum SeatStatus {

    /**
     * 可用
     */
    AVAILABLE(0, "可用"),

    /**
     * 已预约
     */
    RESERVED(1, "已预约"),

    /**
     * 使用中
     */
    IN_USE(2, "使用中"),

    /**
     * 维护中
     */
    MAINTENANCE(3, "维护中"),

    /**
     * 不可用
     */
    UNAVAILABLE(4, "不可用");

    private final Integer code;
    private final String description;

    SeatStatus(Integer code, String description) {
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
    public static SeatStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (SeatStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
