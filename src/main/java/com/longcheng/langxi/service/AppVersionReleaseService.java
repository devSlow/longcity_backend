package com.longcheng.langxi.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.longcheng.langxi.model.entity.AppVersionRelease;

public interface AppVersionReleaseService extends IService<AppVersionRelease> {
    IPage<AppVersionRelease> pageQuery(Integer page, Integer size, String platform);
    AppVersionRelease getLatestPublished(String platform);
}
