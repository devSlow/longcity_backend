package com.longcheng.langxi.service;

import com.longcheng.langxi.model.dto.PostCreateDTO;
import com.longcheng.langxi.model.entity.Post;

import java.util.List;

public interface RitualService {
    Post createRitual(PostCreateDTO dto);
    List<Post> listRituals(String type);
    void checkInterval(String accountId, String activityType);
}
