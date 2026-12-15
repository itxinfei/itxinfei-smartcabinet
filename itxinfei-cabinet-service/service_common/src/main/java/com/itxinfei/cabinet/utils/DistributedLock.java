package com.itxinfei.cabinet.utils;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.ReturnType;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * 分布式锁：Redis SET NX EX + 令牌校验释放（consul KV session 锁退役，consul 服务器已从 88 下线）
 * 构造签名保持 (host, port)：host/port 仅作注册地址占位，实际由 SpringContextHolder 取 StringRedisTemplate
 */
@Slf4j
public class DistributedLock{
    private final StringRedisTemplate redisTemplate;
    private final CountDownLatch countDownLatch = new CountDownLatch(1);
    // 释放锁的 Lua：令牌匹配才删（防误删他人锁）
    private static final String UNLOCK_SCRIPT =
            "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end";

    public DistributedLock(String redisHost, int redisPort){
        this.redisTemplate = SpringContextHolder.getBean(StringRedisTemplate.class);
    }

    /**
     * 获取锁
     * @param lockName 锁的名称(key)
     * @param ttlSeconds 锁的超时时间（Redis EX 自动过期，替代 consul session TTL）
     * @return
     */
    public LockContext getLock(String lockName,int ttlSeconds){
        LockContext lockContext = new LockContext();
        if(ttlSeconds<10 || ttlSeconds > 86400) ttlSeconds = 60;
        String key = "lock:" + lockName;
        String token = tokenOf(lockName);
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(key, token, ttlSeconds, TimeUnit.SECONDS);
        if(Boolean.FALSE.equals(acquired)){
            lockContext.setGetLock(false);
            return lockContext;
        }
        // 后台守时：超时兜底释放（相当于原 consul session TTL 自过期）
        autoRelease(key, token, ttlSeconds);
        lockContext.setSession(token);
        lockContext.setGetLock(true);
        return lockContext;
    }

    /**
     * 释放锁（sessionId 即令牌）
     */
    private void releaseLock(){
        releaseLock(null);
    }

    public void releaseLock(String token){
        if(token == null) return;
        String key = keyOfToken(token);
        try{
            redisTemplate.execute((RedisCallback<Object>) connection -> {
                connection.eval(UNLOCK_SCRIPT.getBytes(),
                        ReturnType.INTEGER, 1,
                        key.getBytes(),
                        token.getBytes());
                return null;
            });
        }catch (DataAccessException e){
            log.error("释放锁失败,taskKey:{}", key, e);
        }
        countDownLatch.countDown();
    }

    private void autoRelease(String key, String token, int ttlSeconds){
        Thread closer = new Thread(() -> {
            try{
                countDownLatch.await(ttlSeconds, TimeUnit.SECONDS);
            }catch (Exception e){
                log.error("等待锁释放失败",e);
            }finally{
                try{
                    redisTemplate.delete(key);
                }catch (Exception e){
                    log.error("兜底释放锁失败",e);
                }
            }
        });
        closer.setDaemon(true);
        closer.start();
    }

    private String tokenOf(String lockName){
        return "lock:" + lockName + ":" + LocalDateTime.now() + ":" + Thread.currentThread().getId();
    }

    private String keyOfToken(String token){
        // lock:<lockName>:<now>:<threadId>
        return "lock:" + token.substring("lock:".length(), token.lastIndexOf(':'));
    }

    /**
     * 锁上下文对象
     */
    @Data
    public class LockContext{
        private String session;
        private boolean isGetLock;
    }
}
