package com.insurance.regulation.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 解析服务Feign客户端
 */
@FeignClient(name = "parsing-service", url = "http://localhost:8082/api/v1")
public interface ParsingServiceClient {

    /**
     * 获取解析任务列表
     * 注意：返回的是Spring Data Page的JSON表示，需要手动解析
     */
    @GetMapping("/parsing/documents")
    Map<String, Object> listTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size
    );

    /**
     * 根据任务ID获取解析结果
     */
    @GetMapping("/parsing/documents/{taskId}")
    Map<String, Object> getParsingResult(@PathVariable String taskId);
}

