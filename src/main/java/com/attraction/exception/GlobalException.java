package com.attraction.exception;

import com.attraction.constants.UserConstant;
import com.attraction.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
@Slf4j
public class GlobalException {

    private ResponseEntity<Result<?>> fail(HttpStatus status, String msg) {
        return ResponseEntity.status(status).body(Result.error(msg));
    }

    @ExceptionHandler(BaseException.class)
    public ResponseEntity<Result<?>> handleBase(BaseException ex) {
        return fail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<?>> handleValid(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldError() == null ? "参数校验失败" : ex.getBindingResult().getFieldError().getDefaultMessage();
        return fail(HttpStatus.BAD_REQUEST, msg);
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class, HttpMessageNotReadableException.class, IllegalArgumentException.class})
    public ResponseEntity<Result<?>> handleBadRequest(Exception ex) {
        return fail(HttpStatus.BAD_REQUEST, "请求参数格式错误");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Result<?>> handleNotFound(NoResourceFoundException ex) {
        return fail(HttpStatus.NOT_FOUND, "请求的接口不存在");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Result<?>> handleMethod(HttpRequestMethodNotSupportedException ex) {
        return fail(HttpStatus.METHOD_NOT_ALLOWED, "请求方法不支持");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<?>> handleOther(Exception ex) {
        log.error("系统未知异常", ex);
        return fail(HttpStatus.INTERNAL_SERVER_ERROR, UserConstant.UNKNOW_ERROR);
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<Result<?>> handleForbidden(ForbiddenException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Result.error(ex.getMessage()));
    }
}