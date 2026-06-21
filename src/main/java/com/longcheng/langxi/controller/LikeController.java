package com.longcheng.langxi.controller;

import com.longcheng.langxi.common.result.Result;
import com.longcheng.langxi.model.entity.LikeRecord;
import com.longcheng.langxi.service.LikeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/likes")
@RequiredArgsConstructor
@Tag(name = "点赞接口", description = "帖子点赞与点赞数统计接口")
public class LikeController {

    private final LikeService likeService;

    @PostMapping("/{postId}")
    @Operation(summary = "点赞或取消点赞", description = "根据设备 ID 对帖子进行点赞切换")
    public Result<Integer> toggle(@PathVariable String postId, @RequestParam String deviceId) {
        boolean liked = likeService.toggle(postId, deviceId);
        int count = likeService.countByPostId(postId);
        return Result.success(count);
    }

    @GetMapping("/{postId}/count")
    @Operation(summary = "获取点赞数", description = "获取指定帖子的当前点赞总数")
    public Result<Integer> count(@PathVariable String postId) {
        return Result.success(likeService.countByPostId(postId));
    }

    @GetMapping("/{postId}")
    @Operation(summary = "获取点赞状态", description = "根据设备 ID 获取指定帖子的点赞状态和点赞总数")
    public Result<Map<String, Object>> status(@PathVariable String postId,
                                              @RequestParam String deviceId) {
        Map<String, Object> data = new HashMap<>();
        data.put("liked", likeService.isLiked(postId, deviceId));
        data.put("count", likeService.countByPostId(postId));
        return Result.success(data);
    }
}
