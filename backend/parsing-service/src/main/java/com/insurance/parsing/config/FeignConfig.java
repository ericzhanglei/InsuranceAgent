package com.insurance.parsing.config;

import feign.Request;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Feign客户端配置
 */
@Configuration
public class FeignConfig {

    /**
     * 配置Feign请求选项
     * 设置连接超时和读取超时时间
     */
    @Bean
    public Request.Options requestOptions() {
        // 连接超时：5秒
        // 读取超时：300秒（5分钟），大文档AI处理需要更长时间
        return new Request.Options(
            5, TimeUnit.SECONDS,  // 连接超时
            300, TimeUnit.SECONDS, // 读取超时
            true  // followRedirects
        );
    }
}

