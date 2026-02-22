package top.rainio.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xxl.tool.id.SnowflakeIdTool;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import top.rainio.common.exception.CommonException;
import top.rainio.common.result.Result;
import top.rainio.common.result.ResultCode;
import top.rainio.common.utils.CryptoUtils;
import top.rainio.user.entity.User;
import top.rainio.user.mapper.UserMapper;
import top.rainio.user.service.UserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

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
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Resource
    private SnowflakeIdTool snowflakeIdTool;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Override
    public Result<String> login(String userName, String password) {
        QueryWrapper<User> eq = new QueryWrapper<User>().eq("user_name", userName);
        Optional<User> userOpt = Optional.ofNullable(this.getOne(eq));
        return userOpt.map(u -> {
            Result<String> result;
            if (!passwordEncoder.matches(password, u.getPassword())) {
                result = Result.fail(ResultCode.USER_NOT_EXIST);
            } else {
                StpUtil.login(String.format("%s###%s", u.getId(), u.getUserName()));
                StpUtil.getSession().setLoginType("admin");
                result = Result.success(StpUtil.getTokenValue());
            }
            return result;
        }).orElseGet(() -> Result.fail(ResultCode.USER_NOT_EXIST));
    }

    @Override
    public Result<String> register(User user) {
        long id = snowflakeIdTool.nextId();
        user.setId(id);
        try {
            user.setPhone(CryptoUtils.aesGcmEncrypt(user.getPhone(), CryptoUtils.AES_KEY, CryptoUtils.GCM_IV));
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } catch (Exception e) {
            throw new CommonException("手机号或密码不符合要求");
        }
        if (this.save(user)) {
            return Result.success("注册成功");
        }
        return Result.fail();
    }

    @Override
    public User getById(Integer id) {
        User user = super.getById(id);
        if (user == null) {
            return null;
        }

        try {
            user.setPhone(CryptoUtils.aesGcmDecrypt(user.getPhone(), CryptoUtils.AES_KEY, CryptoUtils.GCM_IV));
        } catch (Exception e) {
            log.error("用户{}，手机号格式转换错误", id, e);
            user.setPhone("");
        }
        return user;
    }

}
