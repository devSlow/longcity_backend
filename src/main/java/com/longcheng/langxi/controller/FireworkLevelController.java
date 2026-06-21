package com.longcheng.langxi.controller;

import com.longcheng.langxi.common.result.Result;
import com.longcheng.langxi.model.entity.FireworkLevel;
import com.longcheng.langxi.service.FireworkLevelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/firework-levels")
@RequiredArgsConstructor
@Tag(name = "烟花等级接口", description = "烟花等级字典公开查询接口")
public class FireworkLevelController {

    private final FireworkLevelService fireworkLevelService;

    @GetMapping
    @Operation(summary = "获取烟花等级列表", description = "获取烟花等级字典，可按是否启用筛选")
    public Result<List<FireworkLevel>> list(@RequestParam(required = false) Boolean enabledOnly) {
        if (Boolean.FALSE.equals(enabledOnly)) {
            return Result.success(fireworkLevelService.list());
        }
        return Result.success(fireworkLevelService.listEnabled());
    }
}
