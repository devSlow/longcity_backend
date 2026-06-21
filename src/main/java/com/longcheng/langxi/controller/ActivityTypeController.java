package com.longcheng.langxi.controller;

import com.longcheng.langxi.common.result.Result;
import com.longcheng.langxi.model.dto.ActivityTypeQueryDTO;
import com.longcheng.langxi.model.entity.DictActivityType;
import com.longcheng.langxi.service.DictActivityTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/activity-types")
@RequiredArgsConstructor
@Tag(name = "演出类型接口", description = "演出类型字典查询与管理接口")
public class ActivityTypeController {

    private final DictActivityTypeService dictActivityTypeService;

    @GetMapping
    @Operation(summary = "获取演出类型列表", description = "获取演出类型字典，支持分页与是否启用筛选")
    public Result<?> list(ActivityTypeQueryDTO dto,
                          @RequestParam(required = false) Boolean enabledOnly) {
        if (dto.getPage() != null) {
            return Result.success(dictActivityTypeService.pageQuery(dto));
        }
        if (Boolean.FALSE.equals(enabledOnly)) {
            return Result.success(dictActivityTypeService.list());
        }
        return Result.success(dictActivityTypeService.listEnabled());
    }

    @PostMapping
    @Operation(summary = "创建演出类型", description = "新增一条演出类型字典记录")
    public Result<DictActivityType> create(@RequestBody DictActivityType activityType) {
        dictActivityTypeService.save(activityType);
        return Result.success(activityType);
    }

    @PatchMapping("/{code}")
    @Operation(summary = "更新演出类型", description = "根据编码更新演出类型字典记录")
    public Result<DictActivityType> update(@PathVariable String code, @RequestBody DictActivityType activityType) {
        DictActivityType existing = dictActivityTypeService.getById(code);
        if (existing == null) {
            return Result.fail("演出类型不存在");
        }
        if (activityType.getName() != null) existing.setName(activityType.getName());
        if (activityType.getScope() != null) existing.setScope(activityType.getScope());
        if (activityType.getSortOrder() != null) existing.setSortOrder(activityType.getSortOrder());
        if (activityType.getEnabled() != null) existing.setEnabled(activityType.getEnabled());
        dictActivityTypeService.updateById(existing);
        return Result.success(existing);
    }

    @DeleteMapping("/{code}")
    @Operation(summary = "删除演出类型", description = "根据编码删除演出类型字典记录")
    public Result<Void> delete(@PathVariable String code) {
        dictActivityTypeService.removeById(code);
        return Result.success();
    }
}
