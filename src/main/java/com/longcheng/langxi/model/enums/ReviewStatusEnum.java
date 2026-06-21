package com.longcheng.langxi.model.enums;

import com.baomidou.mybatisplus.annotation.IEnum;

public enum ReviewStatusEnum implements IEnum<String> {
    pending("pending", "待审核"),
    approved("approved", "已通过"),
    rejected("rejected", "已驳回"),
    takedown("offline", "已下架");

    private final String value;
    private final String label;

    ReviewStatusEnum(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String getValue() {
        return value;
    }
}
