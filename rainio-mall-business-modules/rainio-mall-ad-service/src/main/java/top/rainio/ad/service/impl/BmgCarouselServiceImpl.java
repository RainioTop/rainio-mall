package top.rainio.ad.service.impl;

import com.alicp.jetcache.anno.CacheInvalidate;
import com.alicp.jetcache.anno.CacheType;
import com.alicp.jetcache.anno.CacheUpdate;
import com.alicp.jetcache.anno.Cached;
import com.xxl.tool.id.SnowflakeIdTool;
import jakarta.annotation.Resource;
import top.rainio.ad.entity.BmgCarousel;
import top.rainio.ad.mapper.BmgCarouselMapper;
import top.rainio.ad.service.BmgCarouselService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Optional;

/**
 * <p>
 * 轮播图表 服务实现类
 * </p>
 *
 * @author Rainio
 * @since 2026-02-01
 */
@Service
public class BmgCarouselServiceImpl extends ServiceImpl<BmgCarouselMapper, BmgCarousel> implements BmgCarouselService {

    @Resource
    private SnowflakeIdTool snowflakeIdTool;

    @Override
    @Cached(name = "bmgCarousel:", key = "#id", expire = 3600, cacheType = CacheType.BOTH, syncLocal = true)
    public BmgCarousel getBmgCarouselById(Integer id) {
        Optional<BmgCarousel> optById = super.getOptById(id);
        return optById.orElse(new BmgCarousel());
    }

    @Override
    @CacheUpdate(name = "bmgCarousel:", key = "#entity.id", value = "#entity")
    public boolean saveOrUpdate(BmgCarousel entity) {
        return super.saveOrUpdate(entity);
    }

    @Override
    @CacheInvalidate(name = "bmgCarousel:", key = "#entity.id")
    public boolean removeById(Integer id) {
        return super.removeById(id);
    }

}
