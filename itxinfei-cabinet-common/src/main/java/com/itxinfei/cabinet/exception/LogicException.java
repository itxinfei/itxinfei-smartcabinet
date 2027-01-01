package com.itxinfei.cabinet.exception;

/**
 * 逻辑异常
 *
 * @author itxinfei（心飞为你飞）
 */
public class LogicException extends RuntimeException {
    public LogicException(String errorMsg) {
        super(errorMsg);
    }
}
