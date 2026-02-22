package top.rainio.common.feign.middleware;

import feign.Request;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import top.rainio.common.result.Result;

import java.time.Duration;

@FeignClient(value = "rainio-mall-middleware-service", configuration = FileOperateFeignClient.MiddlewareFeignConfig.class)
public interface FileOperateFeignClient {
    @PostMapping(value = "/fileUpload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Result<String> fileUpload(@RequestPart(value = "file") MultipartFile file);

    @PostMapping(value = "/mockSlowProcessing")
    Result<String> mockSlowProcessing();

    /**
     * Feign 客户端的中间件配置类。
     * 用于自定义 Feign 请求的全局选项，例如连接超时、读取超时等。
     */
    class MiddlewareFeignConfig {

        /**
         * 配置 Feign 请求的全局选项（Request.Options）。
         *
         * <p>该 Bean 会覆盖 Feign 默认的请求超时设置：
         * - 连接超时（connectTimeout）：1 分钟
         * - 读取超时（readTimeout）：1 分钟
         * - 是否启用重定向（followRedirects）：true（允许自动跟随 HTTP 重定向）
         *
         * <p>注意：Duration.ofMinutes(1) 表示 60 秒。在高延迟或大负载场景下，
         * 可根据实际需求调整超时时间。
         *
         * @return 配置好的 Request.Options 实例
         */
        @Bean
        public Request.Options options() {
            return new Request.Options(
                    Duration.ofSeconds(30), // 连接超时时间
                    Duration.ofSeconds(30), // 读取超时时间
                    true                   // 是否自动跟随重定向
            );
        }
    }

}
