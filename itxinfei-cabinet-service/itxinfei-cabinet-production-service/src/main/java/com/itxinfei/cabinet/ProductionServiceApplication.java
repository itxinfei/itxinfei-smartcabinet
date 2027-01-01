package com.itxinfei.cabinet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * @author itxinfei（心飞为你飞）
 * @Date 2022-2-15 10:09
 * @Description
 **/
@SpringBootApplication
@EnableDiscoveryClient
@EnableTransactionManagement
@EnableConfigurationProperties
@EnableScheduling
@EnableFeignClients
@EnableAsync
public class ProductionServiceApplication {

    public static void main(String[] args) {
//        Sentry.init("https://38ddc9b80c144435bd5feeccf4d93078@/14");
        SpringApplication.run(ProductionServiceApplication.class, args);
    }
}
