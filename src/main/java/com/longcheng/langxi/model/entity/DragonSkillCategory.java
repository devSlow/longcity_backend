package com.longcheng.langxi.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("dragon_skill_category")
public class DragonSkillCategory {
    @TableId
    private String id;
    private String name;
    private String subtitle;
    private String icon;
    private Boolean showOnHome;
    private Boolean selectable;
    private String targetType;
    private String targetValue;
    private Integer sortOrder;
    private Boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
