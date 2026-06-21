package com.longcheng.langxi.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("heritage_team")
public class Account {
    @TableId
    private String id;
    private String name;
    private String accountType;
    private String category;
    private String slogan;
    private String customInfo;
    private String description;
    private String avatar;
    private String coverImage;
    private Boolean isRitualEnabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
