package com.zixishi.server.enums;

import lombok.Getter;

@Getter
public enum ExchangeType {

    EXTEND_RESERVATION("extend_reservation", "延长预约时长", 50, "单次最多延长6小时"),
    SMALL_GIFT("small_gift", "小礼品", 100, "精美小礼品一份"),
    SPECIAL_SEAT_MARK("special_seat_mark", "专属座位标识", 200, "显示特殊图标"),
    REMOVE_VIOLATION("remove_violation", "免除一次违约记录", 500, "消除一条违约记录");

    private final String code;
    private final String name;
    private final Integer points;
    private final String description;

    ExchangeType(String code, String name, Integer points, String description) {
        this.code = code;
        this.name = name;
        this.points = points;
        this.description = description;
    }

    public static ExchangeType fromCode(String code) {
        for (ExchangeType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
