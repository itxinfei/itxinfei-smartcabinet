package com.itxinfei.cabinet.client.emq.msg;


import com.itxinfei.cabinet.client.config.MsgType;
import com.itxinfei.cabinet.client.pojo.VendoutOrder;
import lombok.Data;

@Data
public class VendoutResult extends BaseData{
    public VendoutResult() {
        this.setMsgType(MsgType.vendoutResp.getType());
    }
    private VendoutOrder vendoutResult;
}
