package com.longcheng.langxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longcheng.langxi.mapper.AccountMapper;
import com.longcheng.langxi.model.dto.AccountQueryDTO;
import com.longcheng.langxi.model.entity.Account;
import com.longcheng.langxi.service.AccountService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class AccountServiceImpl extends ServiceImpl<AccountMapper, Account> implements AccountService {

    @Override
    public List<Account> listByType(String accountType) {
        return list(new LambdaQueryWrapper<Account>()
                .eq(Account::getAccountType, normalizeAccountType(accountType)));
    }

    @Override
    public List<Account> listByFilters(String accountType, String category, String keyword) {
        LambdaQueryWrapper<Account> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(accountType)) {
            wrapper.eq(Account::getAccountType, normalizeAccountType(accountType));
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(Account::getCategory, category.trim());
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(Account::getName, keyword)
                    .or().like(Account::getCategory, keyword)
                    .or().like(Account::getSlogan, keyword));
        }
        wrapper.orderByAsc(Account::getId);
        return list(wrapper);
    }

    @Override
    public IPage<Account> pageQuery(AccountQueryDTO dto) {
        Page<Account> page = new Page<>(
                dto.getPage() != null ? dto.getPage() : 1,
                dto.getSize() != null ? dto.getSize() : 10
        );
        LambdaQueryWrapper<Account> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getAccountType())) {
            wrapper.eq(Account::getAccountType, normalizeAccountType(dto.getAccountType()));
        }
        if (StringUtils.hasText(dto.getCategory())) {
            wrapper.eq(Account::getCategory, dto.getCategory().trim());
        }
        if (StringUtils.hasText(dto.getKeyword())) {
            wrapper.and(w -> w
                    .like(Account::getName, dto.getKeyword())
                    .or().like(Account::getCategory, dto.getKeyword())
                    .or().like(Account::getSlogan, dto.getKeyword())
            );
        }
        wrapper.orderByAsc(Account::getId);
        return page(page, wrapper);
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

    @Override
    public void updateCategory(String id, String category) {
        lambdaUpdate()
                .eq(Account::getId, id)
                .set(Account::getCategory, category)
                .update();
    }
}
