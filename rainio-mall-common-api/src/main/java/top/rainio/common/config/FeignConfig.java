package top.rainio.common.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {
//    @Bean
//    public Retryer retryer() {
//        // 注意：第二个参数是maxPeriod（最大间隔，单位ms），你之前写的1会导致间隔仅1ms，建议修正为1000
//        return new Retryer.Default(100, 1000, 3); // 初始100ms，最大1s，最多3次尝试（含首次）
////        return Retryer.NEVER_RETRY;
//    }
//
//    @Bean
//    Logger.Level feignLoggerLevel() {
//        return Logger.Level.FULL;
//    }
}
