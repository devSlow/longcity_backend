package com.longcheng.langxi.model.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class PostQueryDTO {
    private String accountType;
    private String accountId;
    private String category;
    private String activityType;
    private String activityTypeCode;
    private LocalDate date;
    private Integer year;
    private Integer month;
    private String reviewStatus;
    private String keyword;
    private String tag;
    private String fireworkLevel;
    private Integer page;
    private Integer size;
}
