package com.longcheng.langxi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.longcheng.langxi.common.result.Result;
import com.longcheng.langxi.model.entity.DragonSkillCategory;
import com.longcheng.langxi.service.DragonSkillCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/dragon-skill-categories")
@RequiredArgsConstructor
@Tag(name = "技艺分类接口", description = "App 端技艺分类公开查询接口")
public class DragonSkillCategoryController {

    private final DragonSkillCategoryService dragonSkillCategoryService;

    @GetMapping
    @Operation(summary = "获取技艺分类列表", description = "默认只返回启用分类，可按首页展示标记筛选")
    public Result<List<DragonSkillCategory>> list(@RequestParam(required = false) Boolean showOnHome) {
        LambdaQueryWrapper<DragonSkillCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DragonSkillCategory::getEnabled, true);
        if (showOnHome != null) {
            wrapper.eq(DragonSkillCategory::getShowOnHome, showOnHome);
        }
        wrapper.orderByAsc(DragonSkillCategory::getSortOrder);
        return Result.success(dragonSkillCategoryService.list(wrapper));
    }
}
