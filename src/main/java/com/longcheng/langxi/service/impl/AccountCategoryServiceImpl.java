package com.longcheng.langxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longcheng.langxi.mapper.AccountCategoryMapper;
import com.longcheng.langxi.model.entity.AccountCategory;
import com.longcheng.langxi.service.AccountCategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountCategoryServiceImpl extends ServiceImpl<AccountCategoryMapper, AccountCategory>
        implements AccountCategoryService {

    @Override
    public List<AccountCategory> listByType(String accountType) {
        return list(new LambdaQueryWrapper<AccountCategory>()
                .eq(AccountCategory::getAccountType, accountType)
                .eq(AccountCategory::getEnabled, true)
                .orderByAsc(AccountCategory::getSortOrder));
    }

    @Override
    public List<AccountCategory> listEnabled() {
        return list(new LambdaQueryWrapper<AccountCategory>()
                .eq(AccountCategory::getEnabled, true)
                .orderByAsc(AccountCategory::getAccountType)
                .orderByAsc(AccountCategory::getSortOrder));
    }
}
