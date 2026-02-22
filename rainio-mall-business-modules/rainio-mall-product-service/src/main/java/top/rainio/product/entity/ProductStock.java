package top.rainio.product.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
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
 * 极简商品库存表
 * </p>
 *
 * @author Rainio
 * @since 2026-02-08
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@TableName("product_stock")
@Schema(name = "ProductStock", description = "极简商品库存表")
public class ProductStock implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID 主键（自增，分布式可替换为雪花算法）
     */
    @TableId("id")
    @Schema(description = "商品ID（主键）")
    private Long id;

    /**
     * 剩余库存
     */
    @TableField("stock")
    @Schema(description = "剩余库存")
    private Integer stock;

    /**
     * 剩余库存
     */
    @TableField("price")
    @Schema(description = "商品价格（单位：元，保留2位小数）")
    private BigDecimal price;

    /**
     * 乐观锁版本号，防超卖
     */
//    @Version
    @TableField("version")
    @Schema(description = "乐观锁版本号，防超卖")
    private Integer version;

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
