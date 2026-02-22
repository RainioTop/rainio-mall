package top.rainio.common.config;

import com.xxl.tool.id.SnowflakeIdTool;
import com.xxl.tool.id.UUIDTool;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Snowflake ID 生成器配置类
 *
 * <p>使用Redis分布式锁机制动态分配workerId，确保集群中每个实例拥有唯一的workerId。
 * 通过心跳机制维护workerId的租约，支持优雅关闭和自动清理。</p>
 *
 * @author rainio
 * @since 1.0
 */
@Lazy
@Slf4j
@Configuration
public class SnowflakeConfig {

    /**
     * Snowflake算法workerId的最大值（10位，最大1023）
     */
    private static final long WORKER_ID_MAX = 1023;

    /**
     * Redis锁的租约时间（秒）
     */
    public static final int LEASE_TIME_SECONDS = 60;

    /**
     * 心跳间隔时间（秒），为租约时间的1/3
     */
    public static final int HEARTBEAT_INTERVAL_SECONDS = LEASE_TIME_SECONDS / 3;

    /**
     * Redis锁续期Lua脚本
     */
    private static final String RENEW_LOCK_SCRIPT = """
            if redis.call('GET', KEYS[1]) == ARGV[1] then
                return redis.call('EXPIRE', KEYS[1], ARGV[2])
            else
                return 0
            end""";

    /**
     * Redis锁释放Lua脚本
     */
    private static final String RELEASE_LOCK_SCRIPT = """
            if redis.call('GET', KEYS[1]) == ARGV[1] then
                return redis.call('DEL', KEYS[1])
            else
                return 0
            end""";

    private final StringRedisTemplate redisTemplate;
    private final Environment environment;
    private final String instanceId;
    private final DefaultRedisScript<Long> renewScript;
    private final DefaultRedisScript<Long> releaseScript;
    private final long assignedWorkerId;
    private final ScheduledExecutorService heartbeatScheduler;
    private final AtomicBoolean released = new AtomicBoolean(false);

    /**
     * 构造函数
     *
     * @param redisTemplate Redis操作模板
     * @param environment   Spring环境配置
     */
    public SnowflakeConfig(StringRedisTemplate redisTemplate, Environment environment) {
        this.redisTemplate = redisTemplate;
        this.environment = environment;
        this.instanceId = generateInstanceId();

        // 初始化Lua脚本实例
        this.renewScript = new DefaultRedisScript<>();
        renewScript.setScriptText(RENEW_LOCK_SCRIPT);
        renewScript.setResultType(Long.class);

        this.releaseScript = new DefaultRedisScript<>();
        releaseScript.setScriptText(RELEASE_LOCK_SCRIPT);
        releaseScript.setResultType(Long.class);

        // 分配workerId并启动心跳
        this.assignedWorkerId = allocateWorkerId();
        this.heartbeatScheduler = startHeartbeat();

        log.info("Snowflake workerId {} allocated for instance: {}", assignedWorkerId, instanceId);
    }

    /**
     * 分配workerId
     *
     * @return 分配的workerId
     * @throws IllegalStateException 当没有可用的workerId时抛出
     */
    private long allocateWorkerId() {
        // 生成所有可能的workerId列表
        List<Long> candidateIds = new ArrayList<>();
        for (long i = 0; i <= WORKER_ID_MAX; i++) {
            candidateIds.add(i);
        }

        // 随机打乱顺序，避免多个实例同时竞争同一个workerId
        Collections.shuffle(candidateIds, new Random());

        // 尝试获取可用的workerId锁
        for (Long id : candidateIds) {
            String lockKey = "snowflake:worker_id_lock:" + id;
            Boolean success = redisTemplate.opsForValue().setIfAbsent(
                    lockKey, instanceId, LEASE_TIME_SECONDS, TimeUnit.SECONDS);

            if (Boolean.TRUE.equals(success)) {
                log.info("Successfully allocated workerId: {}", id);
                return id;
            }
        }

        throw new IllegalStateException("No available workerId in [0, " + WORKER_ID_MAX + "]");
    }

