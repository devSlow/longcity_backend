package com.longcheng.langxi.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.longcheng.langxi.model.dto.AccountQueryDTO;
import com.longcheng.langxi.model.entity.Account;

import java.util.List;

public interface AccountService extends IService<Account> {
    List<Account> listByType(String accountType);
    List<Account> listByFilters(String accountType, String category, String keyword);
    IPage<Account> pageQuery(AccountQueryDTO dto);
    void updateCategory(String id, String category);
}
