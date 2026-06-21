package com.longcheng.langxi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.longcheng.langxi.mapper.LikeRecordMapper;
import com.longcheng.langxi.model.entity.LikeRecord;
import com.longcheng.langxi.service.LikeService;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class LikeServiceImpl extends ServiceImpl<LikeRecordMapper, LikeRecord> implements LikeService {

    @Override
    public boolean toggle(String postId, String deviceId) {
        LikeRecord existing = baseMapper.findByPostIdAndDeviceId(postId, deviceId);
        if (existing != null) {
            removeById(existing.getId());
            baseMapper.refreshPostLikeCount(postId);
            return false;
        }
        LikeRecord record = new LikeRecord();
        record.setId(UUID.randomUUID().toString().replace("-", ""));
        record.setPostId(postId);
        record.setDeviceId(deviceId);
        record.setActorKey("device:" + deviceId);
        record.setLiked(true);
        save(record);
        baseMapper.refreshPostLikeCount(postId);
        return true;
    }

    @Override
    public int countByPostId(String postId) {
        return baseMapper.countLikesByPostId(postId);
    }

    @Override
    public boolean isLiked(String postId, String deviceId) {
        return baseMapper.findByPostIdAndDeviceId(postId, deviceId) != null;
    }
}
