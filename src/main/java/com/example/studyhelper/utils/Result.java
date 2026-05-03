package com.example.studyhelper.utils;

import com.example.studyhelper.common.ResultCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.function.Consumer;
import java.util.function.Supplier;

@Data
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Result<T> {

    private int code;
    private String message;
    private T data;

    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCode.SUCCESS, "success", data);
    }

    public static <T> Result<T> success(String message, T data) {
        return new Result<>(ResultCode.SUCCESS, message, data);
    }

    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }

    public static <T> Result<T> of(Supplier<T> supplier) {
        return success(supplier.get());
    }

    public static <T> Result<T> ok(String message, Supplier<T> supplier) {
        return success(message, supplier.get());
    }

    public static Result<Void> run(String successMsg, Runnable action) {
        action.run();
        return success(successMsg, null);
    }

    public boolean isSuccess() {
        return code == ResultCode.SUCCESS;
    }
}
