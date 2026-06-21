package com.longcheng.langxi.controller;

import com.longcheng.langxi.common.result.Result;
import com.longcheng.langxi.model.entity.Notice;
import com.longcheng.langxi.service.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/notices")
@RequiredArgsConstructor
@Tag(name = "公告接口", description = "App 端公开公告列表接口")
public class NoticeController {

    private final NoticeService noticeService;

    @GetMapping
    @Operation(summary = "获取公告列表", description = "返回 App 端可见的已发布公告列表")
    public Result<?> list(@RequestParam(required = false) Integer page,
                          @RequestParam(required = false) Integer size) {
        return Result.success(noticeService.publicPageQuery(page, size));
    }

    @PostMapping("/{id}/share")
    @Operation(summary = "增加公告分享数", description = "分享成功后把公告分享数加一")
    public Result<Notice> share(@PathVariable String id) {
        try {
            return Result.success(noticeService.incrementShare(id));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }
}
