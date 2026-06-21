package com.longcheng.langxi.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("app_version_release")
public class AppVersionRelease {
    @TableId
    private String id;
    private String platform;
    private String versionName;
    private String title;
    private String releaseNotes;
    private String downloadUrl;
    private String storeUrl;
    private Boolean forceUpdate;
    private String fileHash;
    private String fileHashType;
    private Boolean published;
    private Boolean enabled;
    private LocalDateTime releaseTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
