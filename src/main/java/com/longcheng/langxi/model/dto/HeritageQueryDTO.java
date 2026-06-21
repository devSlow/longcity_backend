package com.longcheng.langxi.model.dto;

import lombok.Data;

@Data
public class HeritageQueryDTO {
    private String scope;
    private Integer year;
    private Integer month;
    private String date;
    private String accountType;
    private String activityType;
    private String activityTypeCode;
    private Boolean hasVenue;
    private String fireworkLevel;
}
