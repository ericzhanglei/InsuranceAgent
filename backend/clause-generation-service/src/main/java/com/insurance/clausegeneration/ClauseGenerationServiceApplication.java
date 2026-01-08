package com.insurance.clausegeneration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableFeignClients
@EnableTransactionManagement
public class ClauseGenerationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClauseGenerationServiceApplication.class, args);
    }
}

