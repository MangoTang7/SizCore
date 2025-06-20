package vip.mango2.mangocore.Utils;

import com.alibaba.fastjson2.JSON;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;
import redis.clients.jedis.JedisPubSub;
import redis.clients.jedis.params.SetParams;
import vip.mango2.mangocore.Entity.RedisConfig;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

public class RedisUtils {
    private final JedisPool jedisPool;

    public RedisUtils(RedisConfig redisConfig) {
        JedisPoolConfig jedisPoolConfig = new JedisPoolConfig();
        int databaseIndex = redisConfig.getDatabase() == null ? 0 : redisConfig.getDatabase();
        if (redisConfig.getPassword() != null) {
            jedisPool = new JedisPool(jedisPoolConfig, redisConfig.getHost(), redisConfig.getPort(), 10000, redisConfig.getPassword(), databaseIndex);
        }
        else {
            jedisPool = new JedisPool(jedisPoolConfig, redisConfig.getHost(), redisConfig.getPort(), 10000, null, databaseIndex);
        }
        jedisPool.setMaxTotal(100);
        jedisPool.setMaxIdle(20);
        jedisPool.setMinIdle(10);
        jedisPool.setMaxWait(Duration.ofSeconds(10));
        jedisPool.setTestOnBorrow(true);
        jedisPool.setTestOnReturn(true);
    }

    public boolean isConnect() {
        try {
            //MessageUtils.consoleMessage("Redis is connected: " + jedisPool.getResource().ping());
            return true;
        } catch (Exception e) {
            return false;
        }
    }


