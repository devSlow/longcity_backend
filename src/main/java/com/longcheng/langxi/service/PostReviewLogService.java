package com.longcheng.langxi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.longcheng.langxi.model.entity.PostReviewLog;

import java.util.List;

public interface PostReviewLogService extends IService<PostReviewLog> {
    List<PostReviewLog> listByPostId(String postId);
}
