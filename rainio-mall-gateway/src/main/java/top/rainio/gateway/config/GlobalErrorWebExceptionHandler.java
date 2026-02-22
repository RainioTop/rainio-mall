package top.rainio.gateway.config;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import top.rainio.common.result.Result;
import top.rainio.common.result.ResultCode;

import java.nio.charset.StandardCharsets;


@Slf4j
@Component
@Order(-1) // 优先级最高，覆盖默认的异常处理器
public class GlobalErrorWebExceptionHandler implements ErrorWebExceptionHandler {

    @Resource
    private ObjectMapper objectMapper;

    @Override
    public @NonNull Mono<Void> handle(ServerWebExchange exchange, @NonNull Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();
        // 避免响应重复提交
        if (response.isCommitted()) {
            return Mono.error(ex);
        }

//        log.error("全局异常处理-服务不可用，traceId：{}，请求路径：{}，请求方法：{}，客户端IP：{}，请求参数：{}",
//                MDC.get("traceId"), // 分布式链路追踪ID（企业必加）
//                exchange.getRequest().getPath(),
//                exchange.getRequest().getMethodValue(),
//                getClientIp(exchange),
//                getRequestParam(exchange), // 请求参数（GET/POST简化版）
//                ex);
        log.error("全局异常处理-服务不可用", ex);

        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        response.setStatusCode(HttpStatus.SERVICE_UNAVAILABLE);
        DataBufferFactory bufferFactory = response.bufferFactory();
        try {
            String jsonStr = objectMapper.writeValueAsString(Result.fail(ResultCode.SERVICE_UNAVAILABLE));
            DataBuffer buffer = bufferFactory.wrap(jsonStr.getBytes(StandardCharsets.UTF_8));
            return response.writeWith(Mono.just(buffer));
        } catch (Exception e) {
            DataBuffer buffer = bufferFactory.wrap(Result.fail(ResultCode.INTERNAL_SERVER_ERROR).toString().getBytes(StandardCharsets.UTF_8));
            return response.writeWith(Mono.just(buffer));
        }
    }

}