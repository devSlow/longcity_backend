package com.longcheng.langxi.controller;

import com.longcheng.langxi.common.result.Result;
import com.longcheng.langxi.constants.AppConstants;
import com.longcheng.langxi.model.entity.Post;
import com.longcheng.langxi.service.TimelineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/timeline")
@RequiredArgsConstructor
@Tag(name = "时间轴接口", description = "时间轴年份、月份、日期与对应帖子接口")
public class TimelineController {

    private final TimelineService timelineService;

    @GetMapping("/years")
    @Operation(summary = "获取年份列表", description = "获取时间轴可选年份及统计信息")
    public Result<List<Map<String, Object>>> listYears(
            @RequestParam(defaultValue = "1420") int from,
            @RequestParam(defaultValue = "2035") int to) {
        return Result.success(timelineService.listYears(from, to));
    }

    @GetMapping("/months")
    @Operation(summary = "获取月份列表", description = "获取某一年份下的月份统计信息")
    public Result<List<Map<String, Object>>> listMonths(
            @RequestParam(defaultValue = "2026") int year) {
        return Result.success(timelineService.listMonths(year));
    }

    @GetMapping("/days")
    @Operation(summary = "获取日期列表", description = "获取某年某月下有演出的日期")
    public Result<List<LocalDate>> listDays(
            @RequestParam int year, @RequestParam int month) {
        return Result.success(timelineService.listDays(year, month));
    }

    @GetMapping("/date")
    @Operation(summary = "获取指定日期帖子", description = "获取指定日期下的帖子列表")
    public Result<List<Post>> listByDate(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        return Result.success(timelineService.listPostsByDate(date));
    }
}
