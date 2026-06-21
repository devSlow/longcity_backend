package com.longcheng.langxi.constants;

import java.util.Arrays;
import java.util.List;

public interface AppConstants {
    int TIMELINE_YEAR_FROM = 1420;
    int TIMELINE_YEAR_TO = 2035;
    int TIMELINE_DEFAULT_YEAR = 2026;
    int RITUAL_INTERVAL_DAYS = 200;
    int DAILY_MESSAGE_LIMIT = 15;

    List<String> DRAGON_CATEGORIES = Arrays.asList("老龙翻山", "鱼化龙", "七星阵法龙", "其他绝技");
    List<String> LION_BOAT_CATEGORIES = Arrays.asList("旱船", "青狮", "醒狮");
    List<String> NORMAL_ACTIVITY_TYPES = Arrays.asList("出灯安排", "爱心公益");
    List<String> RITUAL_TYPES = Arrays.asList("点光请神", "圆灯送神");
    List<String> INTERACTION_TAGS = Arrays.asList("马灯", "鱼灯", "旱船", "青狮", "戏曲", "醒狮", "其他");
    List<String> FIREWORK_LEVELS = Arrays.asList("禁放区", "有烟花", "震撼5万+", "夯到爆10万+");
}
