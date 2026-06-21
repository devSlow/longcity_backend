package com.longcheng.langxi.model.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
public class PostCreateDTO {
    @NotBlank
    private String accountId;
    @NotBlank
    private String title;
    private String category;
    @NotBlank
    private String activityType;
    private String activityTypeCode;
    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate activityDate;
    @NotNull
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime startTime;
    @NotNull
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime endTime;
    private Boolean hasVenue;
    private String fireworkLevel;
    private String country;
    private String province;
    private String city;
    private String county;
    private String town;
    private String addressDetail;
    private Double lat;
    private Double lng;
    private List<String> interactionTags;
    private String content;
    private List<String> media;
    private String attachmentsJson;
}
