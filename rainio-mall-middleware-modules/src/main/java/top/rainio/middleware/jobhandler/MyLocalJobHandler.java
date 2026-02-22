package top.rainio.middleware.jobhandler;

import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import top.rainio.common.dto.ad.BmgCarouselDTO;
import top.rainio.common.feign.ad.AdFeignClient;
import top.rainio.common.result.Result;

@Component
public class MyLocalJobHandler {

    @Resource
    private AdFeignClient adFeignClient;

    /**
     * 一个简单的本地任务
     */
    @XxlJob("demoJobHandler")
    public void demoJobHandler() throws Exception {
        // 可以通过 XxlJobHelper 获取任务参数和上下文
        String param = XxlJobHelper.getJobParam();
        XxlJobHelper.log("XXL-JOB, 开始执行本机服务任务，参数: {}", param);

        try {
            Result<BmgCarouselDTO> result = adFeignClient.getOne(1);
            BmgCarouselDTO data = result.getData();
            XxlJobHelper.log("广告服务调用 Result = {}", data);
            XxlJobHelper.log("XXL-JOB, 本机服务调用成功");
            XxlJobHelper.handleSuccess(); // 默认成功可不写
        } catch (Exception e) {
            XxlJobHelper.log("XXL-JOB, 任务失败: {}", e.getMessage());
            XxlJobHelper.handleFail(e.getMessage());
            throw e;
        }
    }

}