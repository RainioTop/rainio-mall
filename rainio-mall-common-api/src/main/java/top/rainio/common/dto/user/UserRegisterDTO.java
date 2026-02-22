package top.rainio.common.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@ToString
@Accessors(chain = true)
@Schema(name = "User", description = "商城用户表")
public class UserRegisterDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID 主键（自增，分布式可替换为雪花算法）
     */
    @Schema(description = "用户ID 主键（自增，分布式可替换为雪花算法）")
    private Long id;

    /**
     * 登录名/用户名（唯一，支持手机号/自定义昵称登录）
     */
    @Schema(description = "登录名/用户名（唯一，支持手机号/自定义昵称登录）")
    private String userName;

    /**
     * 登录密码（BCrypt/SHA256密文存储，不可明文）
     */
    @Schema(description = "登录密码（BCrypt/SHA256密文存储，不可明文）")
    private String password;

    /**
     * 用户昵称（页面展示用，可修改）
     */
    @Schema(description = "用户昵称（页面展示用，可修改）")
    private String nickName;

    /**
     * 手机号（唯一，商城核心字段，用于登录/短信验证）
     */
    @Schema(description = "手机号（唯一，商城核心字段，用于登录/短信验证）")
    private String phone;

    /**
     * 用户头像（OSS/CDN地址，非必填）
     */
    @Schema(description = "用户头像（OSS/CDN地址，非必填）")
    private String avatar;
}