    /**
     * 启动心跳定时任务
     *
     * @return 心跳调度器
     */
    private ScheduledExecutorService startHeartbeat() {
        final String lockKey = "snowflake:worker_id_lock:" + assignedWorkerId;

        // 创建守护线程，避免阻止JVM正常关闭
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "worker-id-heartbeat-" + assignedWorkerId);
            t.setDaemon(true);
            t.setUncaughtExceptionHandler((thread, ex) -> {
                log.error("Heartbeat thread uncaught exception", ex);
            });
            return t;
        });

        // 定时执行锁续期
        scheduler.scheduleAtFixedRate(() -> {
            try {
                // 使用Lua脚本原子性地续期锁
                Long renewed = redisTemplate.execute(
                        renewScript,
                        Collections.singletonList(lockKey),
                        instanceId,
                        String.valueOf(LEASE_TIME_SECONDS)
                );

                if (renewed == 0) {
                    // 锁已丢失或被其他实例占用
                    handleLockLost();
                } else {
                    log.trace("Heartbeat renewed for workerId: {}", assignedWorkerId);
                }
            } catch (Exception e) {
                log.error("Heartbeat error for workerId: {}", assignedWorkerId, e);
            }
        }, HEARTBEAT_INTERVAL_SECONDS, HEARTBEAT_INTERVAL_SECONDS, TimeUnit.SECONDS);

        log.debug("Heartbeat scheduler started for workerId: {}", assignedWorkerId);
        return scheduler;
    }

    /**
     * 处理锁丢失情况
     */
    private void handleLockLost() {
        log.error("WorkerId {} heartbeat failed! Lock lost or stolen. Instance: {}",
                assignedWorkerId, instanceId);

        try {
            // 尝试清理资源
            releaseWorkerId();
        } catch (Exception e) {
            log.error("Error during cleanup for workerId: {}", assignedWorkerId, e);
        }

        // 抛出异常，通知应用workerId已丢失
        throw new IllegalStateException(
                String.format("WorkerId %d lock lost, instance: %s", assignedWorkerId, instanceId));
    }

    /**
     * Spring Bean销毁前的清理操作
     */
    @PreDestroy
    public void onShutdown() {
        releaseWorkerId();
    }

    /**
     * 释放workerId占用的Redis锁
     */
    private void releaseWorkerId() {
        // 原子操作确保只执行一次释放
        if (!released.compareAndSet(false, true)) {
            log.debug("WorkerId {} already released, skipping", assignedWorkerId);
            return;
        }

        String lockKey = "snowflake:worker_id_lock:" + assignedWorkerId;
        try {
            // 使用Lua脚本原子性地释放锁
            Long result = redisTemplate.execute(
                    releaseScript,
                    Collections.singletonList(lockKey),
                    instanceId
            );

            if (result == 1) {
                log.info("WorkerId {} released successfully by instance: {}",
                        assignedWorkerId, instanceId);
            } else {
                log.warn("Failed to release WorkerId {}. Instance: {}. Possibly already expired or released by another instance.",
                        assignedWorkerId, instanceId);
            }
        } catch (Exception e) {
            log.error("Error releasing lock for WorkerId {}, error: {}",
                    assignedWorkerId, e.getMessage(), e);
        }

        // 关闭心跳线程
        shutdownHeartbeatScheduler();
    }

    /**
     * 关闭心跳调度器
     */
    private void shutdownHeartbeatScheduler() {
        if (heartbeatScheduler != null) {
            try {
                // 优雅关闭：先停止接收新任务
                heartbeatScheduler.shutdown();

                // 等待现有任务完成，最多等待5秒
                if (!heartbeatScheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    // 强制终止仍在运行的任务
                    heartbeatScheduler.shutdownNow();
                    log.warn("Heartbeat scheduler for workerId {} had to be forcefully shutdown",
                            assignedWorkerId);
                }
                log.info("Heartbeat scheduler stopped for workerId: {}", assignedWorkerId);
            } catch (InterruptedException e) {
                // 恢复中断状态
                heartbeatScheduler.shutdownNow();
                Thread.currentThread().interrupt();
                log.warn("Heartbeat scheduler shutdown interrupted for workerId: {}",
                        assignedWorkerId);
            }
        }
    }

    /**
     * 生成唯一实例标识符
     *
     * <p>格式：应用名_主机名_IP:端口_PID_短UUID</p>
     * <p>示例：order-service_server01_192.168.1.100:8080_12345_a1b2c3</p>
     *
     * @return 实例标识符
     */
    private String generateInstanceId() {
        try {
            // 获取本机网络信息
            String ip = InetAddress.getLocalHost().getHostAddress();
            String hostname = InetAddress.getLocalHost().getHostName();

            // 生成短UUID（6位）
            String shortUuid = UUIDTool.getUUID().substring(0, 6);

            // 获取进程ID
            String pid = ManagementFactory.getRuntimeMXBean().getName().split("@")[0];

            // 从环境变量获取应用配置
            String port = environment.getProperty("server.port", "0");
            String appName = environment.getProperty("spring.application.name", "app");

            // 组合成标准格式的实例ID
            return String.format("%s_%s_%s:%s_%s_%s",
                    appName, hostname, ip, port, pid, shortUuid.toLowerCase());
        } catch (Exception e) {
            log.error("Failed to generate instance ID", e);
            // 生成兜底的未知实例ID
            return String.format("unknown_%s_%s",
                    new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()),
                    UUIDTool.getUUID().substring(0, 6).toLowerCase()
            );
        }
    }

    /**
     * 创建Snowflake ID生成器Bean
     *
     * @return SnowflakeIdTool实例
     */
    @Bean
    public SnowflakeIdTool snowflakeIdTool() {
        return new SnowflakeIdTool(assignedWorkerId);
    }
}