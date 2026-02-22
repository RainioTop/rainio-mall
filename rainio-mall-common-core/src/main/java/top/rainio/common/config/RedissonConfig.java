package top.rainio.common.config;

import com.xxl.tool.core.StringTool;
import lombok.extern.slf4j.Slf4j;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@ConditionalOnClass(RedissonClient.class)
@ConditionalOnProperty(prefix = "redisson", name = {"mode"})
public class RedissonConfig {

    // 基础配置
    @Value("${redisson.mode:single}")
    private String mode;
    @Value("${redisson.password:}")
    private String password;
    @Value("${redisson.database:0}")
    private int database;
    @Value("${redisson.timeout:3000}")
    private int timeout;
    @Value("${redisson.connection-pool-size:64}")
    private int connectionPoolSize;
    @Value("${redisson.connection-min-idle-size:10}")
    private int connectionMinimumIdleSize;

    // 单机模式配置
    @Value("${redisson.single.address:redis://127.0.0.1:6379}")
    private String singleAddress;

    // 集群模式配置
    @Value("${redisson.cluster.node-addresses:}")
    private String clusterNodeAddresses;
    @Value("${redisson.cluster.scan-interval:2000}") // 做成可配置参数
    private int clusterScanInterval;

    @Bean(destroyMethod = "shutdown")
    public RedissonClient redissonClient() {
        Config config = new Config();
        config.setPassword((StringTool.isEmpty(password) ? null : password));
        try {
            // 根据部署模式初始化配置
            if ("single".equalsIgnoreCase(mode)) {
                // 单机模式配置
                config.useSingleServer()
                        .setAddress(formatRedisAddress(singleAddress))
                        .setDatabase(database)
                        .setTimeout(timeout)
                        .setConnectionPoolSize(connectionPoolSize)
                        .setConnectionMinimumIdleSize(connectionMinimumIdleSize);
                log.info("Redisson单机模式初始化完成 | 地址：{} | 数据库：{} | 连接池：{}({}空闲)",
                        singleAddress, database, connectionPoolSize, connectionMinimumIdleSize);
            } else if ("cluster".equalsIgnoreCase(mode)) {
                // 集群模式配置：拆分节点地址（处理逗号分隔的字符串）
                String[] nodeAddresses = clusterNodeAddresses.split(",");
                // 格式化每个节点地址
                for (int i = 0; i < nodeAddresses.length; i++) {
                    nodeAddresses[i] = formatRedisAddress(nodeAddresses[i].trim());
                }
                // 集群模式配置（恢复连接池参数，保持配置统一）
                config.useClusterServers()
                        .addNodeAddress(nodeAddresses) // 传入拆分后的节点数组
                        .setScanInterval(clusterScanInterval)// 可配置的扫描间隔
                        .setMasterConnectionPoolSize(connectionPoolSize) // 恢复连接池配置
                        .setSlaveConnectionPoolSize(connectionPoolSize)
                        .setMasterConnectionMinimumIdleSize(connectionMinimumIdleSize) // 恢复空闲连接配置
                        .setSlaveConnectionMinimumIdleSize(connectionMinimumIdleSize);
                log.info("Redisson集群模式初始化完成 | 节点：{} | 扫描间隔：{}ms | 连接池：{}({}空闲)",
                        clusterNodeAddresses, clusterScanInterval, connectionPoolSize, connectionMinimumIdleSize);

            } else {
                throw new IllegalArgumentException("Redisson部署模式不支持：" + mode);
            }

            // 创建RedissonClient实例
            RedissonClient redissonClient = Redisson.create(config);
            log.info("RedissonClient创建成功 | 模式：{}", mode);
            return redissonClient;
        } catch (Exception e) {
            log.error("RedissonClient创建失败 | 模式：{} | 错误信息：{}", mode, e.getMessage(), e);
            // 抛出运行时异常，终止应用启动（避免启动后Redis不可用）
            throw new RuntimeException("Redisson客户端初始化失败", e);
        }
    }

    /**
     * 格式化Redis地址，确保以redis://或rediss://开头
     */
    private String formatRedisAddress(String address) {
        if (StringTool.isEmpty(address)) {
            return address;
        }
        if (!address.startsWith("redis://") && !address.startsWith("rediss://")) {
            log.warn("Redis地址未指定协议，自动补充redis:// | 原始地址：{}", address);
            return "redis://" + address;
        }
        return address;
    }

}
