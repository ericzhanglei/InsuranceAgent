package com.insurance.compliance.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * 文档解析服务客户端
 */
@FeignClient(name = "parsing-service", url = "${services.parsing.url:http://localhost:8082/api/v1}")
public interface ParsingServiceClient {

    /**
     * 获取解析结果
     * @param taskId 解析任务ID
     * @return 解析结果，包含parsedContent字段
     */
    @GetMapping("/parsing/documents/{taskId}")
    Map<String, Object> getParsingResult(@PathVariable String taskId);
}


