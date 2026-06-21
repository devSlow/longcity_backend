package com.longcheng.langxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.longcheng.langxi.model.entity.Account;
import com.longcheng.langxi.model.entity.Notice;
import com.longcheng.langxi.model.entity.Post;
import com.longcheng.langxi.model.vo.DashboardStatsVO;
import com.longcheng.langxi.service.AccountService;
import com.longcheng.langxi.service.DashboardService;
import com.longcheng.langxi.service.NoticeService;
import com.longcheng.langxi.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final PostService postService;
    private final AccountService accountService;
    private final NoticeService noticeService;

    @Override
    public DashboardStatsVO getStats() {
        DashboardStatsVO vo = new DashboardStatsVO();

        // 审核状态统计
        Map<String, Integer> reviewStatus = new HashMap<>();
        reviewStatus.put("pending", countByStatus("pending"));
        reviewStatus.put("approved", countByStatus("approved"));
        reviewStatus.put("rejected", countByStatus("rejected"));
        reviewStatus.put("offline", countByStatus("offline"));
        vo.setReviewStatus(reviewStatus);

        // 账号类型统计
        List<Account> accounts = accountService.list();
        Map<String, Integer> accountType = accounts.stream()
                .collect(Collectors.groupingBy(Account::getAccountType, Collectors.summingInt(a -> 1)));
        vo.setAccountType(accountType);

        // 活动类型统计
        List<Post> posts = postService.list();
        Map<String, Integer> activityType = posts.stream()
                .filter(p -> p.getActivityType() != null)
                .collect(Collectors.groupingBy(Post::getActivityType, Collectors.summingInt(p -> 1)));
        vo.setActivityType(activityType);

        // 最近7天帖子数量
        List<DashboardStatsVO.DayCountVO> recentDays = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            long count = posts.stream()
                    .filter(p -> date.equals(p.getActivityDate()))
                    .count();
            DashboardStatsVO.DayCountVO dayCount = new DashboardStatsVO.DayCountVO();
            dayCount.setDate(date.toString());
            dayCount.setCount((int) count);
            recentDays.add(dayCount);
        }
        vo.setRecentDays(recentDays);

        List<Notice> notices = noticeService.list();

        // 总数统计
        vo.setTotalPosts(posts.size());
        vo.setTotalTeams(accounts.size());
        vo.setTotalNotices(notices.size());
        vo.setTotalLikes(posts.stream().mapToInt(p -> p.getLikeCount() != null ? p.getLikeCount() : 0).sum());
        int postShares = posts.stream()
                .mapToInt(p -> p.getShareCount() != null ? p.getShareCount() : 0)
                .sum();
        int noticeShares = notices.stream()
                .mapToInt(n -> n.getShareCount() != null ? n.getShareCount() : 0)
                .sum();
        vo.setTotalShares(postShares + noticeShares);

        return vo;
    }

    private int countByStatus(String status) {
        return (int) postService.list().stream()
                .filter(p -> status.equals(p.getReviewStatus()))
                .count();
    }
}
