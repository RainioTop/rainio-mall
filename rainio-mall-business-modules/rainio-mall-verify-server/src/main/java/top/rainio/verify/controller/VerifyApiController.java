package top.rainio.verify.controller;

import jakarta.annotation.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import top.rainio.common.dto.ad.BmgCarouselDTO;
import top.rainio.common.feign.ad.AdFeignClient;
import top.rainio.common.feign.middleware.FileOperateFeignClient;
import top.rainio.common.result.Result;

@RestController
@RequestMapping("/verify")
public class VerifyApiController {

    @Resource
    private AdFeignClient adFeignClient;

    @Resource
    private FileOperateFeignClient fileOperateFeignClient;

    @GetMapping("/get/{id}")
    public Result<BmgCarouselDTO> getById(@PathVariable Integer id) {
        return adFeignClient.getOne(id);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<String> upload(@RequestPart("file") MultipartFile file) {
        return fileOperateFeignClient.fileUpload(file);
    }

}
