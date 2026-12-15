package com.itxinfei.cabinet.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * 分布式锁注册地址（原 consul host/port 命名空间，consul 退役后改为独立属性）
 */
@Configuration
public class ConsulConfig {
    @Value("${cabinet.distributed-lock.host:192.168.20.88}")
    private String consulRegisterHost;

    @Value("${cabinet.distributed-lock.port:8080}")
    private int consulRegisterPort;

    public String getConsulRegisterHost(){
        return consulRegisterHost;
    }

    public int getConsulRegisterPort(){
        return consulRegisterPort;
    }

}
