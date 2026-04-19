package vip.xialei.ai.model.dto;

import java.io.Serializable;
import vip.xialei.ai.exception.ErrorCode;

/**
 * 统一响应格式
 */
public class Result<T> implements Serializable {

    private String code;
    private String message;
    private T data;

    public Result() {
    }

    public Result(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public Result(String code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> success() {
        return new Result<>("0", "操作成功");
    }

    public static <T> Result<T> success(T data) {
        return new Result<>("0", "操作成功", data);
    }

    public static <T> Result<T> success(String message, T data) {
        return new Result<>("0", message, data);
    }

    public static <T> Result<T> error(ErrorCode errorCode) {
        return new Result<>(errorCode.getCode(), errorCode.getMessage());
    }

    public static <T> Result<T> error(ErrorCode errorCode, String message) {
        return new Result<>(errorCode.getCode(), message);
    }

    public static <T> Result<T> error(String code, String message) {
        return new Result<>(code, message);
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
