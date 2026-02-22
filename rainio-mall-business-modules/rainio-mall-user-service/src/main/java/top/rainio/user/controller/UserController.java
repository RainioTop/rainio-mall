package top.rainio.user.controller;

import cn.dev33.satoken.stp.StpUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.seata.spring.annotation.GlobalTransactional;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;
import top.rainio.common.dto.ad.BmgCarouselDTO;
import top.rainio.common.dto.user.UserDTO;
import top.rainio.common.dto.user.UserRegisterDTO;
import top.rainio.common.feign.ad.AdFeignClient;
import top.rainio.common.feign.middleware.FileOperateFeignClient;
import top.rainio.common.result.Result;
import top.rainio.user.convert.UserConverts;
import top.rainio.user.entity.User;
import top.rainio.user.service.impl.UserServiceImpl;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;


/**
 * <p>
 * 商城用户表 前端控制器
 * </p>
 *
 * @author Rainio
 * @since 2026-02-05
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserServiceImpl userService;

    @Resource
    private UserConverts.UserConvert userConvert;

    @Resource
    private UserConverts.UserRegisterConvert userRegisterConvert;

    @Resource
    private AdFeignClient adFeignClient;

    @Resource
    private FileOperateFeignClient fileOperateFeignClient;

    @Resource
    @Qualifier("feignAsyncExecutor")
    private Executor feignAsyncExecutor;

    @PostMapping("/register")
    public Result<String> register(@RequestBody UserRegisterDTO user) {
        return userService.register(userRegisterConvert.toSource(user));
    }

    @PostMapping("/login")
    public Result<String> login(@RequestParam String userName, @RequestParam String password) {
        return userService.login(userName, password);
    }

    @PostMapping("/logout")
    public Result<String> logout() {
        StpUtil.logout();
        return Result.success("退出登录成功");
    }

    @GetMapping("/get/{id}")
    public Result<UserDTO> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.fail("未找到该用户");
        }
        return Result.success(userConvert.toTarget(user));
    }

    @GlobalTransactional(name = "default_tx_group", rollbackFor = Exception.class)
    @PostMapping("/asyncProcess")
    public CompletableFuture<Result<Object>> asyncProcess() {
        // 1. 异步调用第一个接口，返回CompletableFuture<String>
        CompletableFuture<Result<String>> api1Future = CompletableFuture
                .supplyAsync(() -> {
                    log.debug("开始调用接口1：mockSlowProcessing");
                    return fileOperateFeignClient.mockSlowProcessing();
                }, feignAsyncExecutor)
                // 单个接口异常处理：返回兜底值，避免单个失败导致整体失败
                .exceptionally(ex -> {
                    log.error("接口1调用失败", ex);
                    return Result.fail();
                });

        // 2. 异步调用第二个接口，返回CompletableFuture<String>
        CompletableFuture<Result<String>> api2Future = CompletableFuture
                .supplyAsync(() -> {
                    log.debug("开始调用接口2：anotherSlowProcessing");
                    return fileOperateFeignClient.mockSlowProcessing();
                }, feignAsyncExecutor)
                .exceptionally(ex -> {
                    log.error("接口2调用失败", ex);
                    return Result.fail();
                });

        // 3. 等待两个接口都完成，统一设置超时（45秒）
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(api1Future, api2Future)
                .orTimeout(45, TimeUnit.SECONDS)
                .exceptionally(ex -> {
                    // 处理整体超时/异常
                    if (ex.getCause() instanceof TimeoutException) {
                        log.error("并行调用超时（45秒）", ex);
                        throw new RuntimeException("接口调用超时，请稍后重试");
                    }
                    log.error("并行调用异常", ex);
                    throw new RuntimeException("接口调用失败：" + ex.getMessage());
                });

        // 4. 所有任务完成后，提取两个接口的返回值
        return allFutures.thenApply(v -> {
            // getNow(Result.fail())：非阻塞获取结果，若任务未完成/失败则返回兜底值
            Result<String> api1Result = api1Future.getNow(Result.fail());
            Result<String> api2Result = api2Future.getNow(Result.fail());

            log.debug("接口1返回值：{}，接口2返回值：{}", api1Result, api2Result);
            return Result.success(String.format("接口1返回值：%s，接口2返回值：%s", api1Result, api2Result));
        });
    }

}
