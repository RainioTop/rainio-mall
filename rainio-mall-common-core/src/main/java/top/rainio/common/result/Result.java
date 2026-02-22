package top.rainio.common.result;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 全局泛型版统一返回结果类
 * 所有接口统一返回此对象，规范前后端交互格式，配合ResultCode枚举使用
 * 泛型设计保证数据类型安全，避免Object强转问题
 *
 * @param <T> 接口返回的业务数据类型（对象/集合/基本类型/分页对象等）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "全局泛型版统一返回结果")
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态码：参考ResultCode枚举的code值，200为成功，其他为失败
     */
    @Schema(description = "返回状态码，200表示操作成功，其余为错误码")
    private Integer code;

    /**
     * 提示信息：默认使用ResultCode的msg，可自定义更精准的提示语
     */
    @Schema(description = "返回提示信息，前端可直接用于页面弹窗/Toast提示")
    private String msg;

    /**
     * 业务数据：泛型接收，匹配所有返回数据类型，无数据时为null
     */
    @Schema(description = "返回业务数据，无数据时为null")
    private T data;

    /**
     * 接口调用时间：毫秒级时间戳，默认赋值当前系统时间，前端可自由转换格式
     */
    @Schema(description = "接口调用时间（毫秒级时间戳）", example = "1738426052000")
    private Long timestamp;

    // ====================== 成功返回 - 快捷方法（核心）=====================

    /**
     * 成功：无业务数据返回（如新增/修改/删除接口），自动赋值当前时间戳
     */
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.SUCCESS.getCode());
        result.setMsg(ResultCode.SUCCESS.getMsg());
        result.setData(null);
        result.setTimestamp(System.currentTimeMillis()); // 赋值当前时间戳
        return result;
    }

    /**
     * 成功：带业务数据返回（如查询单条/列表/分页接口），自动赋值当前时间戳
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.SUCCESS.getCode());
        result.setMsg(ResultCode.SUCCESS.getMsg());
        result.setData(data);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    /**
     * 成功：自定义成功提示语 + 业务数据，自动赋值当前时间戳
     */
    public static <T> Result<T> success(String msg, T data) {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.SUCCESS.getCode());
        result.setMsg(msg);
        result.setData(data);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    // ====================== 失败返回 - 快捷方法（全场景覆盖）=====================

    /**
     * 失败：直接使用ResultCode枚举，自动赋值当前时间戳
     */
    public static <T> Result<T> fail(ResultCode resultCode) {
        Result<T> result = new Result<>();
        result.setCode(resultCode.getCode());
        result.setMsg(resultCode.getMsg());
        result.setData(null);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    /**
     * 失败：ResultCode枚举 + 自定义提示语，自动赋值当前时间戳
     */
    public static <T> Result<T> fail(ResultCode resultCode, String msg) {
        Result<T> result = new Result<>();
        result.setCode(resultCode.getCode());
        result.setMsg(msg);
        result.setData(null);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    /**
     * 失败：通用失败，自动赋值当前时间戳
     */
    public static <T> Result<T> fail() {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.BUSINESS_ERROR.getCode());
        result.setMsg(ResultCode.BUSINESS_ERROR.getMsg());
        result.setData(null);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    /**
     * 失败：自定义通用失败提示语，自动赋值当前时间戳
     */
    public static <T> Result<T> fail(String msg) {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.BUSINESS_ERROR.getCode());
        result.setMsg(msg);
        result.setData(null);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }

    // ====================== 扩展方法：快速判断请求是否成功 ======================

    /**
     * 判断当前请求是否操作成功
     */
    @Schema(hidden = true)
    public boolean isSuccess() {
        return ResultCode.SUCCESS.getCode().equals(this.code);
    }

    @Override
    public String toString() {
        return String.format("{\"code\":%s,\"msg\":\"%s\",\"data\":%s,\"timestamp\":%s}",
                code == null ? ResultCode.INTERNAL_SERVER_ERROR : code, msg == null ? "" : msg,
                data == null ? "" : data, timestamp == null ? System.currentTimeMillis() : timestamp
        );
    }

}