package com.itxinfei.cabinet.business.msgHandler;

import com.itxinfei.cabinet.annotations.ProcessType;
import com.itxinfei.cabinet.business.MsgHandler;
import com.itxinfei.cabinet.business.VmCfgService;
import com.itxinfei.cabinet.config.TopicConfig;
import com.itxinfei.cabinet.contract.ChannelCfg;
import com.itxinfei.cabinet.contract.SkuCfg;
import com.itxinfei.cabinet.contract.SkuPriceCfg;
import com.itxinfei.cabinet.contract.VersionCfg;
import com.itxinfei.cabinet.emq.MqttProducer;
import com.itxinfei.cabinet.entity.VmCfgVersionEntity;
import com.itxinfei.cabinet.service.VmCfgVersionService;
import com.itxinfei.cabinet.utils.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 售货机版本配置处理
 */
@Component
@ProcessType(value = "versionCfg")
@Slf4j
public class VersionCfgMsgHandler implements MsgHandler{
    @Autowired
    private VmCfgVersionService versionService;
    @Autowired
    private VmCfgService vmCfgService;
    @Autowired
    private MqttProducer mqttProducer;

    @Override
    public void process(String jsonMsg) throws IOException {
        try{
            VersionCfg versionCfg = JsonUtil.getByJson(jsonMsg, VersionCfg.class);
            if(versionCfg.getData() == null) return;
            VmCfgVersionEntity versionInfo = versionService.getVmVersion(versionCfg.getInnerCode());
            if(versionInfo == null) return;

            if(versionCfg.getData().getSkucfgVersion() < versionInfo.getSkuCfgVersion()){
                //下发商品配置和价格配置
                SkuCfg skuCfg = vmCfgService.getSkuCfg(versionCfg.getInnerCode());
                mqttProducer.send(TopicConfig.TO_VM_TOPIC+versionCfg.getInnerCode(),2,skuCfg);
            }

            if(versionCfg.getData().getSkuPriceCfg() < versionInfo.getPriceCfgVersion()){
                SkuPriceCfg skuPriceCfg = vmCfgService.getSkuPriceCfg(versionCfg.getInnerCode());
                mqttProducer.send(TopicConfig.TO_VM_TOPIC+versionCfg.getInnerCode(),2,skuPriceCfg);
            }

            if(versionCfg.getData().getChannelCfg() < versionInfo.getChannelCfgVersion()){
                ChannelCfg channelCfg = vmCfgService.getChannelCfg(versionCfg.getInnerCode());
                mqttProducer.send(TopicConfig.TO_VM_TOPIC+versionCfg.getInnerCode(),2,channelCfg);
            }
        }catch (Exception e){
            log.error("process versionCfg error. vm request msg is: " + jsonMsg,e);
        }

    }
}

