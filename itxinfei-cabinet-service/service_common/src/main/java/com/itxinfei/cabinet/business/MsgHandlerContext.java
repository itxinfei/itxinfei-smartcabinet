package com.itxinfei.cabinet.business;

/**
 * 消息处理上下文
 */
public interface MsgHandlerContext{
    MsgHandler getMsgHandler(String msgType);
}
