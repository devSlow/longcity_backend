package com.longcheng.langxi.service;

import com.longcheng.langxi.model.vo.FileUploadVO;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    FileUploadVO upload(MultipartFile file, String bizType);
}
