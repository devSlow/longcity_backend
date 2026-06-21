package com.longcheng.langxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longcheng.langxi.mapper.AdMapper;
import com.longcheng.langxi.model.entity.Ad;
import com.longcheng.langxi.service.AdService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class AdServiceImpl extends ServiceImpl<AdMapper, Ad> implements AdService {

    @Override
    public List<Ad> listByPosition(String position) {
        return list(new LambdaQueryWrapper<Ad>()
                .eq(Ad::getEnabled, true)
                .like(Ad::getPositions, "\"" + position + "\"")
                .orderByDesc(Ad::getCreatedAt));
    }

    @Override
    public IPage<Ad> pageQuery(Integer page, Integer size, String keyword, String bannerType) {
        Page<Ad> pageParam = new Page<>(page != null ? page : 1, size != null ? size : 10);
        LambdaQueryWrapper<Ad> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(bannerType)) {
            wrapper.eq(Ad::getBannerType, bannerType.trim());
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Ad::getTitle, keyword)
                    .or().like(Ad::getSubtitle, keyword)
                    .or().like(Ad::getLinkUrl, keyword));
        }
        wrapper.orderByDesc(Ad::getCreatedAt);
        return page(pageParam, wrapper);
    }
}
