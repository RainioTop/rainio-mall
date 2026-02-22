package top.rainio.middleware.controller;

import com.xxl.tool.id.UUIDTool;
import com.xxl.tool.io.FileTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import top.rainio.common.result.Result;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Slf4j
@RestController
public class FileOperateController {

    @PostMapping(value = "/fileUpload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<String> fileUpload(@RequestPart(value = "file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.fail("请选择要上传的文件");
        }

        try {
            String originalFilename = file.getOriginalFilename();
            String suffix = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".tmp";
            String uniqueFileName = UUIDTool.getSimpleUUID() + suffix;
            File targetFile = FileTool.createFile("D:\\" + uniqueFileName);  // 使用OSS
            file.transferTo(targetFile);
            return Result.success("文件上传成功", targetFile.getAbsolutePath());
        } catch (IOException e) {
            return Result.fail("文件上传失败：" + e.getMessage());
        }
    }

    @PostMapping(value = "/mockSlowProcessing")
    public Result<String> mockSlowProcessing() {
        log.info("开始长时间处理...");
        try {
            TimeUnit.SECONDS.sleep(30);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        log.info("结束长时间处理...");
        return Result.success("慢任务执行完成！");
    }

}
