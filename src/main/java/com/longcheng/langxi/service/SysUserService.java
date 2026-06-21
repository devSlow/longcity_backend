package com.longcheng.langxi.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.longcheng.langxi.model.entity.SysUser;

public interface SysUserService extends IService<SysUser> {
    IPage<SysUser> pageQuery(Integer page, Integer size, String role, String keyword);
}
