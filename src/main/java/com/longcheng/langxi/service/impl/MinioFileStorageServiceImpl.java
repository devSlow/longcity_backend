package com.longcheng.langxi.service.impl;

import com.longcheng.langxi.config.MinioProperties;
import com.longcheng.langxi.model.vo.FileUploadVO;
import com.longcheng.langxi.service.FileStorageService;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MinioFileStorageServiceImpl implements FileStorageService {

    private final MinioClient minioClient;
    private final MinioProperties properties;

    @Override
    public FileUploadVO upload(MultipartFile file, String bizType) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        try {
            ensureBucket();
            String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
            String objectName = buildObjectName(file.getOriginalFilename(), bizType, contentType);
            byte[] bytes = file.getBytes();
            String sha256 = sha256Hex(bytes);
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(objectName)
                    .stream(new ByteArrayInputStream(bytes), bytes.length, -1)
                    .contentType(contentType)
                    .build());
            String url = joinUrl(properties.getEndpoint(), properties.getBucket(), objectName);
            return new FileUploadVO(properties.getBucket(), objectName, url, contentType, file.getSize(), sha256);
        } catch (Exception e) {
            throw new RuntimeException("文件上传失败", e);
        }
    }

    private void ensureBucket() throws Exception {
        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder()
                .bucket(properties.getBucket())
                .build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder()
                    .bucket(properties.getBucket())
                    .build());
        }
    }

    private String buildObjectName(String originalFilename, String bizType, String contentType) {
        String safeBizType = normalizeBizType(bizType);
        String mediaType = resolveMediaType(contentType, originalFilename);
        String suffix = getSuffix(originalFilename);
        LocalDate now = LocalDate.now();
        return safeBizType + "/" + mediaType + "/" + now.getYear() + "/"
                + String.format("%02d", now.getMonthValue()) + "/" + String.format("%02d", now.getDayOfMonth()) + "/"
                + UUID.randomUUID().toString().replace("-", "") + suffix;
    }

    private String normalizeBizType(String bizType) {
        if (bizType == null || bizType.trim().isEmpty()) {
            return "common";
        }
        String value = bizType.trim().toLowerCase();
        if (value.startsWith("post")) {
            return "post";
        }
        if (value.startsWith("notice")) {
            return "notice";
        }
        if (value.startsWith("team") || value.startsWith("account")) {
            return "team";
        }
        return sanitize(value);
    }

    private String resolveMediaType(String contentType, String filename) {
        String type = contentType != null ? contentType.toLowerCase() : "";
        if (type.startsWith("image/")) {
            return "images";
        }
        if (type.startsWith("video/")) {
            return "videos";
        }
        String suffix = getSuffix(filename);
        if (isImageSuffix(suffix)) {
            return "images";
        }
        if (isVideoSuffix(suffix)) {
            return "videos";
        }
        return "attachments";
    }

    private boolean isImageSuffix(String suffix) {
        return ".jpg".equals(suffix) || ".jpeg".equals(suffix) || ".png".equals(suffix)
                || ".gif".equals(suffix) || ".webp".equals(suffix) || ".bmp".equals(suffix);
    }

    private boolean isVideoSuffix(String suffix) {
        return ".mp4".equals(suffix) || ".mov".equals(suffix) || ".avi".equals(suffix)
                || ".m4v".equals(suffix) || ".webm".equals(suffix) || ".mkv".equals(suffix);
    }

    private String sanitize(String value) {
        return value.replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    private String getSuffix(String filename) {
        if (filename == null) {
            return "";
        }
        int index = filename.lastIndexOf('.');
        if (index < 0 || index == filename.length() - 1) {
            return "";
        }
        String suffix = filename.substring(index).toLowerCase();
        return suffix.length() <= 20 ? suffix : "";
    }

    private String joinUrl(String endpoint, String bucket, String objectName) {
        String base = endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length() - 1) : endpoint;
        return base + "/" + bucket + "/" + objectName;
    }

    private String sha256Hex(byte[] bytes) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(bytes);
        StringBuilder builder = new StringBuilder(hash.length * 2);
        for (byte item : hash) {
            builder.append(String.format("%02x", item));
        }
        return builder.toString();
    }
}
