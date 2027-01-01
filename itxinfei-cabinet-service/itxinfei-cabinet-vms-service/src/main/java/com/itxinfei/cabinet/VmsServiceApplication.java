package com.itxinfei.cabinet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * @author itxinfei（心飞为你飞）
 * @Date 2022-2-15 12:25
 * @Description
 **/
@EnableDiscoveryClient
@EnableCaching
@EnableConfigurationProperties
@EnableFeignClients
@EnableTransactionManagement
@SpringBootApplication
public class VmsServiceApplication {
//    @Bean
//    public HandlerExceptionResolver sentryExceptionResolver() {
//        return new io.sentry.spring.SentryExceptionResolver();
//    }

    public static void main(String[] args) {
        //Sentry.init("https://38ddc9b80c144435bd5feeccf4d93078@/14");
        SpringApplication.run(VmsServiceApplication.class, args);
    }
}
