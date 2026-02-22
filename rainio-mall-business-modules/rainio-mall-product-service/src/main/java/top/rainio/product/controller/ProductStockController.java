package top.rainio.product.controller;

import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import top.rainio.common.result.Result;
import top.rainio.product.entity.ProductStock;
import top.rainio.product.service.ProductStockService;

import java.math.BigDecimal;

/**
 * <p>
 * 极简商品库存表 前端控制器
 * </p>
 *
 * @author Rainio
 * @since 2026-02-08
 */
@RestController
@RequestMapping("/product-stock")
public class ProductStockController {

    @Resource
    private ProductStockService productStockService;

    @Value("${server.port}")
    private Integer port;

    @GetMapping("/get/{productId}")
    public Result<ProductStock> getPriceByProductId(@PathVariable Long productId) {
        return Result.success(productStockService.getById(productId));
    }

    @PostMapping("/deductStock")
    public Result<String> deductStock(@RequestParam Long productId, @RequestParam Integer num) {
        productStockService.deductStock(productId, num);
        return Result.success("购买成功" + port);
    }

}
