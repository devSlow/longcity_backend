package com.longcheng.langxi.model.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DashboardStatsVO {
    private Map<String, Integer> reviewStatus;
    private Map<String, Integer> accountType;
    private Map<String, Integer> activityType;
    private List<DayCountVO> recentDays;
    private Integer totalPosts;
    private Integer totalTeams;
    private Integer totalNotices;
    private Integer totalLikes;
    private Integer totalShares;

    @Data
    public static class DayCountVO {
        private String date;
        private Integer count;
    }
}
