package com.longcheng.langxi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.longcheng.langxi.model.entity.LikeRecord;

public interface LikeService extends IService<LikeRecord> {
    boolean toggle(String postId, String deviceId);
    int countByPostId(String postId);
    boolean isLiked(String postId, String deviceId);
}
