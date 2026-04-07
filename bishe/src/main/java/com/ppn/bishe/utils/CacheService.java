package com.ppn.bishe.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static com.ppn.bishe.common.RedisConstant.HOTEL_PAGE_KEY;


@Service
@Slf4j
public class CacheService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Async("cacheThreadPool")
    public CompletableFuture<Void> clearHotelPageCacheAsync() {
        try {
            log.info("开始异步清除酒店分页缓存（前缀：{}）", HOTEL_PAGE_KEY);
            // 扫描所有前缀为 HOTEL_PAGE_KEY 的缓存key（关键修正）
            Set<String> cacheKeys = scanKeys(HOTEL_PAGE_KEY + "*");
            if (!cacheKeys.isEmpty()) {
                Long deletedCount = stringRedisTemplate.delete(cacheKeys);
                log.info("成功清除酒店分页缓存，共删除 {} 个key", deletedCount);
            } else {
                log.info("未找到需清除的酒店分页缓存key");
            }
            return CompletableFuture.completedFuture(null);
        } catch (Exception e) {
            log.error("异步清除酒店分页缓存失败", e);
            CompletableFuture<Void> future = new CompletableFuture<>();
            future.completeExceptionally(e);
            return future;
        }
    }





    private Set<String> scanKeys(String pattern) {
        Set<String> keys = new HashSet<>();
        // 获取Redis连接
        RedisConnection connection = stringRedisTemplate.getConnectionFactory().getConnection();
        try {
            // 初始化游标，从0开始
            Cursor<byte[]> cursor = connection.scan(
                    ScanOptions.scanOptions().match(pattern).count(100).build()
            );
            // 遍历游标，收集所有匹配的键
            while (cursor.hasNext()) {
                byte[] keyBytes = cursor.next();
                String key = new String(keyBytes, StandardCharsets.UTF_8);
                keys.add(key);
            }
            cursor.close();
        } finally {
            connection.close();
        }
        return keys;
    }

    @Async("cacheThreadPool")
    public CompletableFuture<Void> clearAllKnowledgePageCachesAsync() {
        try {
            log.info("开始异步清除所有以'knowledge:page:'开头的缓存");
            // 使用SCAN命令遍历所有匹配的键，避免KEYS命令的阻塞风险
            Set<String> keys = scanKeys("knowledge:page:*");
            if (!keys.isEmpty()) {
                Long deletedCount = stringRedisTemplate.delete(keys);
                log.info("成功删除{}个以'knowledge:page:'开头的缓存", deletedCount);
            } else {
                log.info("未找到以'knowledge:page:'开头的缓存");
            }
            return CompletableFuture.completedFuture(null);
        } catch (Exception e) {
            log.error("清除以'knowledge:page:'开头的缓存失败", e);
            CompletableFuture<Void> future = new CompletableFuture<>();
            future.completeExceptionally(e);
            return future;
        }
    }

    @Async("cacheThreadPool")
    public CompletableFuture<Void> clearAllExpertPageCachesAsync() {
        try {
            log.info("开始异步清除所有以'expert:page:'开头的缓存");
            // 使用SCAN命令遍历所有匹配的键，避免KEYS命令的阻塞风险
            Set<String> keys = scanKeys("expert:page:*");
            if (!keys.isEmpty()) {
                Long deletedCount = stringRedisTemplate.delete(keys);
                log.info("成功删除{}个以'expert:page:'开头的缓存", deletedCount);
            } else {
                log.info("未找到以'expert:page:'开头的缓存");
            }
            return CompletableFuture.completedFuture(null);
        } catch (Exception e) {
            log.error("清除以'expert:page:'开头的缓存失败", e);
            CompletableFuture<Void> future = new CompletableFuture<>();
            future.completeExceptionally(e);
            return future;
        }
    }


    @Async("cacheThreadPool")
    public CompletableFuture<Void> clearAllUserPageCachesAsync() {
        try {
            log.info("开始异步清除所有以'user:page:'开头的缓存");
            // 使用SCAN命令遍历所有匹配的键，避免KEYS命令的阻塞风险
            Set<String> keys = scanKeys("user:page:*");
            if (!keys.isEmpty()) {
                Long deletedCount = stringRedisTemplate.delete(keys);
                log.info("成功删除{}个以'user:page:'开头的缓存", deletedCount);
            } else {
                log.info("未找到以'user:page:'开头的缓存");
            }
            return CompletableFuture.completedFuture(null);
        } catch (Exception e) {
            log.error("清除以'user:page:'开头的缓存失败", e);
            CompletableFuture<Void> future = new CompletableFuture<>();
            future.completeExceptionally(e);
            return future;
        }
    }
}