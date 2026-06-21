package com.longcheng.langxi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.longcheng.langxi.model.entity.PostMedia;

import java.util.List;

public interface PostMediaService extends IService<PostMedia> {
    List<PostMedia> listByPostId(String postId);
}
