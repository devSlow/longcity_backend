package com.longcheng.langxi.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FileUploadVO {
    private String bucket;
    private String objectName;
    private String url;
    private String contentType;
    private long size;
    private String sha256;
}
