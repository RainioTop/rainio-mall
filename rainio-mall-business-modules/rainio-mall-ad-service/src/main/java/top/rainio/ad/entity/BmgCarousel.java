package top.rainio.ad.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;
import top.rainio.common.base.BaseEntity;

import java.io.Serializable;

/**
 * <p>
 * 轮播图表
 * </p>
 *
 * @author Rainio
 * @since 2026-02-01
 */
@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName("bmg_carousel")
@Schema(name = "BmgCarousel", description = "轮播图表")
public class BmgCarousel extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 轮播图
     */
    @TableField("carousel_url")
    @Schema(description = "轮播图")
    private String carouselUrl;

    /**
     * 点击后的跳转地址(默认不跳转)
     */
    @TableField("redirect_url")
    @Schema(description = "点击后的跳转地址(默认不跳转)")
    private String redirectUrl;

    /**
     * 排序值(字段越大越靠前)
     */
    @TableField("carousel_rank")
    @Schema(description = "排序值(字段越大越靠前)")
    private Integer carouselRank;

    /**
     * 创建者id
     */
    @TableField("create_user")
    @Schema(description = "创建者id")
    private Integer createUser;

    /**
     * 修改者id
     */
    @TableField("update_user")
    @Schema(description = "修改者id")
    private Integer updateUser;

}
