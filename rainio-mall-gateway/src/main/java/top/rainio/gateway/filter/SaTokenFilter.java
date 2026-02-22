package top.rainio.gateway.filter;

import cn.dev33.satoken.reactor.context.SaReactorSyncHolder;
import cn.dev33.satoken.stp.StpUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import top.rainio.common.result.Result;
import top.rainio.common.result.ResultCode;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Data
@Slf4j
@Component
@RefreshScope
@ConfigurationProperties(prefix = "sa-token")
public class SaTokenFilter implements WebFilter {

    private List<String> excludePath = new ArrayList<>();

    @Override
    public @NonNull Mono<Void> filter(@NonNull ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        String requestPath = exchange.getRequest().getPath().value();
        // 匹配放行集合中的任意路径，直接放行
        if (excludePath.contains(requestPath)) {
            return chain.filter(exchange);
        }
        try {
            // 判断登录状态和权限
            SaReactorSyncHolder.setContext(exchange);
            if (!StpUtil.isLogin() || !StpUtil.hasRole("admin")) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
                return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(
                        Result.fail(ResultCode.UNAUTHORIZED).toString().getBytes(StandardCharsets.UTF_8)
                )));
            }

            return chain.filter(exchange);
        } finally {
            SaReactorSyncHolder.clearContext();
        }
    }

}
