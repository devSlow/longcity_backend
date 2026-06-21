package com.longcheng.langxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longcheng.langxi.mapper.DictActivityTypeMapper;
import com.longcheng.langxi.model.dto.ActivityTypeQueryDTO;
import com.longcheng.langxi.model.entity.DictActivityType;
import com.longcheng.langxi.service.DictActivityTypeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class DictActivityTypeServiceImpl
        extends ServiceImpl<DictActivityTypeMapper, DictActivityType>
        implements DictActivityTypeService {

    @Override
    public List<DictActivityType> listEnabled() {
        return list(new LambdaQueryWrapper<DictActivityType>()
                .eq(DictActivityType::getEnabled, true)
                .orderByAsc(DictActivityType::getSortOrder)
                .orderByAsc(DictActivityType::getCode));
    }

    @Override
    public IPage<DictActivityType> pageQuery(ActivityTypeQueryDTO dto) {
        Page<DictActivityType> page = new Page<>(
                dto.getPage() != null ? dto.getPage() : 1,
                dto.getSize() != null ? dto.getSize() : 10
        );
        LambdaQueryWrapper<DictActivityType> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(dto.getKeyword())) {
            wrapper.and(w -> w
                    .like(DictActivityType::getCode, dto.getKeyword())
                    .or().like(DictActivityType::getName, dto.getKeyword())
            );
        }
        wrapper.orderByAsc(DictActivityType::getSortOrder).orderByAsc(DictActivityType::getCode);
        return page(page, wrapper);
    }
}
