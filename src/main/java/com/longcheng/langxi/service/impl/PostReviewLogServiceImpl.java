package com.longcheng.langxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longcheng.langxi.mapper.PostReviewLogMapper;
import com.longcheng.langxi.model.entity.PostReviewLog;
import com.longcheng.langxi.service.PostReviewLogService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostReviewLogServiceImpl extends ServiceImpl<PostReviewLogMapper, PostReviewLog>
        implements PostReviewLogService {

    @Override
    public List<PostReviewLog> listByPostId(String postId) {
        return list(new LambdaQueryWrapper<PostReviewLog>()
                .eq(PostReviewLog::getPostId, postId)
                .orderByDesc(PostReviewLog::getCreatedAt));
    }
}
