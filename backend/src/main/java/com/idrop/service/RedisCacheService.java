package com.idrop.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RedisCacheService {
    private final StringRedisTemplate redisTemplate;

    public void cacheRiderLocation(Long riderId, double lat, double lng) {
        redisTemplate.opsForValue().set("rider:location:" + riderId, lat + "," + lng, Duration.ofMinutes(20));
    }

    public String getRiderLocation(Long riderId) {
        return redisTemplate.opsForValue().get("rider:location:" + riderId);
    }
}
