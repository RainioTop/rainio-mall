package top.rainio.middleware;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import top.rainio.common.feign.FeignClientMarker;

@SpringBootApplication
@ComponentScan("top.rainio")
@EnableFeignClients(basePackageClasses = FeignClientMarker.class)
public class MiddlewareApplication {

    public static void main(String[] args) {
        SpringApplication.run(MiddlewareApplication.class, args);
    }

}
