package com.longcheng.langxi.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("post_media")
public class PostMedia {
    @TableId
    private String id;
    private String postId;
    private String mediaType;
    private String url;
    private String coverUrl;
    private Integer sortOrder;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
