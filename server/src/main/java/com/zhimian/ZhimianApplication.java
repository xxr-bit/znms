package com.zhimian;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@MapperScan("com.zhimian.**.mapper")
public class ZhimianApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZhimianApplication.class, args);
    }
}