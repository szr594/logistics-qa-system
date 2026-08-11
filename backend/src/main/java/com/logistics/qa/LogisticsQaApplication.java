package com.logistics.qa;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.logistics.qa.mapper")
public class LogisticsQaApplication {

    public static void main(String[] args) {
        SpringApplication.run(LogisticsQaApplication.class, args);
    }
}
