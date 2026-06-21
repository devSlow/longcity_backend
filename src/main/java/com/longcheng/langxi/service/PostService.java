package com.longcheng.langxi.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.longcheng.langxi.model.dto.PostCreateDTO;
import com.longcheng.langxi.model.dto.PostQueryDTO;
import com.longcheng.langxi.model.entity.Post;

import java.time.LocalDate;
import java.util.List;

public interface PostService extends IService<Post> {
    IPage<Post> pageQuery(PostQueryDTO dto);
    Post createPost(PostCreateDTO dto);
    Post createPost(PostCreateDTO dto, boolean autoApprove);
    Post updatePost(String id, PostCreateDTO dto);
    Post updatePost(String id, PostCreateDTO dto, boolean autoApprove);
    Post incrementShare(String id);
    List<Post> listApprovedByDate(LocalDate date);
    List<Post> listApprovedByMonth(int year, int month);
    List<Post> listApprovedByYear(int year);
    List<Post> listApprovedByAccountTypeAndActivityType(String accountType, String activityType);
    List<Post> listApprovedByAccountTypesAndActivityType(List<String> accountTypes, String activityType);
    long countApprovedByMonth(int year, int month);
    long countApprovedByYear(int year);
    LocalDate findLastRitualDate(String accountId, String activityType);
    void approve(String id);
    void reject(String id);
    void takedown(String id);
    void restore(String id);
}
