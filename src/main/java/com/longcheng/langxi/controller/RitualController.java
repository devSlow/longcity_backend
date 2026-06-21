package com.longcheng.langxi.controller;

import com.longcheng.langxi.common.result.Result;
import com.longcheng.langxi.model.dto.PostCreateDTO;
import com.longcheng.langxi.model.entity.Post;
import com.longcheng.langxi.service.RitualService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/rituals")
@RequiredArgsConstructor
@Tag(name = "仪式接口", description = "点光请神、圆灯送神相关接口")
public class RitualController {

    private final RitualService ritualService;

    @GetMapping
    @Operation(summary = "获取仪式列表", description = "根据仪式类型获取已审核通过的仪式帖子")
    public Result<List<Post>> list(@RequestParam String type) {
        return Result.success(ritualService.listRituals(type));
    }

    @PostMapping
    @Operation(summary = "创建仪式帖子", description = "创建点光请神或圆灯送神仪式帖子")
    public Result<Post> create(@Valid @RequestBody PostCreateDTO dto) {
        try {
            return Result.success(ritualService.createRitual(dto));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }
}
