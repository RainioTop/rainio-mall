package top.rainio.common.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

/**
 * 企业级通用返回结果状态码枚举
 * 核心设计：
 * 1. 前三位匹配HTTP状态码，后一位/多位做业务细分
 * 2. 区分：成功码、系统通用错误、参数校验错误、业务基础错误、服务端错误
 * 3. 业务模块扩展位：6xxx=广告 7xxx=商品 8xxx=订单 9xxx=用户 10xxx=购物车 11xxx=分类
 *
 * @author rainio
 * @since 2026-02-01
 */
@Getter
@Schema(description = "接口返回状态码枚举")
public enum ResultCode {

    // ====================== 成功状态码 ======================
    SUCCESS(200, "操作成功"),

    // ====================== 客户端通用错误（4xxx）======================
    BAD_REQUEST(400, "非法请求，请检查请求参数或方式"),
    PARAM_VALID_ERROR(4001, "参数校验失败，请检查入参"),
    UNAUTHORIZED(401, "未授权，请先登录"),
    FORBIDDEN(403, "权限不足，无法执行该操作"),
    NOT_FOUND(404, "请求资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方式不支持"),
    REPEAT_SUBMIT(4002, "请求重复提交，请稍后再试"),

    // ====================== 服务端通用错误（5xxx）======================
    INTERNAL_SERVER_ERROR(500, "服务器内部错误，请联系管理员"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用，请稍后再试"),
    REMOTE_CALL_ERROR(5005, "远程服务调用失败"),
    DB_OPERATE_ERROR(5006, "数据库操作失败"),
    JSON_OPERATE_ERROR(5006, "JSON操作失败"),


    // ====================== 业务基础错误（通用业务场景）======================
    BUSINESS_ERROR(5000, "业务操作失败"),
    DATA_EXIST_ERROR(5001, "数据已存在，无需重复创建"),
    DATA_NOT_EXIST_ERROR(5002, "查询数据为空"),
    DATA_RELATION_ERROR(5003, "数据存在关联关系，无法执行该操作"),
    OPERATION_TIMEOUT(5004, "操作超时，请稍后再试"),

    // 1. 广告模块（6xxx）
    AD_NOT_EXIST(6001, "广告不存在"),
    AD_STATUS_ERROR(6002, "广告状态异常，无法执行该操作"),
    AD_EXPIRED(6003, "广告已过期"),

    // 2. 商品模块（7xxx）
    GOODS_NOT_EXIST(7001, "商品不存在"),
    GOODS_STOCK_NOT_ENOUGH(7002, "商品库存不足"),
    GOODS_OFF_SHELF(7003, "商品已下架"),

    // 3. 订单模块（8xxx）
    ORDER_NOT_EXIST(8001, "订单不存在"),
    ORDER_STATUS_ERROR(8002, "订单状态异常，无法执行该操作"),
    ORDER_PAY_ERROR(8003, "订单支付失败"),
    ORDER_CANCEL_ERROR(8004, "订单取消失败"),

    // 4. 用户模块（9xxx）
    USER_NOT_EXIST(9001, "用户不存在"),
    USER_ACCOUNT_LOCKED(9002, "账号已被锁定"),
    USER_PASSWORD_ERROR(9003, "密码错误"),
    USER_PHONE_EXIST(9004, "手机号已被注册"),

    // 5. 购物车模块（10xxx）
    CART_NOT_EXIST(10001, "购物车记录不存在"),
    CART_GOODS_OFF_SHELF(10002, "购物车中商品已下架"),
    CART_GOODS_STOCK_NOT_ENOUGH(10003, "购物车中商品库存不足"),

    // 6. 分类模块（11xxx）
    CATEGORY_NOT_EXIST(11001, "分类不存在"),
    CATEGORY_HAS_CHILD(11002, "分类存在子分类，无法删除"),
    CATEGORY_HAS_GOODS(11003, "分类下存在商品，无法删除");

    @Schema(description = "接口返回状态码")
    private final Integer code;
    @Schema(description = "接口返回提示信息")
    private final String msg;

    ResultCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static ResultCode getByCode(Integer code) {
        return Arrays.stream(values()).filter(c -> c.getCode().equals(code)).findFirst().orElse(INTERNAL_SERVER_ERROR);
    }

    public boolean isSuccess() {
        return this == SUCCESS;
    }
}