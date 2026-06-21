package com.longcheng.langxi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/map")
@Tag(name = "地图代理接口", description = "地图检索与逆地理编码代理接口")
public class MapProxyController {

    private static final String API_KEY = "6LWBZ-VUHLM-IML6G-6SWH5-5WKRQ-REF5O";
    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/search")
    @Operation(summary = "地点搜索", description = "按关键词和区域搜索地图地点")
    public String search(@RequestParam String keyword,
                         @RequestParam(required = false) String region,
                         @RequestParam(defaultValue = "10") int pageSize,
                         @RequestParam(defaultValue = "1") int pageIndex) {
        boolean hasRegion = region != null && !region.trim().isEmpty() && !"全国".equals(region.trim());

        UriComponentsBuilder builder = UriComponentsBuilder
                .fromHttpUrl(hasRegion
                        ? "https://apis.map.qq.com/ws/place/v1/search"
                        : "https://apis.map.qq.com/ws/place/v1/suggestion")
                .queryParam("key", API_KEY)
                .queryParam("keyword", keyword)
                .queryParam("page_size", pageSize)
                .queryParam("page_index", pageIndex);

        if (hasRegion) {
            builder.queryParam("boundary", String.format("region(%s,0)", region.trim()));
        }

        String url = builder.encode(StandardCharsets.UTF_8).build().toUriString();
        return restTemplate.getForObject(url, String.class);
    }

    @GetMapping("/geocoder")
    @Operation(summary = "逆地理编码", description = "根据经纬度获取地图地址信息")
    public String geocoder(@RequestParam double lat, @RequestParam double lng) {
        String url = String.format(
            "https://apis.map.qq.com/ws/geocoder/v1/?key=%s&location=%s,%s",
            API_KEY, lat, lng
        );
        return restTemplate.getForObject(url, String.class);
    }
}
