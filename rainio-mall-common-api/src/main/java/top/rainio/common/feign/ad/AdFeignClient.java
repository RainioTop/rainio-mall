package top.rainio.common.feign.ad;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import top.rainio.common.dto.ad.BmgCarouselDTO;
import top.rainio.common.result.Result;

@FeignClient("rainio-mall-ad-service")
public interface AdFeignClient {

    @GetMapping("/carousel/get/{id}")
    Result<BmgCarouselDTO> getOne(@PathVariable Integer id);

}
