package com.longcheng.langxi.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ad")
public class Ad {
    @TableId
    private String id;
    private String title;
    private String subtitle;
    private String imageUrl;
    private String linkUrl;
    private String positions;
    private String bannerType;
    private String targetType;
    private String targetValue;
    private Boolean enabled;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
