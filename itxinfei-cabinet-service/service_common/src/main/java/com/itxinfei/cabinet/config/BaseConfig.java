package com.itxinfei.cabinet.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.std.ToStringSerializer;

import java.math.BigInteger;

@Configuration
public class BaseConfig {
    @Primary
    @ConditionalOnMissingBean
    @Bean("jacksonJsonMapperBuilderCustomizer")
    public JsonMapperBuilderCustomizer jacksonJsonMapperBuilderCustomizer() {
        SimpleModule module = new SimpleModule("itxinfei-long-to-string")
                .addSerializer(Long.class, ToStringSerializer.instance)
                .addSerializer(Long.TYPE, ToStringSerializer.instance)
                .addSerializer(BigInteger.class, ToStringSerializer.instance);
        return builder -> builder.addModule(module);
    }

    @Bean
    @LoadBalanced
    public RestTemplate ribbonRestTemplate() {
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
        factory.setReadTimeout(java.time.Duration.ofMillis(2000));

        return new RestTemplate(factory);
    }
}