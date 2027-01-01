package com.itxinfei.cabinet.annotations;

import java.lang.annotation.*;

/**
 * 协议处理类型注解
 *
 * @author itxinfei（心飞为你飞）
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
public @interface ProcessType {
    String value();
}
