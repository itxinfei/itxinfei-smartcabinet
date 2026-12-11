package com.itxinfei.cabinet.business.msgHandler;

import com.google.common.collect.Lists;
import com.itxinfei.cabinet.annotations.ProcessType;
import com.itxinfei.cabinet.business.MsgHandler;
import com.itxinfei.cabinet.config.TopicConfig;
import com.itxinfei.cabinet.contract.Channel;
import com.itxinfei.cabinet.contract.ChannelCfg;
import com.itxinfei.cabinet.emq.MqttProducer;
import com.itxinfei.cabinet.entity.ChannelEntity;
import com.itxinfei.cabinet.entity.VmCfgVersionEntity;
import com.itxinfei.cabinet.service.VendingMachineService;
import com.itxinfei.cabinet.service.VmCfgVersionService;
import com.itxinfei.cabinet.utils.JsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

/**
 * 处理货道请求
 */
@Component
@ProcessType(value = "channelCfgReq")
public class ChannelCfgMsgHandler implements MsgHandler{
    @Autowired
    private VmCfgVersionService versionService;
    @Autowired
    private VendingMachineService vmService;
    @Autowired
    private MqttProducer mqttProducer;
    @Override
    public void process(String jsonMsg) throws IOException {
        String innerCode = JsonUtil.getNodeByName("vmId",jsonMsg).asText();
        long sn = JsonUtil.getNodeByName("sn",jsonMsg).asLong();
        VmCfgVersionEntity version = versionService.getVmVersion(innerCode);
        long versionId = 0L;
        if(version != null){
            versionId = version.getSkuCfgVersion();
        }
        ChannelCfg cfg = new ChannelCfg();
        cfg.setInnerCode(innerCode);
        cfg.setSn(sn);
        cfg.setVersionId(versionId);
        List<ChannelEntity> channelEntityList = vmService.getAllChannel(innerCode);
        List<Channel> channels = Lists.newArrayList();
        channelEntityList.forEach(c->{
            Channel channelContract =
                    new Channel();
            channelContract.setSkuId(c.getSkuId());
            channelContract.setChannelId(c.getChannelCode());
            channelContract.setCapacity(c.getMaxCapacity());
            channels.add(channelContract);
        });
        cfg.setChannels(channels);
        cfg.setNeedResp(true);
        mqttProducer.send(TopicConfig.TO_VM_TOPIC,2,cfg);
    }
}

