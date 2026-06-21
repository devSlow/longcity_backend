package com.longcheng.langxi.controller;

import com.longcheng.langxi.common.result.Result;
import com.longcheng.langxi.model.entity.AppVersionRelease;
import com.longcheng.langxi.service.AppVersionReleaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/app/version")
@RequiredArgsConstructor
@Tag(name = "App 版本接口", description = "App 端检查更新接口")
public class AppVersionController {

    private final AppVersionReleaseService appVersionReleaseService;

    @GetMapping("/latest")
    @Operation(summary = "获取最新版本信息")
    public Result<?> latest(@RequestParam String platform,
                            @RequestParam(required = false) String versionName) {
        if (!StringUtils.hasText(platform)) {
            return Result.fail("平台参数不能为空");
        }
        AppVersionRelease latest = appVersionReleaseService.getLatestPublished(platform);
        if (latest == null) {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("hasUpdate", false);
            return Result.success(data);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        boolean hasUpdate = !StringUtils.hasText(versionName)
                || compareVersionNames(latest.getVersionName(), versionName) > 0;
        boolean forceUpdate = hasUpdate && Boolean.TRUE.equals(latest.getForceUpdate());
        data.put("hasUpdate", hasUpdate);
        data.put("forceUpdate", forceUpdate);
        data.put("latest", latest);
        return Result.success(data);
    }

    private int compareVersionNames(String left, String right) {
        if (!StringUtils.hasText(left) && !StringUtils.hasText(right)) return 0;
        if (!StringUtils.hasText(left)) return -1;
        if (!StringUtils.hasText(right)) return 1;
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
