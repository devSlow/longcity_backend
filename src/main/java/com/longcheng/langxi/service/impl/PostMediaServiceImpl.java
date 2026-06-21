package com.longcheng.langxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longcheng.langxi.mapper.PostMediaMapper;
import com.longcheng.langxi.model.entity.PostMedia;
import com.longcheng.langxi.service.PostMediaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostMediaServiceImpl extends ServiceImpl<PostMediaMapper, PostMedia>
        implements PostMediaService {

    @Override
    public List<PostMedia> listByPostId(String postId) {
        return list(new LambdaQueryWrapper<PostMedia>()
                .eq(PostMedia::getPostId, postId)
                .orderByAsc(PostMedia::getSortOrder));
    }
}
