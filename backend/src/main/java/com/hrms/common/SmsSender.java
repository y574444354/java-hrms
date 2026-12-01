package com.hrms.common;

/** 短信通道。生产实现换成真实供应商即可，业务只依赖这个接口。 */
public interface SmsSender {

    void send(String scene, String phone, String content);
}
