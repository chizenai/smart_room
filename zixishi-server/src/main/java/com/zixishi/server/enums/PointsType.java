package com.zixishi.server.enums;

import lombok.Getter;

@Getter
public enum PointsType {

    INCOME(1, "收入"),
    EXPENDITURE(2, "支出");

    private final Integer code;
    private final String description;

    PointsType(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static PointsType fromCode(Integer code) {
        for (PointsType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
