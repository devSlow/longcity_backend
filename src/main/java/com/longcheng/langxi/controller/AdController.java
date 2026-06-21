package com.longcheng.langxi.controller;

import com.longcheng.langxi.common.result.Result;
import com.longcheng.langxi.model.entity.Ad;
import com.longcheng.langxi.service.AdService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/ads", "/banners"})
@RequiredArgsConstructor
@Tag(name = "轮播图接口", description = "App 端公开轮播图接口")
public class AdController {

    private final AdService adService;

    @GetMapping
    @Operation(summary = "获取轮播图列表", description = "按展示位置返回启用中的轮播图")
    public Result<List<Ad>> list(@RequestParam String position) {
        return Result.success(adService.listByPosition(position));
    }
}
