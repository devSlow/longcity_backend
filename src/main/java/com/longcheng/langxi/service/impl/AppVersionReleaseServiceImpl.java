package com.longcheng.langxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longcheng.langxi.mapper.AppVersionReleaseMapper;
import com.longcheng.langxi.model.entity.AppVersionRelease;
import com.longcheng.langxi.service.AppVersionReleaseService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.util.List;

@Service
public class AppVersionReleaseServiceImpl extends ServiceImpl<AppVersionReleaseMapper, AppVersionRelease>
        implements AppVersionReleaseService {

    @Override
    public IPage<AppVersionRelease> pageQuery(Integer page, Integer size, String platform) {
        Page<AppVersionRelease> releasePage = new Page<>(page != null ? page : 1, size != null ? size : 10);
        LambdaQueryWrapper<AppVersionRelease> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(platform)) {
            wrapper.eq(AppVersionRelease::getPlatform, platform.trim().toLowerCase());
        }
        wrapper.orderByDesc(AppVersionRelease::getPublished)
                .orderByDesc(AppVersionRelease::getReleaseTime)
                .orderByDesc(AppVersionRelease::getUpdatedAt);
        return page(releasePage, wrapper);
    }

    @Override
    public AppVersionRelease getLatestPublished(String platform) {
        LambdaQueryWrapper<AppVersionRelease> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppVersionRelease::getPlatform, platform.trim().toLowerCase())
                .eq(AppVersionRelease::getPublished, true)
                .eq(AppVersionRelease::getEnabled, true);
        List<AppVersionRelease> releases = list(wrapper);
        return releases.stream()
                .max(Comparator
                        .comparing(AppVersionRelease::getVersionName, this::compareVersionNames)
                        .thenComparing(AppVersionRelease::getReleaseTime, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(AppVersionRelease::getUpdatedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .orElse(null);
    }

    private int compareVersionNames(String left, String right) {
        if (left == null && right == null) return 0;
        if (left == null) return -1;
        if (right == null) return 1;
        String[] leftParts = left.trim().split("\\.");
        String[] rightParts = right.trim().split("\\.");
        int maxLength = Math.max(leftParts.length, rightParts.length);
        for (int i = 0; i < maxLength; i++) {
            int leftValue = i < leftParts.length ? parseVersionPart(leftParts[i]) : 0;
            int rightValue = i < rightParts.length ? parseVersionPart(rightParts[i]) : 0;
            if (leftValue != rightValue) {
                return Integer.compare(leftValue, rightValue);
            }
        }
        return left.trim().compareTo(right.trim());
    }

    private int parseVersionPart(String value) {
        try {
            return Integer.parseInt(value.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
