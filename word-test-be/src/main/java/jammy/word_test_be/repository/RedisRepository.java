package jammy.word_test_be.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.StringRedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class RedisRepository {

    private final StringRedisTemplate redisTemplate;

    /**
     * Key : Value 저장
     */
    public void save(String key, String value, Duration ttl) {
        redisTemplate.opsForValue().set(key, value, ttl);
    }

    public void saveAll(Map<String, String> entries, Duration ttl) {
        redisTemplate.executePipelined((RedisCallback<?>) connection -> {
            StringRedisConnection conn = (StringRedisConnection) connection;
            entries.forEach((key, value) -> conn.setEx(key, ttl.toSeconds(), value));
            return null;
        });
    }

    public String get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    public void delete(String key) {
        redisTemplate.delete(key);
    }

    public boolean exist(String key) {
        return redisTemplate.hasKey(key);
    }
}
