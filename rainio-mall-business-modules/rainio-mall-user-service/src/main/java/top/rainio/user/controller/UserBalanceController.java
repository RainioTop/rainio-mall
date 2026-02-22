package top.rainio.user.controller;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.rainio.common.result.Result;
import top.rainio.user.entity.UserBalance;
import top.rainio.user.service.UserBalanceService;

@RestController
@RequestMapping("balance")
public class UserBalanceController {

    @Resource
    private UserBalanceService userBalanceService;

    @GetMapping("/get/{userId}")
    public Result<UserBalance> getByUserId(@PathVariable Long userId) {
        return Result.success(userBalanceService.getByUserId(userId));
    }

}
