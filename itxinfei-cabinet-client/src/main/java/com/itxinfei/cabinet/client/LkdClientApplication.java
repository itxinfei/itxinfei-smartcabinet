package com.itxinfei.cabinet.client;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@MapperScan("com.itxinfei.cabinet.client.mapper")
@EnableAsync
public class ItxinfeiCabinetClientApplication{

    public static void main(String[] args) {
        SpringApplication.run(ItxinfeiCabinetClientApplication.class, args);
    }
}
