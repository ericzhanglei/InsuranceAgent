package com.insurance.clausegeneration.exception;

import com.insurance.clausegeneration.dto.ClauseGenerationResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    /**
     * 处理请求体解析异常
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ClauseGenerationResponse> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException e) {
        log.error("========== 请求体解析失败 ==========");
        log.error("异常消息: {}", e.getMessage());
        log.error("异常堆栈:", e);
        
        ClauseGenerationResponse errorResponse = new ClauseGenerationResponse();
        errorResponse.setStatus("ERROR");
        errorResponse.setClauseContent("请求体解析失败: " + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
    
    /**
     * 处理参数验证异常
     */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<ClauseGenerationResponse> handleValidationException(Exception e) {
        log.error("========== 参数验证失败 ==========");
        
        String errorMessage = "参数验证失败: ";
        if (e instanceof MethodArgumentNotValidException) {
            MethodArgumentNotValidException ex = (MethodArgumentNotValidException) e;
            errorMessage += ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        } else if (e instanceof BindException) {
            BindException ex = (BindException) e;
            errorMessage += ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        }
        
        log.error("验证错误: {}", errorMessage);
        
        ClauseGenerationResponse errorResponse = new ClauseGenerationResponse();
        errorResponse.setStatus("ERROR");
        errorResponse.setClauseContent(errorMessage);
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
    
    /**
     * 处理所有异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception e) {
        log.error("========== 全局异常处理器捕获异常 ==========");
        log.error("异常类型: {}", e.getClass().getName());
        log.error("异常消息: {}", e.getMessage());
        log.error("完整异常堆栈:", e);
        
        if (e.getCause() != null) {
            log.error("异常原因类型: {}", e.getCause().getClass().getName());
            log.error("异常原因消息: {}", e.getCause().getMessage());
            log.error("原因堆栈:", e.getCause());
        }
        
        // 打印所有堆栈信息
        StackTraceElement[] stackTrace = e.getStackTrace();
        if (stackTrace != null && stackTrace.length > 0) {
            log.error("异常发生位置: {}:{} - {}", 
                stackTrace[0].getClassName(), 
                stackTrace[0].getLineNumber(),
                stackTrace[0].getMethodName());
        }
        
        ClauseGenerationResponse errorResponse = new ClauseGenerationResponse();
        errorResponse.setStatus("ERROR");
        
        // 构建错误消息
        String errorMessage = "操作失败";
        if (e.getMessage() != null) {
            errorMessage += ": " + e.getMessage();
        } else {
            errorMessage += ": " + e.getClass().getSimpleName();
        }
        
        errorResponse.setClauseContent(errorMessage);
        
        // 如果是序列化相关错误，提供更详细的提示
        String exceptionName = e.getClass().getName().toLowerCase();
        String exceptionMessage = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
        if (exceptionName.contains("json") || exceptionName.contains("serializ") || 
            exceptionMessage.contains("json") || exceptionMessage.contains("serializ")) {
            errorResponse.setClauseContent("响应序列化失败: " + e.getMessage());
            log.error("检测到序列化错误，请检查响应对象结构");
        }
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}

