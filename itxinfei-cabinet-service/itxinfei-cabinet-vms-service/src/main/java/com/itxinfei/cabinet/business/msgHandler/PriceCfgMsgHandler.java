package com.itxinfei.cabinet.business.msgHandler;

import com.itxinfei.cabinet.annotations.ProcessType;
import com.itxinfei.cabinet.business.MsgHandler;
import com.itxinfei.cabinet.business.VmCfgService;
import com.itxinfei.cabinet.config.TopicConfig;
import com.itxinfei.cabinet.contract.SkuPriceCfg;
import com.itxinfei.cabinet.emq.MqttProducer;
import com.itxinfei.cabinet.utils.JsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 商品价格变更
 */
@Component
@ProcessType(value = "skuPrice")
public class PriceCfgMsgHandler implements MsgHandler{
    @Autowired
    private VmCfgService vmCfgService;
    @Autowired
    private MqttProducer mqttProducer;
    @Override
    public void process(String jsonMsg) throws IOException {
        String innerCode = JsonUtil.getValueByNodeName("innerCode",jsonMsg);
        long sn = JsonUtil.getNodeByName("sn",jsonMsg).asLong();
        SkuPriceCfg cfg = vmCfgService.getSkuPriceCfg(innerCode);
        cfg.setSn(sn);
        mqttProducer.send(TopicConfig.TO_VM_TOPIC,2,cfg);
    }
}

