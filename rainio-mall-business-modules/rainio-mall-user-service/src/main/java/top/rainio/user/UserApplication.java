package top.rainio.user;

import com.alicp.jetcache.anno.config.EnableMethodCache;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import top.rainio.common.feign.FeignClientMarker;

@SpringBootApplication
@MapperScan("top.rainio.*.mapper")
@ComponentScan(basePackages = "top.rainio")
@EnableMethodCache(basePackages = "top.rainio")
@EnableFeignClients(basePackageClasses = FeignClientMarker.class)
public class UserApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserApplication.class, args);
    }

}