    /**
     * 设置键值对
     * @param key 键
     * @param value 值
     */
    public void set(String key, String value) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.set(key, value);
        }
    }

    public void set(String key, Object value) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.set(key, JSON.toJSONString(value));
        }
    }


    public long setnx(String key, String value) {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.setnx(key, value);
        }
    }

    public long setnx(String key, Object value) {
        try (Jedis jedis = jedisPool.getResource()) {
           return jedis.setnx(key, JSON.toJSONString(value));
        }
    }

    /**
     * 获取键值对
     * @param key 键
     * @return 值
     */
    public String get(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.get(key);
        }
    }


    /**
     * 获取键值对并转换为对象
     * @param key 键
     * @param clazz 对象类型
     * @param <T> 对象类型
     * @return 对象
     */
    public <T> T get(String key, Class<T> clazz) {
        try (Jedis jedis = jedisPool.getResource()) {
            String value = jedis.get(key);
            return JSON.parseObject(value, clazz);
        }

    }

    /**
     * 删除键
     * @param key 键
     */
    public void del(String key) {
        try(Jedis jedis = jedisPool.getResource()){
            jedis.del(key);
        }
    }

    /**
     * 是否存在键
     * @param key 键
     * @return 是否存在
     */
    public boolean exists(String key) {
        try(Jedis jedis = jedisPool.getResource()){
            return jedis.exists(key);
        }
    }

    /**
     * 设置键值对并设置过期时间
     * @param key 键
     * @param seconds 过期时间
     * @param value 值
     */
    public void setEx(String key, long seconds, String value) {
        try(Jedis jedis = jedisPool.getResource()){
            jedis.setex(key, seconds, value);
        }
    }

    /**
     * 设置键值对并设置过期时间
     * @param key 键
     * @param seconds 过期时间
     * @param value 值
     */
    public void setEx(String key, long seconds, Object value) {
        try(Jedis jedis = jedisPool.getResource()) {
            jedis.setex(key, seconds, JSON.toJSONString(value));
        }
    }

    /**
     * 为指定的 key 设定过期时间（单位：秒）
     * @param key 键
     * @param ttlSeconds 过期时间（秒）
     */
    public void expire(String key, long ttlSeconds) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.expire(key, ttlSeconds);
        }
    }

    /**
     * 获取键值剩余的过期时间
     * @param key 键
     * @return 过期时间Second
     */
    public long getTTL(String key) {
        try(Jedis jedis = jedisPool.getResource()){
            return jedis.ttl(key);
        }
    }

    /*
     * set
     */

    /**
     * 添加元素到Set集合
     * @param key 键
     * @param value 值
     */
    public void sadd(String key, String value) {
        try(Jedis jedis = jedisPool.getResource()) {
            jedis.sadd(key, value);
        }
    }

    /**
     * 添加元素到Set集合
     * @param key 键
     * @param value 对象
     */
    public void sadd(String key, Object value) {
        try(Jedis jedis = jedisPool.getResource()) {
            jedis.sadd(key, JSON.toJSONString(value));
        }
    }

    /**
     * 添加多个元素到Set集合
     */
    public void saddAll(String key, String... values) {
        try(Jedis jedis = jedisPool.getResource()) {
            jedis.sadd(key, values);
        }
    }

    /**
     * 移除Set集合中的元素
     * @param key 键
     * @param value 值
     */
    public void srem(String key, String value) {
        try(Jedis jedis = jedisPool.getResource()) {
            jedis.srem(key, value);
        }
    }

    /**
     * 移除Set集合中的元素
     * @param key 键
     * @param value 对象
     */
    public void srem(String key, Object value) {
        try(Jedis jedis = jedisPool.getResource()) {
            jedis.srem(key, JSON.toJSONString(value));
        }
    }

    /**
     * 判断是否为Set集合中的元素
     * @param key 键
     * @param value 值
     * @return 是否为Set集合中的元素
     */
    public boolean sismember(String key, String value) {
        try(Jedis jedis = jedisPool.getResource()) {
            return jedis.sismember(key, value);
        }
    }

    /**
     * 判断是否为Set集合中的元素
     * @param key 键
     * @param value 对象
     * @return 是否为Set集合中的元素
     */
    public boolean sismember(String key, Object value) {
        try(Jedis jedis = jedisPool.getResource()) {
            return jedis.sismember(key, JSON.toJSONString(value));
        }
    }

    /**
     * 返回Set集合中的元素个数
     * @param key 键
     * @return Set集合的数量
     */
    public long scard(String key) {
        try(Jedis jedis = jedisPool.getResource()) {
            return jedis.scard(key);
        }
    }

    /**
     * 返回Set集合中的所有元素
     * @param key 键
     * @return Set集合中的所有元素
     */
    public Set<String> smembers(String key) {
        try(Jedis jedis = jedisPool.getResource()) {
            return jedis.smembers(key);
        }
    }

    /**
     * 返回Set集合中的所有元素
     * @param key 键
     * @param clazz 对象类型
     * @return Set集合中的所有元素
     * @param <T> 对象类型
     */
    public <T> Set<T> smembers(String key, Class<T> clazz) {
        try(Jedis jedis = jedisPool.getResource()) {
            Set<String> set = jedis.smembers(key);
            Set<T> result = new HashSet<>();
            for (String value : set) {
                result.add(JSON.parseObject(value, clazz));
            }
            return result;
        }
    }

    /*
     * List
     */

    /**
     * 移除列表中与值相等的元素
     * @param key
     * @param count
     * @param value
     */
    public void lrem(String key, long count, String value) {
        try(Jedis jedis = jedisPool.getResource()) {
            jedis.lrem(key, count, value);
        }
    }

    /**
     * 在列表的左端插入值
     * @param key 键
     * @param value 值
     * @return 插入后列表的长度
     */
    public long lpush(String key, Object value) {
        try(Jedis jedis = jedisPool.getResource()) {
            return jedis.lpush(key, JSON.toJSONString(value));
        }
    }

    /**
     * 在列表的左端插入一组值
     * @param key 键
     * @param values 值
     * @return 插入后列表的长度
     */
    public long lpush(String key, List<String> values) {
        try(Jedis jedis = jedisPool.getResource()) {
            String[] arr = values.toArray(new String[0]);
            return jedis.lpush(key, arr);
        }
    }

    /**
     * 获取列表元素
     * @param key 键
     * @return
     */
    public List<String> lrange(String key) {
        try(Jedis jedis = jedisPool.getResource()) {
            return jedis.lrange(key, 0, -1);
        }
    }

    /**
     * 获取列表元素
     * @param key
     * @param clazz
     * @return
     * @param <T>
     */
    public <T> List<T> lrange(String key, Class<T> clazz) {
        try(Jedis jedis = jedisPool.getResource()) {
            List<String> lrange = jedis.lrange(key, 0, -1);
            return lrange.stream()
                    .map(str -> {
                        try {
                            return JSON.parseObject(str, clazz);
                        } catch (Exception e) {
                            e.printStackTrace(); // 记录解析失败的异常日志
                            return null; // 或者抛出自定义异常
                        }
                    })
                    .filter(Objects::nonNull) // 过滤掉解析失败的对象
                    .collect(Collectors.toList());
        }
    }

    /**
     * 在列表的右端插入值
     * @param key 键
     * @param value 值
     * @return 插入后列表的长度
     */
    public long rpush(String key, Object value) {
        try(Jedis jedis = jedisPool.getResource()) {
            return jedis.rpush(key, JSON.toJSONString(value));
        }
    }

    public Long lpos (String key, String value) {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.lpos(key, value);
        }
    }

    /**
     * 移除并返回列表的第一个元素
     * @param key 键
     * @return 列表的第一个元素
     */
    public String lpop(String key) {
        try(Jedis jedis = jedisPool.getResource()) {
            return jedis.lpop(key);
        }
    }

    /**
     * 移除并返回列表的第一个元素
     * @param key 键
     * @param clazz 对象类型
     * @param <T> 对象类型
     * @return 列表的第一个元素
     */
    public <T> T lpop(String key, Class<T> clazz) {
        try(Jedis jedis = jedisPool.getResource()) {
            String value = jedis.lpop(key);
            return JSON.parseObject(value, clazz);
        }
    }

    /**
     * 移除并返回列表的最后一个元素
     * @param key 键
     * @return 列表的最后一个元素
     */
    public String rpop(String key) {
        try(Jedis jedis = jedisPool.getResource()) {
            return jedis.rpop(key);
        }
    }

    /**
     * 移除并返回列表的最后一个元素
     * @param key 键
     * @param clazz 对象类型
     * @param <T> 对象类型
     * @return 列表的最后一个元素
     */
    public <T> T rpop(String key, Class<T> clazz) {
        try(Jedis jedis = jedisPool.getResource()) {
            String value = jedis.rpop(key);
            return JSON.parseObject(value, clazz);
        }
    }

    /**
     * 设置列表中指定位置的值
     * @param key 键
     * @param index 位置
     * @param value 值
     * @return 是否成功
     */
    public String lset(String key, int index, String value) {
        try(Jedis jedis = jedisPool.getResource()) {
            return jedis.lset(key, index, value);
        }
    }

    /**
     * 设置列表中指定位置的值
     * @param key 键
     * @param index 位置
     * @param value 值
     * @return 是否成功
     */
    public String lset(String key, int index, Object value) {
        try(Jedis jedis = jedisPool.getResource()) {
            return jedis.lset(key, index, JSON.toJSONString(value));
        }
    }


    /*
     * Hash
     */

    public String hget(String key, String field) {
        try(Jedis jedis = jedisPool.getResource()) {
            return jedis.hget(key, field);
        }
    }

    public void hset(String key, String field, String value) {
        try(Jedis jedis = jedisPool.getResource()) {
            jedisPool.getResource().hset(key, field, value);
        }
    }

    public void hset(String key, Map<String, String> value) {
        try(Jedis jedis = jedisPool.getResource()) {
            jedisPool.getResource().hset(key, value);
        }
    }

    public void hdel(String key, String field) {
        try(Jedis jedis = jedisPool.getResource()) {
            jedisPool.getResource().hdel(key, field);
        }
    }

    public Map<String, String> hgetAll(String key) {
        try(Jedis jedis = jedisPool.getResource()) {
            return jedisPool.getResource().hgetAll(key);
        }
    }

    public void subscribe(JedisPubSub jedisPubSub, String channel) {
        try(Jedis jedis = jedisPool.getResource()) {
            jedisPool.getResource().subscribe(jedisPubSub, channel);
        }
    }
    
    public long publish(String channel, String message) {
        try(Jedis jedis = jedisPool.getResource()) {
            return jedisPool.getResource().publish(channel, message);
        }
    }

    public void close() {
        if (jedisPool != null) {
            jedisPool.close();
            MessageUtils.consoleMessage("缓存连接池已关闭");
        }
    }

    /**
     * 尝试获取分布式锁
     * @param lockKey 锁的Key
     * @param lockValue 锁的唯一标识
     * @param leaseTime 锁的超时时间ms
     * @return 是否成功获取锁
     */
    public boolean tryLock(String lockKey, String lockValue, int leaseTime) {
        try(Jedis jedis = jedisPool.getResource()) {
            SetParams params = new SetParams();
            params.nx();
            params.px(leaseTime);
            String result = jedis.set(lockKey, lockValue, params);
            return "OK".equals(result);
        }
    }

    /**
     * 释放分布式锁
     *
     * @param lockKey 锁的Key
     * @param lockValue 锁的唯一标识
     */
    public void unlock(String lockKey, String lockValue) {
        try(Jedis jedis = jedisPool.getResource()) {
            String luaScript =
                    "if redis.call('get', KEYS[1]) == ARGV[1] then " +
                    "   return redis.call('del', KEYS[1]) " +
                    "else " +
                    "   return 0 " +
                    "end";
            jedis.eval(luaScript, Collections.singletonList(lockKey), Collections.singletonList(lockValue));
        }
    }
}
