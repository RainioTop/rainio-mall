package top.rainio.common.config;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.core.ReactorLoadBalancer;
import org.springframework.cloud.loadbalancer.core.RoundRobinLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

public class LoadBalanceConfig {

    /**
     * 配置随机负载均衡策略（同步，适配RestTemplate）
     * 替换默认的轮询策略，仅对cloud-payment-service生效
     */
    @Bean
    public ReactorLoadBalancer<ServiceInstance> loadBalancer(Environment environment, LoadBalancerClientFactory loadBalancerClientFactory) {
        // 获取当前服务名（由LoadBalancerClientFactory自动注入）
        String serviceName = environment.getProperty(LoadBalancerClientFactory.PROPERTY_NAME);
        // RoundRobinLoadBalancer -- 轮询负载均衡器； RandomLoadBalancer -- 随机负载均衡器；
        return new RoundRobinLoadBalancer(loadBalancerClientFactory.getLazyProvider(serviceName, ServiceInstanceListSupplier.class), serviceName);
        // return new RandomLoadBalancer(loadBalancerClientFactory.getLazyProvider(serviceName, ServiceInstanceListSupplier.class), serviceName);
    }

}
