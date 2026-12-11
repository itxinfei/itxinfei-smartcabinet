package com.itxinfei.cabinet.client.emq.msg;

import com.itxinfei.cabinet.client.config.MsgType;
import lombok.Data;


@Data
public class VersionReq extends BaseData {
    public VersionReq() {
        this.setMsgType(MsgType.versionCfg.getType());
    }
    private VersionReqData data =new VersionReqData();
}
