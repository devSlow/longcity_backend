package com.longcheng.langxi.controller;

import com.longcheng.langxi.common.result.Result;
import com.longcheng.langxi.model.dto.PostCreateDTO;
import com.longcheng.langxi.model.dto.PostQueryDTO;
import com.longcheng.langxi.model.entity.Post;
import com.longcheng.langxi.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
@Tag(name = "帖子接口", description = "帖子列表、详情与编辑接口")
public class PostController {

    private final PostService postService;

    @GetMapping
    @Operation(summary = "获取帖子列表", description = "支持按类型、日期、关键字等条件分页查询帖子")
    public Result<?> list(PostQueryDTO dto) {
        return Result.success(postService.pageQuery(dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取帖子详情", description = "根据帖子 ID 获取帖子详细信息")
    public Result<Post> get(@PathVariable String id) {
        Post post = postService.getById(id);
        if (post == null) {
            return Result.fail("帖子不存在");
        }
        return Result.success(post);
    }

    @PostMapping
    @Operation(summary = "创建帖子", description = "创建新的帖子内容")
    public Result<Post> create(@Valid @RequestBody PostCreateDTO dto) {
        return Result.success(postService.createPost(dto, false));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "编辑帖子", description = "根据帖子 ID 更新帖子内容")
    public Result<Post> update(@PathVariable String id, @RequestBody PostCreateDTO dto) {
        try {
            return Result.success(postService.updatePost(id, dto, false));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/{id}/share")
    @Operation(summary = "增加帖子分享数", description = "分享成功后把帖子分享数加一")
    public Result<Post> share(@PathVariable String id) {
        try {
            return Result.success(postService.incrementShare(id));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }
}
