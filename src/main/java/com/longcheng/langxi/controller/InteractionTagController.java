package com.longcheng.langxi.controller;

import com.longcheng.langxi.common.result.Result;
import com.longcheng.langxi.model.entity.InteractionTag;
import com.longcheng.langxi.service.InteractionTagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/interaction-tags")
@RequiredArgsConstructor
@Tag(name = "互动标签接口", description = "非遗互动标签公开查询接口")
public class InteractionTagController {

    private final InteractionTagService interactionTagService;

    @GetMapping
    @Operation(summary = "获取互动标签列表", description = "获取互动标签字典，可按是否启用筛选")
    public Result<List<InteractionTag>> list(@RequestParam(required = false) Boolean enabledOnly) {
        if (Boolean.FALSE.equals(enabledOnly)) {
            return Result.success(interactionTagService.list());
        }
        return Result.success(interactionTagService.listEnabled());
    }
}
