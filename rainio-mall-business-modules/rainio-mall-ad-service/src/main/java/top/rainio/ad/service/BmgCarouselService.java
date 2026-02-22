package top.rainio.ad.service;

import top.rainio.ad.entity.BmgCarousel;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 轮播图表 服务类
 * </p>
 *
 * @author Rainio
 * @since 2026-02-01
 */
public interface BmgCarouselService extends IService<BmgCarousel> {

    BmgCarousel getBmgCarouselById(Integer id);

    boolean removeById(Integer id);
}
