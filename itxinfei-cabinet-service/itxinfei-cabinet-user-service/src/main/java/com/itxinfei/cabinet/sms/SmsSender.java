package com.itxinfei.cabinet.sms;

import com.alibaba.fastjson2.JSONObject;
import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.teaopenapi.models.Config;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SmsSender {
    @Autowired
    private SmsConfig smsConfig;

    @Value("${spring.cloud.alicloud.access-key:}")
    private String accessKeyId;

    @Value("${spring.cloud.alicloud.secret-key:}")
    private String accessKeySecret;

    @Value("${spring.cloud.alicloud.sms.endpoint:dysmsapi.aliyuncs.com}")
    private String endpoint;

    /**
     *  发送验证码短信
     * @param telphone 手机号
     * @param code 手机验证码
     */
    public void sendMsg(String telphone,String code){
        try {
            Config config = new Config()
                    .setAccessKeyId(accessKeyId)
                    .setAccessKeySecret(accessKeySecret);
            config.endpoint = endpoint;

            Client client = new Client(config);

            JSONObject templateParam = new JSONObject();
            templateParam.put("code", code);

            SendSmsRequest request = new SendSmsRequest()
                    .setPhoneNumbers(telphone)
                    .setSignName(smsConfig.getSignName())
                    .setTemplateCode(smsConfig.getTemplateCode())
                    .setTemplateParam(templateParam.toJSONString());

            client.sendSms(request);
        }
        catch (Exception e) {
            log.error("send sms error.",e);
        }
    }

}