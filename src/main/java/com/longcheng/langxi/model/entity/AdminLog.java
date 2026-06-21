package com.longcheng.langxi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("admin_operation_log")
public class AdminLog {
    @TableId
    private String id;
    @TableField("operator_id")
    private String adminId;
    private String operatorRole;
    private String operatorName;
    private String action;
    private String ipAddress;
    private LocalDateTime createdAt;
}
