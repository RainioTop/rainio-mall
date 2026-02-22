package top.rainio.common.exception.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import top.rainio.common.exception.CommonException;
import top.rainio.common.result.Result;
import top.rainio.common.result.ResultCode;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    /**
     * 处理所有未自定义捕获的异常（最终兜底，防止返回非Result格式）
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleGlobalException(Exception e) {
        if (e instanceof CommonException) {
            return Result.fail(e.getMessage());
        }
        log.error("服务器内部未知异常：", e);
        return Result.fail(ResultCode.INTERNAL_SERVER_ERROR);
    }
}
