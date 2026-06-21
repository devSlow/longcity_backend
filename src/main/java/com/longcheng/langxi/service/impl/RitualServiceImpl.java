package com.longcheng.langxi.service.impl;

import com.longcheng.langxi.constants.AppConstants;
import com.longcheng.langxi.model.dto.PostCreateDTO;
import com.longcheng.langxi.model.entity.Account;
import com.longcheng.langxi.model.entity.Post;
import com.longcheng.langxi.service.AccountService;
import com.longcheng.langxi.service.PostService;
import com.longcheng.langxi.service.RitualService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RitualServiceImpl implements RitualService {

    private final PostService postService;
    private final AccountService accountService;

    @Override
    public void checkInterval(String accountId, String activityType) {
        Account account = accountService.getById(accountId);
        if (account == null) {
            throw new IllegalArgumentException("账号不存在");
        }
        String type = account.getAccountType();
        if (!"dragon".equals(type) && !"horse".equals(type) && !"龙灯".equals(type) && !"马灯".equals(type)) {
            throw new IllegalArgumentException("该账号类型不允许发布仪式帖");
        }
        LocalDate last = postService.findLastRitualDate(accountId, activityType);
        if (last != null) {
            long days = ChronoUnit.DAYS.between(last, LocalDate.now());
            if (days < AppConstants.RITUAL_INTERVAL_DAYS) {
                throw new IllegalArgumentException(
                        String.format("距上次%s不足%d天（上次：%s，已过%d天）",
                                activityType, AppConstants.RITUAL_INTERVAL_DAYS, last, days));
            }
        }
    }

    @Override
    public Post createRitual(PostCreateDTO dto) {
        checkInterval(dto.getAccountId(), dto.getActivityType());
        return postService.createPost(dto, false);
    }

    @Override
    public List<Post> listRituals(String type) {
        return postService.listApprovedByAccountTypesAndActivityType(Arrays.asList("龙灯", "马灯"), type);
    }
}
