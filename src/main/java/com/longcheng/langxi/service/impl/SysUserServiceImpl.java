package com.longcheng.langxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longcheng.langxi.mapper.SysUserMapper;
import com.longcheng.langxi.model.entity.Account;
import com.longcheng.langxi.model.entity.SysUser;
import com.longcheng.langxi.service.AccountService;
import com.longcheng.langxi.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Autowired
    private AccountService accountService;

    @Override
    public IPage<SysUser> pageQuery(Integer page, Integer size, String role, String keyword) {
        Page<SysUser> sysUserPage = new Page<>(page != null ? page : 1, size != null ? size : 10);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(role)) {
            wrapper.eq(SysUser::getRole, role);
        }
        if (StringUtils.hasText(keyword)) {
            // 先按昵称搜索
            List<String> nicknameIds = list(new LambdaQueryWrapper<SysUser>()
                    .like(SysUser::getNickname, keyword)
            ).stream().map(SysUser::getId).collect(Collectors.toList());

            // 再按队伍名称搜索
            List<String> teamIds = accountService.list(new LambdaQueryWrapper<Account>()
                    .like(Account::getName, keyword)
            ).stream().map(Account::getId).collect(Collectors.toList());

            // 合并条件：昵称匹配 OR 队伍ID匹配
            if (!nicknameIds.isEmpty() && !teamIds.isEmpty()) {
                wrapper.and(w -> w
                        .in(SysUser::getId, nicknameIds)
                        .or().in(SysUser::getTeamId, teamIds)
                );
            } else if (!nicknameIds.isEmpty()) {
                wrapper.in(SysUser::getId, nicknameIds);
            } else if (!teamIds.isEmpty()) {
                wrapper.in(SysUser::getTeamId, teamIds);
            } else {
                // 都没匹配到，返回空
                wrapper.apply("1=0");
            }
        }
        wrapper.orderByDesc(SysUser::getCreatedAt);
        return page(sysUserPage, wrapper);
    }
}
