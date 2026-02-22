package top.rainio.common.exception;

import top.rainio.common.result.ResultCode;
import lombok.Getter;

/**
 * 全局通用自定义异常
 * 适用于项目中所有非系统级、业务相关的异常场景
 * 与ResultCode枚举联动，统一错误码和错误信息
 */
@Getter // 提供getter，全局处理器可获取异常中的错误码和信息
public class CommonException extends RuntimeException {

    /**
     * 错误码枚举（核心），关联统一返回结果的错误码
     */
    private final ResultCode resultCode;

    /**
     * 扩展错误信息（可选），用于补充具体的异常详情（如参数名、业务ID）
     */
    private final String detailMessage;

    // ==================== 构造器：按需提供，满足不同使用场景 ====================

    /**
     * 基础构造器：仅传入错误码枚举（使用枚举默认的错误信息）
     * 最常用场景：直接复用枚举中定义的标准异常
     *
     * @param resultCode 错误码枚举
     */
    public CommonException(ResultCode resultCode) {
        super(resultCode.getMsg()); // 父类message存枚举默认信息
        this.resultCode = resultCode;
        this.detailMessage = null;
    }

    /**
     * 扩展构造器：错误码枚举 + 自定义详情信息
     * 场景：需要补充具体的异常细节，如「参数id不能为空」「商品ID:123不存在」
     *
     * @param resultCode    错误码枚举
     * @param detailMessage 自定义详情信息
     */
    public CommonException(ResultCode resultCode, String detailMessage) {
        super(String.format("%s：%s", resultCode.getMsg(), detailMessage));
        this.resultCode = resultCode;
        this.detailMessage = detailMessage;
    }

    /**
     * 高级构造器：错误码枚举 + 自定义详情 + 根因异常
     * 场景：包装底层异常（如数据库、第三方调用异常），保留堆栈，便于排查
     *
     * @param resultCode    错误码枚举
     * @param detailMessage 自定义详情信息
     * @param cause         根因异常（如SQLException、IOException）
     */
    public CommonException(ResultCode resultCode, String detailMessage, Throwable cause) {
        super(String.format("%s：%s", resultCode.getMsg(), detailMessage), cause);
        this.resultCode = resultCode;
        this.detailMessage = detailMessage;
    }

    /**
     * 简化构造器：仅自定义信息（默认使用业务错误码）
     * 场景：快速抛出无标准枚举的临时业务异常
     *
     * @param detailMessage 自定义业务异常信息
     */
    public CommonException(String detailMessage) {
        super(detailMessage);
        this.resultCode = ResultCode.BUSINESS_ERROR; // 关联通用业务错误码
        this.detailMessage = detailMessage;
    }
}