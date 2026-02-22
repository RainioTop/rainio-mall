package top.rainio.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxl.tool.id.SnowflakeIdTool;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import top.rainio.common.exception.CommonException;
import top.rainio.common.result.Result;
import top.rainio.common.result.ResultCode;
import top.rainio.common.utils.CryptoUtils;
import top.rainio.user.entity.User;
import top.rainio.user.entity.UserBalance;
import top.rainio.user.mapper.UserBalanceMapper;
import top.rainio.user.mapper.UserMapper;
import top.rainio.user.service.UserBalanceService;
import top.rainio.user.service.UserService;

import java.util.Optional;

/**
 * <p>
 * 商城用户表 服务实现类
 * </p>
 *
 * @author Rainio
 * @since 2026-02-05
 */
@Slf4j
@Service
public class UserBalanceServiceImpl extends ServiceImpl<UserBalanceMapper, UserBalance> implements UserBalanceService {

    @Resource
    private UserBalanceMapper userBalanceMapper;

    @Override
    public UserBalance getByUserId(Long userId) {
        QueryWrapper<UserBalance> eq = new QueryWrapper<UserBalance>().eq("user_id", userId);
        return userBalanceMapper.selectOne(eq);
    }
}
