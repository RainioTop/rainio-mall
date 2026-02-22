package top.rainio.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 商城用户表
 * </p>
 *
 * @author Rainio
 * @since 2026-02-05
 */
@Getter
@Setter
@ToString
@TableName("t_user")
@Accessors(chain = true)
@Schema(name = "User", description = "商城用户表")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID 主键（自增，分布式可替换为雪花算法）
     */
    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "用户ID 主键（自增，分布式可替换为雪花算法）")
    private Long id;

    /**
     * 登录名/用户名（唯一，支持手机号/自定义昵称登录）
     */
    @TableField("user_name")
    @Schema(description = "登录名/用户名（唯一，支持手机号/自定义昵称登录）")
    private String userName;

    /**
     * 登录密码（BCrypt/SHA256密文存储，不可明文）
     */
    @TableField("password")
    @Schema(description = "登录密码（BCrypt/SHA256密文存储，不可明文）")
    private String password;

    /**
     * 用户昵称（页面展示用，可修改）
     */
    @TableField("nick_name")
    @Schema(description = "用户昵称（页面展示用，可修改）")
    private String nickName;

    /**
     * 手机号（唯一，商城核心字段，用于登录/短信验证）
     */
    @TableField("phone")
    @Schema(description = "手机号（唯一，商城核心字段，用于登录/短信验证）")
    private String phone;

    /**
     * 用户头像（OSS/CDN地址，非必填）
     */
    @TableField("avatar")
    @Schema(description = "用户头像（OSS/CDN地址，非必填）")
    private String avatar;

    /**
     * 账号状态 1-正常 2-禁用 3-未激活
     */
    @TableField("status")
    @Schema(description = "账号状态 1-正常 2-禁用 3-未激活")
    private Byte status;

    /**
     * 逻辑删除 0-未删 1-已删（商城禁止物理删除）
     */
    @TableField("deleted")
    @Schema(description = "逻辑删除 0-未删 1-已删（商城禁止物理删除）")
    private Byte deleted;

    /**
     * 创建时间（自动填充）
     */
    @TableField("create_time")
    @Schema(description = "创建时间（自动填充）")
    private LocalDateTime createTime;

    /**
     * 更新时间（自动更新）
     */
    @TableField("update_time")
    @Schema(description = "更新时间（自动更新）")
    private LocalDateTime updateTime;
}
