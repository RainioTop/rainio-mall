package top.rainio.common.listener;

import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import org.springframework.boot.web.reactive.context.ReactiveWebServerApplicationContext;
import org.springframework.cloud.client.serviceregistry.Registration;
import org.springframework.cloud.client.serviceregistry.ServiceRegistry;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@ConditionalOnExpression("""
        ${spring.cloud.nacos.discovery.enabled:false} == true
        and ${spring.cloud.nacos.discovery.register-enabled:false} == true
        and ${spring.cloud.nacos.discovery.register-delay:0} >= 1
        """)
public class DelayRegisterListener implements ApplicationListener<WebServerInitializedEvent> {

    private final NacosDiscoveryProperties nacosDiscoveryProperties;
    private final ServiceRegistry<Registration> serviceRegistry;
    private final Registration registration;
    private final Integer registerDelay;
    private final Environment environment;
    private final ApplicationContext applicationContext;

    /**
     * 构造函数，注入延迟注册所需的核心依赖
     *
     * @param nacosDiscoveryProperties Nacos服务发现配置属性
     * @param serviceRegistry          服务注册中心核心接口
     * @param registration             服务注册元数据对象
     * @param environment              环境变量上下文
     * @param applicationContext       Spring应用上下文
     * @param registerDelay            服务注册延迟时间（秒），默认0
     */
    public DelayRegisterListener(
            NacosDiscoveryProperties nacosDiscoveryProperties,
            ServiceRegistry<Registration> serviceRegistry,
            Registration registration,
            Environment environment,
            ApplicationContext applicationContext,
            @Value("${spring.cloud.nacos.discovery.register-delay:0}") Integer registerDelay) {
        this.nacosDiscoveryProperties = Objects.requireNonNull(nacosDiscoveryProperties, "NacosDiscoveryProperties must not be null");
        this.serviceRegistry = Objects.requireNonNull(serviceRegistry, "ServiceRegistry must not be null");
        this.registration = Objects.requireNonNull(registration, "Registration must not be null");
        this.environment = Objects.requireNonNull(environment, "Environment must not be null");
        this.applicationContext = Objects.requireNonNull(applicationContext, "ApplicationContext must not be null");
        this.registerDelay = registerDelay;
    }

    /**
     * 监听Web容器初始化完成事件，触发服务延迟注册逻辑
     *
     * @param event Web服务器初始化完成事件，包含容器端口等核心信息
     */
    @Override
    public void onApplicationEvent(@NonNull WebServerInitializedEvent event) {
        new Thread(() -> {
            try {
                // 获取有效服务端口，端口无效则终止注册流程
                int serverPort = getServerPortByApplicationContext(event);
                if (serverPort <= 0) {
                    log.warn("服务延迟注册流程终止：端口号无效 | 服务名称：{} | 环境类型：{}",
                            registration.getServiceId(), getApplicationContextType());
                    return;
                }

                // 统一设置注册端口并临时关闭自动注册
                nacosDiscoveryProperties.setRegisterEnabled(false);

                log.info("开始执行服务延迟注册 | 延迟时间：{}秒 | 服务名称：{} | 端口：{} | 环境类型：{}",
                        registerDelay, registration.getServiceId(), serverPort, getApplicationContextType());

                // 按配置延迟指定时间后执行注册
                TimeUnit.SECONDS.sleep(registerDelay);
                serviceRegistry.register(registration);

                log.info("服务延迟注册完成 | 延迟时间：{}秒 | 服务名称：{} | 端口：{} | 环境类型：{}",
                        registerDelay, registration.getServiceId(), serverPort, getApplicationContextType());

            } catch (InterruptedException e) {
                log.error("服务延迟注册过程中被中断 | 服务名称：{}", registration.getServiceId(), e);
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                log.error("服务延迟注册失败 | 服务名称：{}", registration.getServiceId(), e);
            }
        }, "delay-register-thread").start();
    }

    /**
     * 根据ApplicationContext类型差异化获取服务端口
     * 优先级：Servlet容器端口 > Registration端口 > 环境变量端口 > Nacos配置端口
     *
     * @param event Web服务器初始化事件，用于兜底获取端口
     * @return 有效服务端口，无效时返回0
     */
    private int getServerPortByApplicationContext(WebServerInitializedEvent event) {
        // Servlet环境：优先从Servlet上下文获取端口
        if (applicationContext instanceof ServletWebServerApplicationContext servletContext) {
            int servletPort = servletContext.getWebServer().getPort();
            if (servletPort > 0) {
                log.debug("从ServletWebServerApplicationContext获取端口成功 | 端口：{}", servletPort);
                return servletPort;
            }
            // Servlet环境兜底：从事件对象获取端口
            if (event.getApplicationContext() instanceof ServletWebServerApplicationContext) {
                int eventPort = event.getWebServer().getPort();
                log.debug("从WebServerInitializedEvent(Servlet)获取端口 | 端口：{}", eventPort);
                return eventPort;
            }
        }

        // 响应式环境（网关）：优先从Registration获取已绑定端口
        if (applicationContext instanceof ReactiveWebServerApplicationContext) {
            if (registration.getPort() > 0) {
                log.debug("从Registration获取网关端口成功 | 端口：{}", registration.getPort());
                return registration.getPort();
            }
            // 响应式环境兜底：从环境变量解析端口
            String portStr = environment.getProperty("server.port", environment.getProperty("local.server.port", "0"));
            try {
                int reactivePort = Integer.parseInt(portStr);
                log.debug("从环境变量获取网关端口 | 端口：{}", reactivePort);
                return reactivePort;
            } catch (NumberFormatException e) {
                log.warn("解析网关端口失败 | 配置值：{}", portStr);
            }
        }

        // 最终兜底：从Nacos配置获取端口
        int nacosPort = nacosDiscoveryProperties.getPort();
        log.debug("从NacosDiscoveryProperties获取端口 | 端口：{}", nacosPort);
        return nacosPort;
    }

    /**
     * 获取ApplicationContext类型描述，用于日志输出
     *
     * @return 应用上下文类型描述字符串
     */
    private String getApplicationContextType() {
        if (applicationContext instanceof ServletWebServerApplicationContext) {
            return "ServletWebServerApplicationContext (Spring Boot Web)";
        } else if (applicationContext instanceof ReactiveWebServerApplicationContext) {
            return "ReactiveWebServerApplicationContext (Spring Cloud Gateway)";
        } else {
            return "Unknown ApplicationContext";
        }
    }
}