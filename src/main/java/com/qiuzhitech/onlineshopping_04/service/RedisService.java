package com.qiuzhitech.onlineshopping_04.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import javax.annotation.Resource;
import java.util.Collections;

@Service
@Slf4j
public class RedisService {
    @Resource
    private JedisPool jedisPool;

    public RedisService setValue(String key, Long value) {
        Jedis client = jedisPool.getResource();
        client.set(key, value.toString());
        client.close();
        return this;
    }

    public boolean tryToGetDistributedLock(String lockKey, String requestId, int expireTime) {
        Jedis client = jedisPool.getResource();
        // NX: Only set the key if it does not already exist.
        String result = client.set(lockKey, requestId, "NX", "PX", expireTime);
        client.close();
        if ("OK".equals(result)) {
            return true;
        }
        return false;
    }

    public boolean releaseDistributedLock(String lockKey, String requestId) {
        Jedis client = jedisPool.getResource();
        String script = "if redis.call('get', KEYS[1]) == ARGV[1]" +
                " then return redis.call('del', KEYS[1])" +
                " else return 0 end";
        // check if the lock is still held by the current thread
        Long result = (Long) client.eval(script,
                Collections.singletonList(lockKey), Collections.singletonList(requestId));
        // if the lock is still held by the current thread, release it
        if (result == 1L) {
            return true;
        }
        return false;
    }

    public void setValue(String key, String value) {
        Jedis jedisClient = jedisPool.getResource();
        jedisClient.set(key, value);
        jedisClient.close();
    }

    public String getValue(String key) {
        Jedis client = jedisPool.getResource();
        String value = client.get(key);
        client.close();
        return value;
    }

    public long stockDeduct(String key) { // key: "commodity:123" value: "9"
        try (Jedis client = jedisPool.getResource()) {
            String script =
                    "if redis.call('exists', KEYS[1]) == 1 then\n" +
                            "    local stock = tonumber(redis.call('get', KEYS[1]))\n" +
                            "    if (stock<=0) then\n" +
                            "        return -1\n" +
                            "    end\n" +
                            "\n" +
                            "    redis.call('decr', KEYS[1]);\n" +
                            "    return stock - 1;\n" +
                            "end\n" +
                            "\n" +
                            "return -1;";
            Long stock = (Long) client.eval(script, Collections.singletonList(key), Collections.emptyList());

            if (stock < 0) {
                log.info("There is no stock available");
                return -1;
            } else {
                log.info("Validate and decreased redis stock, current available stock：" + stock);
                return stock;
            }
        } catch (Throwable throwable) {
            log.info("Exception on stockDeductValidation：" + throwable.toString());
            return -1;
        }
    }

    public boolean isInDenyList(Long userId, Long commodityId) {
        Jedis jedisClient = jedisPool.getResource();

        // key: denyList: 123
        // values: set of {1,2,3,4}
        Boolean isInDenyList = jedisClient.sismember("denyList:" + userId,
                String.valueOf(commodityId));
        jedisClient.close();
        log.info("userId: {} , commodityId {} is InDenyList result: {}", userId, commodityId,
                isInDenyList);
        return isInDenyList;
    }

    public void addToDenyList(Long userId, Long commodityId) {
        Jedis jedisClient = jedisPool.getResource();
        // key: denyList: 123
        // values: set of {1,2}
        jedisClient.sadd("denyList:" + userId,
                String.valueOf(commodityId));
        jedisClient.close();
        log.info("Add userId: {} into denyList for commodityId: {}", userId, commodityId);
    }
    public void removeFromDenyList(Long userId, Long commodityId) {
        Jedis jedisClient = jedisPool.getResource();
        // key: denyList: 123
        // values: set of {1}
        jedisClient.srem("denyList:" + userId,
                String.valueOf(commodityId));
        jedisClient.close();
        log.info("Remove userId: {} into denyList for commodityId: {}", userId, commodityId);
    }


    public void revertStock(String redisKey) {
        Jedis jedisClient = jedisPool.getResource();
        jedisClient.incr(redisKey);
        jedisClient.close();
    }
}
