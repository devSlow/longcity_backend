package com.longcheng.langxi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.longcheng.langxi.model.entity.InteractionTag;

import java.util.List;

public interface InteractionTagService extends IService<InteractionTag> {
    List<InteractionTag> listEnabled();
}
