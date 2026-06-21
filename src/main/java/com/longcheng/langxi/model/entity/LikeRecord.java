package com.longcheng.langxi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("post_like")
public class LikeRecord {
    @TableId
    private String id;
    private String postId;
    private String userId;
    private String deviceId;
    private String actorKey;
    @TableField(exist = false)
    private Boolean liked;
    private LocalDateTime createdAt;
}
