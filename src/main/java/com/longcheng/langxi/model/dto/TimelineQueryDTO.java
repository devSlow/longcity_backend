package com.longcheng.langxi.model.dto;

import lombok.Data;

@Data
public class TimelineQueryDTO {
    private Integer from;
    private Integer to;
    private Integer year;
    private Integer month;
    private String date;
}
