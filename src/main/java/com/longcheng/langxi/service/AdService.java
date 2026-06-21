package com.longcheng.langxi.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.longcheng.langxi.model.entity.Ad;

import java.util.List;

public interface AdService extends IService<Ad> {
    List<Ad> listByPosition(String position);
    IPage<Ad> pageQuery(Integer page, Integer size, String keyword, String bannerType);
}
