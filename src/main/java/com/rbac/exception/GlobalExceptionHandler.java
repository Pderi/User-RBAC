package com.rbac.exception;

import com.rbac.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.Set;

/**
 * 全局异常处理器
 * 
 * @author System
 * @since 2024-01-01
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  /**
   * 业务异常
   */
  @ExceptionHandler(BusinessException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public Result<Void> handleBusinessException(BusinessException e) {
    log.warn("业务异常: {}", e.getMessage());
    return Result.error(e.getCode(), e.getMessage());
  }

  /**
   * 参数校验异常
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public Result<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
    log.warn("参数校验异常: {}", e.getMessage());
    FieldError fieldError = e.getBindingResult().getFieldError();
    String message = fieldError != null ? fieldError.getDefaultMessage() : "参数校验失败";
    return Result.error(400, message);
  }

  /**
   * 参数绑定异常
   */
  @ExceptionHandler(BindException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public Result<Void> handleBindException(BindException e) {
    log.warn("参数绑定异常: {}", e.getMessage());
    FieldError fieldError = e.getBindingResult().getFieldError();
    String message = fieldError != null ? fieldError.getDefaultMessage() : "参数绑定失败";
    return Result.error(400, message);
  }

  /**
   * 约束违反异常
   */
  @ExceptionHandler(ConstraintViolationException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public Result<Void> handleConstraintViolationException(ConstraintViolationException e) {
    log.warn("约束违反异常: {}", e.getMessage());
    Set<ConstraintViolation<?>> violations = e.getConstraintViolations();
    String message = violations.isEmpty() ? "约束违反" : violations.iterator().next().getMessage();
    return Result.error(400, message);
  }

  /**
   * 认证异常
   */
  @ExceptionHandler(AuthenticationException.class)
  @ResponseStatus(HttpStatus.UNAUTHORIZED)
  public Result<Void> handleAuthenticationException(AuthenticationException e) {
    log.warn("认证异常: {}", e.getMessage());
    return Result.error(401, "认证失败");
  }

  /**
   * 凭证错误异常
   */
  @ExceptionHandler(BadCredentialsException.class)
  @ResponseStatus(HttpStatus.UNAUTHORIZED)
  public Result<Void> handleBadCredentialsException(BadCredentialsException e) {
    log.warn("凭证错误: {}", e.getMessage());
    return Result.error(401, "用户名或密码错误");
  }

  /**
   * 访问拒绝异常
   */
  @ExceptionHandler(AccessDeniedException.class)
  @ResponseStatus(HttpStatus.FORBIDDEN)
  public Result<Void> handleAccessDeniedException(AccessDeniedException e) {
    log.warn("访问拒绝: {}", e.getMessage());
    return Result.error(403, "无此权限");
  }

  /**
   * 其他异常
   */
  @ExceptionHandler(Exception.class)
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  public Result<Void> handleException(Exception e) {
    log.error("系统异常: ", e);
    return Result.error(500, "系统异常，请联系管理员");
  }
}
