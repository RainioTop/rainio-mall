package top.rainio.user.service;

import top.rainio.common.dto.user.UserDTO;
import top.rainio.common.result.Result;
import top.rainio.user.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 商城用户表 服务类
 * </p>
 *
 * @author Rainio
 * @since 2026-02-05
 */
public interface UserService extends IService<User> {

    Result<String> login(String userName, String password);

    Result<String> register(User user);

    User getById(Integer id);
}
