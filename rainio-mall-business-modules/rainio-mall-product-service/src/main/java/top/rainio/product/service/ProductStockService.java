package top.rainio.product.service;

import top.rainio.product.entity.ProductStock;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 极简商品库存表 服务类
 * </p>
 *
 * @author Rainio
 * @since 2026-02-08
 */
public interface ProductStockService extends IService<ProductStock> {

    void deductStock(Long productId, Integer num);
}
