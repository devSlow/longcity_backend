package com.longcheng.langxi.service.impl;

import com.longcheng.langxi.mapper.PostMapper;
import com.longcheng.langxi.model.entity.Post;
import com.longcheng.langxi.service.PostService;
import com.longcheng.langxi.service.TimelineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TimelineServiceImpl implements TimelineService {

    private final PostService postService;
    private final PostMapper postMapper;

    private static final List<String> ZODIAC = Arrays.asList(
            "猴", "鸡", "狗", "猪", "鼠", "牛", "虎", "兔", "龙", "蛇", "马", "羊"
    );

    @Override
    public List<Map<String, Object>> listYears(int from, int to) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (int y = from; y <= to; y++) {
            String zodiac = ZODIAC.get(y % 12);
            boolean isDragon = "龙".equals(zodiac);
            long count = postService.countApprovedByYear(y);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("year", y);
            item.put("zodiac", zodiac);
            item.put("isDragonYear", isDragon);
            item.put("postCount", count);
            result.add(item);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> listMonths(int year) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            long count = postService.countApprovedByMonth(year, m);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("month", m);
            item.put("postCount", count);
            result.add(item);
        }
        return result;
    }

    @Override
    public List<LocalDate> listDays(int year, int month) {
        return postMapper.selectDistinctDatesByMonth(year, month);
    }

    @Override
    public List<Post> listPostsByDate(LocalDate date) {
        return postService.listApprovedByDate(date);
    }
}
