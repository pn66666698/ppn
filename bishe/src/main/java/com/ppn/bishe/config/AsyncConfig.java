package com.ppn.bishe.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Configuration
@EnableAsync    // 启用Spring异步执行功能
public class AsyncConfig implements AsyncConfigurer {

    // 定义名为cacheThreadPool的线程池Bean
    @Bean(name = "cacheThreadPool")
    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(200);
        executor.setThreadNamePrefix("cache-async-");
        executor.initialize();
        return executor;
    }

    /**
     * 方案生成线程池：核心线程数=CPU核心数，最大线程数=2*CPU核心数，避免资源耗尽
     */
    @Bean(name = "planGenerateExecutor")
    public Executor planGenerateExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 核心线程数：系统启动时初始化的线程数（根据CPU核心数动态调整）
        int corePoolSize = Runtime.getRuntime().availableProcessors();
        executor.setCorePoolSize(corePoolSize);
        // 最大线程数：任务激增时可扩容的最大线程数
        executor.setMaxPoolSize(corePoolSize * 2);
        // 队列容量：超过核心线程数的任务先放入队列等待
        executor.setQueueCapacity(100);
        // 线程空闲时间：超过此时间的空闲线程会被销毁（保留核心线程）
        executor.setKeepAliveSeconds(60);
        // 线程名称前缀：方便日志排查
        executor.setThreadNamePrefix("plan-generate-");
        // 拒绝策略：当队列满且线程数达最大值时，由提交任务的线程执行（避免任务丢失）
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 初始化线程池
        executor.initialize();
        return executor;
    }


    @Bean(name = "newPlanGenerateExecutor")
    public Executor newPlanGenerateExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 核心线程数：系统启动时初始化的线程数（根据CPU核心数动态调整）
        int corePoolSize = Runtime.getRuntime().availableProcessors();
        executor.setCorePoolSize(corePoolSize);
        // 最大线程数：任务激增时可扩容的最大线程数
        executor.setMaxPoolSize(corePoolSize * 2);
        // 队列容量：超过核心线程数的任务先放入队列等待
        executor.setQueueCapacity(100);
        // 线程空闲时间：超过此时间的空闲线程会被销毁（保留核心线程）
        executor.setKeepAliveSeconds(60);
        // 线程名称前缀：方便日志排查
        executor.setThreadNamePrefix("plan-generate-");
        // 拒绝策略：当队列满且线程数达最大值时，由提交任务的线程执行（避免任务丢失）
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 初始化线程池
        executor.initialize();
        return executor;
    }
}