package com.longcheng.langxi.controller;

import com.longcheng.langxi.common.result.Result;
import com.longcheng.langxi.model.dto.HeritageQueryDTO;
import com.longcheng.langxi.model.entity.DictActivityType;
import com.longcheng.langxi.model.entity.Post;
import com.longcheng.langxi.model.vo.Heritage365ResponseVO;
import com.longcheng.langxi.service.DictActivityTypeService;
import com.longcheng.langxi.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/heritage365")
@RequiredArgsConstructor
@Tag(name = "非遗365接口", description = "App 首页与 365 非遗聚合内容接口")
public class Heritage365Controller {

    private final PostService postService;
    private final DictActivityTypeService dictActivityTypeService;

    @GetMapping
    @Operation(summary = "获取非遗365内容", description = "按日、月、年及筛选条件获取非遗 365 展示内容")
    public Result<Heritage365ResponseVO> list(HeritageQueryDTO dto) {
        List<Post> posts;
        if ("day".equals(dto.getScope()) || "today".equals(dto.getScope())) {
            LocalDate date = dto.getDate() != null
                    ? LocalDate.parse(dto.getDate())
                    : LocalDate.now();
            posts = postService.listApprovedByDate(date);
        } else if ("month".equals(dto.getScope())) {
            posts = postService.listApprovedByMonth(
                    dto.getYear() != null ? dto.getYear() : LocalDate.now().getYear(),
                    dto.getMonth() != null ? dto.getMonth() : LocalDate.now().getMonthValue());
        } else {
            posts = postService.listApprovedByYear(
                    dto.getYear() != null ? dto.getYear() : LocalDate.now().getYear());
        }

        if (dto.getAccountType() != null && !"全部".equals(dto.getAccountType())) {
            String accountType = normalizeAccountType(dto.getAccountType());
            posts.removeIf(p -> !accountType.equals(p.getAccountType()));
        }
        if (dto.getActivityType() != null) {
            posts.removeIf(p -> !dto.getActivityType().equals(p.getActivityType()));
        }
        if (dto.getActivityTypeCode() != null) {
            posts.removeIf(p -> !dto.getActivityTypeCode().equals(p.getActivityTypeCode()));
        }
        if (dto.getHasVenue() != null) {
            posts.removeIf(p -> !dto.getHasVenue().equals(p.getHasVenue()));
        }
        if (dto.getFireworkLevel() != null) {
            posts.removeIf(p -> !dto.getFireworkLevel().equals(p.getFireworkLevel()));
        }
        List<DictActivityType> activityTypes = dictActivityTypeService.listEnabled();
        return Result.success(new Heritage365ResponseVO(posts, activityTypes));
    }

    private String normalizeAccountType(String accountType) {
        if ("dragon".equals(accountType)) {
            return "龙灯";
        }
        if ("horse".equals(accountType)) {
            return "马灯";
        }
        if ("lion_boat".equals(accountType)) {
            return "狮船";
        }
        if ("opera".equals(accountType)) {
            return "戏曲";
        }
        return accountType;
    }
}
