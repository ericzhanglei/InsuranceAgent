package com.insurance.parsing.client;

import com.insurance.parsing.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * AI服务客户端
 */
@FeignClient(
    name = "ai-service", 
    url = "${ai.service.url}",
    configuration = FeignConfig.class
)
public interface AiServiceClient {

    /**
     * 调用AI服务进行文档结构化提取
     */
    @PostMapping("/api/v1/ai/extract")
    Map<String, Object> extractDocument(@RequestBody Map<String, Object> request);
}


