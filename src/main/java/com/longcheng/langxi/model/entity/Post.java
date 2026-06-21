package com.longcheng.langxi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("heritage_post")
public class Post {
    @TableId
    private String id;

    @TableField("team_id")
    private String accountId;
    private String teamName;
    private String accountType;
    private String category;
    private String title;
    private String activityType;
    private String activityTypeCode;
    @TableField("date")
    private LocalDate activityDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Boolean hasVenue;
    private String fireworkLevel;
    private String country;
    private String province;
    @TableField("city_county")
    private String city;
    @TableField(exist = false)
    private String county;
    private String town;
    private String addressDetail;
    private Double lat;
    private Double lng;
    @TableField("interactions_json")
    private String interactionTags;
    private String content;
    @TableField(exist = false)
    private String media;
    private String reviewStatus;
    private Boolean pinned;
    private Integer likeCount;
    private Integer shareCount;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
