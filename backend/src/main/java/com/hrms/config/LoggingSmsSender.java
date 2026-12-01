package com.hrms.config;

import com.hrms.common.SmsSender;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 短信桩：把要发的内容写进日志（手机号脱敏）。
 *
 * <p>没有短信供应商凭据，先用它保证「紧急通知」这条链路是通的；
 * 接真实通道时替换这个 Bean 即可，业务代码不用动。
 */
@Component
public class LoggingSmsSender implements SmsSender {

    private static final Logger log = LoggerFactory.getLogger(LoggingSmsSender.class);

    @Override
    public void send(String scene, String phone, String content) {
        log.info("[sms] scene={} phone={} content={}", scene, mask(phone), content);
    }

    private String mask(String phone) {
        if (phone == null || phone.length() < 7) {
            return "***";
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
