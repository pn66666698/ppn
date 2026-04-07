package com.ppn.bishe.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

@Component
@PropertySource("classpath:alipay.properties")
@Data
public class AlipayConfig {
    
    @Value("${alipay.app_id}")
    private String appId;
    
    @Value("${alipay.merchant_private_key}")
    private String merchantPrivateKey;
    
    @Value("${alipay.alipay_public_key}")
    private String alipayPublicKey;
    
    @Value("${alipay.notify_url}")
    private String notifyUrl;

    @Value("${alipay.charset}")
    private String charset;
    
    @Value("${alipay.sign_type}")
    private String signType;
    
    @Value("${alipay.format}")
    private String format;

}