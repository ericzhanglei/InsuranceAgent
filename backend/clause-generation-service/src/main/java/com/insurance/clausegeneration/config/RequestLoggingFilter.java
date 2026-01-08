package com.insurance.clausegeneration.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 请求日志过滤器
 */
@Component
@Slf4j
public class RequestLoggingFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                   FilterChain filterChain) throws ServletException, IOException {
        String requestURI = request.getRequestURI();
        String method = request.getMethod();
        
        log.info("========== 收到请求 ==========");
        log.info("请求方法: {}, 请求路径: {}", method, requestURI);
        log.info("请求参数: {}", request.getQueryString());
        log.info("Content-Type: {}", request.getContentType());
        log.info("Content-Length: {}", request.getContentLength());
        
        try {
            filterChain.doFilter(request, response);
            log.info("请求处理完成，响应状态: {}", response.getStatus());
        } catch (Exception e) {
            log.error("请求处理异常", e);
            throw e;
        }
    }
}

