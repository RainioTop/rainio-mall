package top.rainio.common.dto.ad;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 轮播图表
 * </p>
 *
 * @author Rainio
 * @since 2026-02-01
 */
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@Schema(name = "BmgCarousel", description = "轮播图表")
public class BmgCarouselDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @Schema(description = "主键id")
    private Integer id;

    /**
     * 轮播图
     */
    @Schema(description = "轮播图")
    private String carouselUrl;

    /**
     * 点击后的跳转地址(默认不跳转)
     */
    @Schema(description = "点击后的跳转地址(默认不跳转)")
    private String redirectUrl;

    /**
     * 排序值(字段越大越靠前)
     */
    @Schema(description = "排序值(字段越大越靠前)")
    private Integer carouselRank;

    /**
     * 创建者id
     */
    @Schema(description = "创建者id")
    private Integer createUser;

    /**
     * 修改者id
     */
    @Schema(description = "修改者id")
    private Integer updateUser;
}
