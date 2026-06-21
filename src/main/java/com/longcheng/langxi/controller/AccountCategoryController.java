package com.longcheng.langxi.controller;

import com.longcheng.langxi.common.result.Result;
import com.longcheng.langxi.model.entity.AccountCategory;
import com.longcheng.langxi.service.AccountCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/account-categories")
@RequiredArgsConstructor
@Tag(name = "账号分类接口", description = "账号分类字典公开查询接口")
public class AccountCategoryController {

    private final AccountCategoryService accountCategoryService;

    @GetMapping
    @Operation(summary = "获取账号分类列表", description = "获取账号分类字典，可按账号主体筛选")
    public Result<List<AccountCategory>> list(@RequestParam(required = false) String accountType) {
        if (accountType != null) {
            return Result.success(accountCategoryService.listByType(accountType));
        }
        return Result.success(accountCategoryService.listEnabled());
    }
}
