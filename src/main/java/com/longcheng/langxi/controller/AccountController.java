package com.longcheng.langxi.controller;

import com.longcheng.langxi.common.result.Result;
import com.longcheng.langxi.model.entity.Account;
import com.longcheng.langxi.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
@Tag(name = "队伍接口", description = "App 端队伍列表与详情接口")
public class AccountController {

    private final AccountService accountService;

    @GetMapping
    @Operation(summary = "获取队伍列表", description = "支持按账号类型筛选队伍")
    public Result<List<Account>> list(@RequestParam(required = false) String type,
                                      @RequestParam(required = false) String category,
                                      @RequestParam(required = false) String keyword) {
        return Result.success(accountService.listByFilters(type, category, keyword));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取队伍详情", description = "根据队伍 ID 获取队伍详细信息")
    public Result<Account> get(@PathVariable String id) {
        Account account = accountService.getById(id);
        if (account == null) {
            return Result.fail("账号不存在");
        }
        return Result.success(account);
    }
}
