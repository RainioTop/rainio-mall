package top.rainio.common.aspect;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import top.rainio.common.annotation.DistributedLock;
import top.rainio.common.utils.DistributedLockUtils;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Aspect
@Component
@Order(Integer.MIN_VALUE)
@ConditionalOnClass(RedissonClient.class)
@ConditionalOnProperty(prefix = "redisson", name = {"mode"})
public class DistributedLockAspect {

    @Resource
    private DistributedLockUtils dLockUtils;

    // 定义切点：拦截所有带有@DistributedLock注解的方法
    @Pointcut("@annotation(top.rainio.common.annotation.DistributedLock)")
    public void DistributedLockPointcut() {
    }

    // 环绕通知：添加全维度计时统计
    @Around("DistributedLockPointcut()")
    public Object aroundDistributedLock(ProceedingJoinPoint joinPoint) {
        // ========== 1. 初始化基础信息和计时变量 ==========
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        DistributedLock distributedLock = method.getAnnotation(DistributedLock.class);
        String lockKey = distributedLock.lockKey();
        int waitTime = distributedLock.waitTime();

        Method targetMethod = signature.getMethod();
        List<String> parameters = Arrays.stream(targetMethod.getParameters()).map(Parameter::getName).toList();
        List<Object> args = Arrays.stream(joinPoint.getArgs()).toList();
        for (int i = 0; i < parameters.size(); i++) {
            lockKey = lockKey.replace("#" + parameters.get(i), args.get(i).toString());
        }

        return dLockUtils.executeWithLock(lockKey, waitTime, TimeUnit.SECONDS, () -> {
            try {
                return joinPoint.proceed(); // 执行目标方法并返回结果
            } catch (Throwable e) {
                throw new RuntimeException(e);
            }
        });
    }
}