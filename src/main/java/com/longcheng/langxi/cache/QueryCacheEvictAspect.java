package com.longcheng.langxi.cache;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class QueryCacheEvictAspect {

    private final RedisQueryCacheService redisQueryCacheService;

    public QueryCacheEvictAspect(RedisQueryCacheService redisQueryCacheService) {
        this.redisQueryCacheService = redisQueryCacheService;
    }

    @Around("within(com.longcheng.langxi.controller..*) && ( @annotation(org.springframework.web.bind.annotation.PostMapping) || @annotation(org.springframework.web.bind.annotation.PatchMapping) || @annotation(org.springframework.web.bind.annotation.DeleteMapping) )")
    public Object evictAfterWrite(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();
        redisQueryCacheService.clearAll();
        return result;
    }
}
