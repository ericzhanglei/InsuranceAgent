package com.insurance.regulation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * 法规知识库服务启动类
 */
@SpringBootApplication(exclude = {
    com.alibaba.cloud.nacos.discovery.NacosDiscoveryAutoConfiguration.class,
    org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration.class,
    org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration.class
})
@EnableFeignClients
@EnableJpaAuditing
public class RegulationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RegulationServiceApplication.class, args);
    }
}

