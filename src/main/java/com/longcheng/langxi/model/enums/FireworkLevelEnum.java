package com.longcheng.langxi.model.enums;

import com.baomidou.mybatisplus.annotation.IEnum;

public enum FireworkLevelEnum implements IEnum<String> {
    NO_FIREWORK("禁放区"),
    HAS_FIREWORK("有烟花"),
    LEVEL_5W("震撼5万+"),
    LEVEL_10W("夯到爆10万+");

    private final String label;

    FireworkLevelEnum(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String getValue() {
        return label;
    }

    public boolean isAdminOnly() {
        return this == LEVEL_10W;
    }

    public static FireworkLevelEnum fromLabel(String label) {
        for (FireworkLevelEnum e : values()) {
            if (e.label.equals(label)) return e;
        }
        return null;
    }
}
