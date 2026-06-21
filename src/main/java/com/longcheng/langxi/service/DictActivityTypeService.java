package com.longcheng.langxi.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.longcheng.langxi.model.dto.ActivityTypeQueryDTO;
import com.longcheng.langxi.model.entity.DictActivityType;

import java.util.List;

public interface DictActivityTypeService extends IService<DictActivityType> {
    List<DictActivityType> listEnabled();
    IPage<DictActivityType> pageQuery(ActivityTypeQueryDTO dto);
}
