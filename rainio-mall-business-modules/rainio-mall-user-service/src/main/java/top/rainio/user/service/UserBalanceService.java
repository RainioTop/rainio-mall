package top.rainio.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import top.rainio.user.entity.UserBalance;

public interface UserBalanceService extends IService<UserBalance> {
    UserBalance getByUserId(Long userId);
}
