package com.idrop.service;

import java.time.Duration;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisCacheService {
    private final StringRedisTemplate redisTemplate;

    public void cacheRiderLocation(Long riderId, double lat, double lng) {
        try {
            redisTemplate.opsForValue().set("rider:location:" + riderId, lat + "," + lng, Duration.ofMinutes(20));
        } catch (Exception e) {
            log.warn("Redis unavailable, skipping rider location cache: {}", e.getMessage());
        }
    }

    public String getRiderLocation(Long riderId) {
        try {
            return redisTemplate.opsForValue().get("rider:location:" + riderId);
        } catch (Exception e) {
            log.warn("Redis unavailable, returning no cached location: {}", e.getMessage());
            return null;
        }
    }
}