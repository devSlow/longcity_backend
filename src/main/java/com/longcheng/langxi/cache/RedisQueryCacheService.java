package com.longcheng.langxi.cache;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Set;

@Service
public class RedisQueryCacheService {

    private static final String CACHE_PREFIX = "query-cache:";
    private static final Duration DEFAULT_TTL = Duration.ofMinutes(10);

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisQueryCacheService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public Object get(String key) {
        return redisTemplate.opsForValue().get(CACHE_PREFIX + key);
    }

    public void put(String key, Object value) {
        redisTemplate.opsForValue().set(CACHE_PREFIX + key, value, DEFAULT_TTL);
    }

    public void clearAll() {
        Set<String> keys = redisTemplate.keys(CACHE_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
