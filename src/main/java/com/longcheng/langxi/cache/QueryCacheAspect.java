package com.longcheng.langxi.cache;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class QueryCacheAspect {

    private final RedisQueryCacheService redisQueryCacheService;
    private final QueryCacheKeyBuilder cacheKeyBuilder;

    public QueryCacheAspect(RedisQueryCacheService redisQueryCacheService,
                            QueryCacheKeyBuilder cacheKeyBuilder) {
        this.redisQueryCacheService = redisQueryCacheService;
        this.cacheKeyBuilder = cacheKeyBuilder;
    }

    @Around("within(com.longcheng.langxi.controller..*) && @annotation(org.springframework.web.bind.annotation.GetMapping) && !within(com.longcheng.langxi.controller.MapProxyController)")
    public Object cacheQueryResult(ProceedingJoinPoint joinPoint) throws Throwable {
        String key = cacheKeyBuilder.build(
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                joinPoint.getArgs()
        );
        Object cached = redisQueryCacheService.get(key);
        if (cached != null) {
            return cached;
        }
        Object result = joinPoint.proceed();
        if (result != null) {
            redisQueryCacheService.put(key, result);
        }
        return result;
    }
}
