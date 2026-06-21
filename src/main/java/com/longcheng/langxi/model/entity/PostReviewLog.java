package com.longcheng.langxi.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("post_review_log")
public class PostReviewLog {
    @TableId
    private String id;
    private String postId;
    private String fromStatus;
    private String toStatus;
    private String reason;
    private String reviewerId;
    private String reviewerName;
    private LocalDateTime createdAt;
}
