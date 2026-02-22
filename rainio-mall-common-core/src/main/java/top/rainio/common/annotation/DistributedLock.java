package top.rainio.common.annotation;


import java.lang.annotation.*;

/**
 * 自定义日志注解，标记需要切面增强的方法
 */
@Target(ElementType.METHOD) // 注解仅作用于方法
@Retention(RetentionPolicy.RUNTIME) // 运行时保留，允许反射获取
@Documented // 生成文档时包含该注解
public @interface DistributedLock {

    String lockKey() default "";

    int waitTime() default 3;
}
