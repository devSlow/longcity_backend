package com.longcheng.langxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longcheng.langxi.mapper.AdminLogMapper;
import com.longcheng.langxi.model.entity.AdminLog;
import com.longcheng.langxi.service.AdminLogService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.UUID;

@Service
public class AdminLogServiceImpl extends ServiceImpl<AdminLogMapper, AdminLog> implements AdminLogService {

    @Override
    public void log(String adminId, String operatorName, String action, String ipAddress) {
        AdminLog log = new AdminLog();
        log.setId(UUID.randomUUID().toString().replace("-", ""));
        log.setAdminId(StringUtils.hasText(adminId) ? adminId : "system");
        log.setOperatorRole("admin");
        log.setOperatorName(StringUtils.hasText(operatorName) ? operatorName : "系统管理员");
        log.setAction(StringUtils.hasText(action) ? action : "UNKNOWN");
        log.setIpAddress(ipAddress);
        save(log);
    }

    @Override
    public IPage<AdminLog> pageQuery(Integer page, Integer size) {
        Page<AdminLog> pageParam = new Page<>(page != null ? page : 1, size != null ? size : 10);
        LambdaQueryWrapper<AdminLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(AdminLog::getCreatedAt);
        return page(pageParam, wrapper);
    }
}
