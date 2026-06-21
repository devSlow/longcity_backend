package com.longcheng.langxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longcheng.langxi.mapper.NoticeMapper;
import com.longcheng.langxi.model.entity.Notice;
import com.longcheng.langxi.service.NoticeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {

    @Override
    public IPage<Notice> pageQuery(Integer page, Integer size, String status) {
        Page<Notice> noticePage = new Page<>(page != null ? page : 1, size != null ? size : 10);
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNull(Notice::getDeletedAt);
        if (StringUtils.hasText(status)) {
            wrapper.eq(Notice::getStatus, status);
        }
        wrapper.orderByDesc(Notice::getSortOrder).orderByDesc(Notice::getPublishedAt);
        return page(noticePage, wrapper);
    }

    @Override
    public IPage<Notice> publicPageQuery(Integer page, Integer size) {
        Page<Notice> noticePage = new Page<>(page != null ? page : 1, size != null ? size : 10);
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNull(Notice::getDeletedAt)
                .eq(Notice::getEnabled, true)
                .eq(Notice::getStatus, "published")
                .orderByDesc(Notice::getSortOrder)
                .orderByDesc(Notice::getPublishedAt);
        return page(noticePage, wrapper);
    }

    @Override
    public Notice incrementShare(String id) {
        Notice notice = getById(id);
        if (notice == null) {
            throw new IllegalArgumentException("公告不存在");
        }
        LambdaUpdateWrapper<Notice> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Notice::getId, id)
                .setSql("share_count = COALESCE(share_count, 0) + 1");
        update(updateWrapper);
        return getById(id);
    }

    @Override
    public void publish(String id) {
        lambdaUpdate()
                .eq(Notice::getId, id)
                .set(Notice::getStatus, "published")
                .set(Notice::getPublishedAt, LocalDateTime.now())
                .set(Notice::getOfflineAt, null)
                .set(Notice::getDeletedAt, null)
                .update();
    }

    @Override
    public void offline(String id) {
        lambdaUpdate()
                .eq(Notice::getId, id)
                .set(Notice::getStatus, "offline")
                .set(Notice::getOfflineAt, LocalDateTime.now())
                .update();
    }
}
