package com.longcheng.langxi.model.enums;

import com.baomidou.mybatisplus.annotation.IEnum;

public enum AccountTypeEnum implements IEnum<String> {
    dragon("龙灯"),
    horse("马灯"),
    lion_boat("狮船"),
    opera("戏曲");

    private final String label;

    AccountTypeEnum(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String getValue() {
        return name();
    }

    public static AccountTypeEnum fromLabel(String label) {
        for (AccountTypeEnum t : values()) {
            if (t.label.equals(label)) return t;
        }
        return null;
    }
}
