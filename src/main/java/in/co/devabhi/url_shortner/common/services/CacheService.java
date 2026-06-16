package in.co.devabhi.url_shortner.common.services;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.stereotype.Service;

@Service
public class CacheService {
    private final StringRedisTemplate redisTemplate;

    public CacheService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void writeToCache(String key, String val) {
        redisTemplate.opsForValue().set(key, val);
    }

    /**
     * Write data to Redis cache with an expiration time in milliseconds
     * @param key - Key
     * @param val - Value
     * @param timeout - Milliseconds after which this key will be removed from redis automatically
     */
    public void writeToCache(String key, String val, long timeout) {
        redisTemplate.opsForValue().set(key, val, Expiration.milliseconds(timeout));
    }

    public String readFromCache(String key) {
        return redisTemplate.opsForValue().get(key);
    }
}
