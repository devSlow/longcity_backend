package com.longcheng.langxi.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.longcheng.langxi.model.entity.Notice;

public interface NoticeService extends IService<Notice> {
    IPage<Notice> pageQuery(Integer page, Integer size, String status);
    IPage<Notice> publicPageQuery(Integer page, Integer size);
    Notice incrementShare(String id);
    void publish(String id);
    void offline(String id);
}
