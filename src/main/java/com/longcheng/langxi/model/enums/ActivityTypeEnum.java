package com.longcheng.langxi.model.enums;

import com.baomidou.mybatisplus.annotation.IEnum;

public enum ActivityTypeEnum implements IEnum<String> {
    出灯安排,
    爱心公益,
    点光请神,
    圆灯送神;

    @Override
    public String getValue() {
        return name();
    }
}
