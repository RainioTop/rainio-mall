package top.rainio.common.config;

import feign.Feign;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 异步Feign调用专用线程池配置
 * 企业级规范：拒绝使用CompletableFuture默认的ForkJoinPool（全局共享，易阻塞）
 */
@Configuration
@ConditionalOnClass(Feign.class)
public class FeignThreadPoolConfig {

    @Bean("feignAsyncExecutor")
    public Executor feignAsyncExecutor() {
        int corePoolSize = Runtime.getRuntime().availableProcessors() + 1;
        int maxPoolSize = Runtime.getRuntime().availableProcessors() * 2;

        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                corePoolSize,                // 核心线程数
                maxPoolSize,                 // 最大线程数
                60L,                         // 空闲线程存活时间
                TimeUnit.SECONDS,            // 时间单位
                new LinkedBlockingQueue<>(100), // 任务队列（缓冲100个任务）
                r -> new Thread(r, "feign-async-thread-"), // 线程命名（便于日志排查）
                new ThreadPoolExecutor.CallerRunsPolicy()  // 拒绝策略（调用线程兜底执行）
        );
        executor.allowCoreThreadTimeOut(true); // 核心线程空闲时也回收
        return executor;
    }
}
