package com.itxinfei.cabinet.business.msgHandler;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.itxinfei.cabinet.annotations.ProcessType;
import com.itxinfei.cabinet.business.MsgHandler;
import com.itxinfei.cabinet.contract.server.PartnerUpdate;
import com.itxinfei.cabinet.entity.NodeEntity;
import com.itxinfei.cabinet.service.NodeService;
import com.itxinfei.cabinet.utils.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 更新合作商信息
 */
@Slf4j
@Component
@ProcessType(value = "partnerUpdate")
public class PartnerUpdateHandler implements MsgHandler {
    @Autowired
    private NodeService nodeService;
    @Override
    public void process(String jsonMsg) throws IOException {
        PartnerUpdate partnerUpdate = JsonUtil.getByJson(jsonMsg, PartnerUpdate.class);

        QueryWrapper<NodeEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda()
                .eq(NodeEntity::getOwnerId,partnerUpdate.getId());
        nodeService
                .list(wrapper)
                .forEach(n->{
                    n.setOwnerName(partnerUpdate.getName());
                    nodeService.update(n);
                });
    }
}
