package com.longcheng.langxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longcheng.langxi.mapper.InteractionTagMapper;
import com.longcheng.langxi.model.entity.InteractionTag;
import com.longcheng.langxi.service.InteractionTagService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InteractionTagServiceImpl extends ServiceImpl<InteractionTagMapper, InteractionTag>
        implements InteractionTagService {

    @Override
    public List<InteractionTag> listEnabled() {
        return list(new LambdaQueryWrapper<InteractionTag>()
                .eq(InteractionTag::getEnabled, true)
                .orderByAsc(InteractionTag::getSortOrder));
    }
}
