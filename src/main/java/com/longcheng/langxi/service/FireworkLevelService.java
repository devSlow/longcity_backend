package com.longcheng.langxi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.longcheng.langxi.model.entity.FireworkLevel;

import java.util.List;

public interface FireworkLevelService extends IService<FireworkLevel> {
    List<FireworkLevel> listEnabled();
}
