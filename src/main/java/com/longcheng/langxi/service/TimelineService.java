package com.longcheng.langxi.service;

import com.longcheng.langxi.model.entity.Post;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface TimelineService {
    List<Map<String, Object>> listYears(int from, int to);
    List<Map<String, Object>> listMonths(int year);
    List<LocalDate> listDays(int year, int month);
    List<Post> listPostsByDate(LocalDate date);
}
