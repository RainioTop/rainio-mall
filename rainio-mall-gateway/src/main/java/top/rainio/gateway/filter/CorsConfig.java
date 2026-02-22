package top.rainio.gateway.filter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

/**
 * 跨域配置类
 * <p>
 * 用于配置 Spring Cloud Gateway 的全局跨域访问规则
 *
 * @author your-company-name
 * @version 1.0.0
 * @since 2024-XX-XX
 */
@Configuration
public class CorsConfig {

    /**
     * 配置 CORS 过滤器
     * <p>
     * 设置允许的源、方法、头部等跨域访问参数
     *
     * @return CorsWebFilter 跨域过滤器
     */
    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOriginPattern("*");
        config.addAllowedMethod("*");
        config.addAllowedHeader("*");
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsWebFilter(source);
    }
}