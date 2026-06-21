package com.longcheng.langxi.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.longcheng.langxi.model.entity.AdminLog;

public interface AdminLogService extends IService<AdminLog> {
    void log(String adminId, String operatorName, String action, String ipAddress);
    IPage<AdminLog> pageQuery(Integer page, Integer size);
}
