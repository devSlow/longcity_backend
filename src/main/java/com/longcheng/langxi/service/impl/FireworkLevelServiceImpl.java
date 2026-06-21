package com.longcheng.langxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longcheng.langxi.mapper.FireworkLevelMapper;
import com.longcheng.langxi.model.entity.FireworkLevel;
import com.longcheng.langxi.service.FireworkLevelService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FireworkLevelServiceImpl extends ServiceImpl<FireworkLevelMapper, FireworkLevel>
        implements FireworkLevelService {

    @Override
    public List<FireworkLevel> listEnabled() {
        return list(new LambdaQueryWrapper<FireworkLevel>()
                .eq(FireworkLevel::getEnabled, true)
                .orderByAsc(FireworkLevel::getSortOrder));
    }
}
