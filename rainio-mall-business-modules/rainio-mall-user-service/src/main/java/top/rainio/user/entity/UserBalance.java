package top.rainio.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户余额表（抢购场景核心，乐观锁控制并发扣减）
 * </p>
 *
 * @author Rainio
 * @since 2026-02-08
 */
@Getter
@Setter
@ToString
@TableName("t_user_balance") // 统一前缀t_，和t_user保持命名规范
@Accessors(chain = true)
@Schema(name = "UserBalance", description = "用户余额表")
public class UserBalance implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID（自增，分布式场景可替换为雪花算法）
     */
    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 用户ID（关联t_user.id，外键逻辑）
     */
    @TableField("user_id")
    @Schema(description = "用户ID（关联用户表）")
    private Long userId;

    /**
     * 可用余额（保留2位小数，抢购扣减核心字段）
     */
    @TableField("balance")
    @Schema(description = "可用余额（单位：元，保留2位小数）")
    private BigDecimal balance;

    /**
     * 乐观锁版本号（防并发扣减余额，每次更新+1）
     */
    @Version
    @TableField("version")
    @Schema(description = "乐观锁版本号（并发控制核心）")
    private Integer version;

    /**
     * 逻辑删除 0-未删 1-已删（和用户表保持一致，禁止物理删除）
     */
    @TableField("deleted")
    @Schema(description = "逻辑删除 0-未删 1-已删")
    private Byte deleted;

    /**
     * 创建时间（自动填充）
     */
    @TableField("create_time")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 更新时间（自动更新）
     */
    @TableField("update_time")
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}