package com.longcheng.langxi.model.dto;

import lombok.Data;

@Data
public class ActivityTypeQueryDTO {
    private String keyword;
    private Integer page;
    private Integer size;
}
