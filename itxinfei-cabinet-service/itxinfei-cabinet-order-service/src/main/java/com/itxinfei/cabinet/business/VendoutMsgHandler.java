package com.itxinfei.cabinet.business;

import com.itxinfei.cabinet.annotations.ProcessType;
import com.itxinfei.cabinet.common.VMSystem;
import com.itxinfei.cabinet.config.ConsulConfig;
import com.itxinfei.cabinet.contract.VendoutResp;
import com.itxinfei.cabinet.redis.RedisUtils;
import com.itxinfei.cabinet.service.OrderService;
import com.itxinfei.cabinet.utils.DistributedLock;
import com.itxinfei.cabinet.utils.JsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 处理出货结果
 */
@Component
@ProcessType(value = "vendoutResp")
public class VendoutMsgHandler implements MsgHandler{

    @Autowired
    private OrderService orderService;
    @Override
    public void process(String jsonMsg) throws IOException {
        VendoutResp vendoutResp = JsonUtil.getByJson(jsonMsg, VendoutResp.class);
        //处理出货结果
        orderService.vendoutResult(vendoutResp);
    }
}
