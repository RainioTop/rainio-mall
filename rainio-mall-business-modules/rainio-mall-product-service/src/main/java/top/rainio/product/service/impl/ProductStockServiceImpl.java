package top.rainio.product.service.impl;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import top.rainio.common.annotation.DistributedLock;
import top.rainio.common.exception.CommonException;
import top.rainio.product.entity.ProductStock;
import top.rainio.product.mapper.ProductStockMapper;
import top.rainio.product.service.ProductStockService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 极简商品库存表 服务实现类
 * </p>
 *
 * @author Rainio
 * @since 2026-02-08
 */
@Slf4j
@Service
public class ProductStockServiceImpl extends ServiceImpl<ProductStockMapper, ProductStock> implements ProductStockService {

    @Resource
    private ProductStockMapper productStockMapper;

    private static final String LOCK_KEY = "order:stock:deduct:#productId";

    @Override
    @Transactional
    @DistributedLock(lockKey = LOCK_KEY, waitTime = 5)
    public void deductStock(Long productId, Integer num) {
        ProductStock stock = productStockMapper.selectById(productId);
        if (stock.getStock() < num) {
            throw new CommonException("库存不足");
        }

        stock.setStock(stock.getStock() - num);
        productStockMapper.updateById(stock);
    }
}
