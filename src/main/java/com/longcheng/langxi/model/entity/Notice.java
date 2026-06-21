package com.longcheng.langxi.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("system_notice")
public class Notice {
    @TableId
    private String id;
    private String title;
    private String content;
    private String status;
    private Boolean enabled;
    private Integer sortOrder;
    private LocalDateTime publishedAt;
    private LocalDateTime offlineAt;
    private LocalDateTime deletedAt;
    private Boolean isUrgent;
    private String navAddress;
    private String navLabel;
    private String lng;
    private String lat;
    private Integer shareCount;
    private String publisher;
    private String imageUrlsJson;
    private String attachmentsJson;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
