package com.insurance.clausegeneration.config;

import feign.Request;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Feign客户端配置
 */
@Configuration
public class FeignConfig {
    
    /**
     * 配置Feign请求超时时间
     * connectTimeout: 连接超时时间（毫秒）
     * readTimeout: 读取超时时间（毫秒）
     */
    @Bean
    public Request.Options requestOptions() {
        // 连接超时：10秒
        // 读取超时：180秒（3分钟，合规检查可能需要较长时间）
        return new Request.Options(10000, 180000);
    }
}

