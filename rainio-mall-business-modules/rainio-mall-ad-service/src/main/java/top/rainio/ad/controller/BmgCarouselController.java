package top.rainio.ad.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.*;
import top.rainio.ad.convert.BmgCarouselConvert;
import top.rainio.ad.entity.BmgCarousel;
import top.rainio.ad.service.BmgCarouselService;
import top.rainio.common.dto.ad.BmgCarouselDTO;
import top.rainio.common.result.Result;

import java.util.List;

/**
 * <p>
 * 轮播图表 前端控制器
 * </p>
 *
 * @author Rainio
 * @since 2026-02-01
 */
@RefreshScope
@RestController
@RequestMapping("/carousel")
public class BmgCarouselController {

    @Resource
    private BmgCarouselService bmgCarouselService;

    @Resource
    private BmgCarouselConvert bmgCarouselConvert;

    @Value("${server.port}")
    private Integer port;

    @Value("${logging.level.root}")
    private String logLevel;

    @GetMapping("/get/{id}")
    public Result<BmgCarouselDTO> getOne(@PathVariable Integer id) {
        BmgCarousel optById = bmgCarouselService.getBmgCarouselById(id);
        optById.setId(port);
        optById.setRedirectUrl(logLevel);
        return Result.success(bmgCarouselConvert.toTarget(optById));
    }

    @GetMapping("/listByPage")
    public Result<List<BmgCarouselDTO>> listByPage(@RequestParam Long pageIndex, @RequestParam Long pageSize) {
        Page<BmgCarousel> page = bmgCarouselService.page(new Page<>(pageIndex, pageSize));
        return Result.success(bmgCarouselConvert.toTargetList(page.getRecords()));
    }

    @GetMapping("/listAll")
    public Result<List<BmgCarouselDTO>> listAll() {
        List<BmgCarousel> optById = bmgCarouselService.list();
        return Result.success(bmgCarouselConvert.toTargetList(optById));
    }

    @PostMapping("/saveOrUpdate")
    public Result<String> saveOrUpdate(@RequestBody BmgCarouselDTO bmgCarouselDTO) {
        boolean success = bmgCarouselService.saveOrUpdate(bmgCarouselConvert.toSource(bmgCarouselDTO));
        if (!success) {
            return Result.fail("保存失败");
        }
        return Result.success("保存成功");
    }

    @PostMapping("/deleteById")
    public Result<String> deleteById(@RequestBody JsonNode jsonNode) {
        boolean success = bmgCarouselService.removeById(jsonNode.get("id").asInt());
        if (!success) {
            return Result.fail("删除失败");
        }
        return Result.success("删除成功");
    }

}
