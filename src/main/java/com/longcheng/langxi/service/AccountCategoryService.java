package com.longcheng.langxi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.longcheng.langxi.model.entity.AccountCategory;

import java.util.List;

public interface AccountCategoryService extends IService<AccountCategory> {
    List<AccountCategory> listByType(String accountType);
    List<AccountCategory> listEnabled();
}
