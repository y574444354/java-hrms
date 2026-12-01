package com.hrms;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * 应用入口。
 *
 * <p>与 go 版对齐：端口 8081、按分公司分库、统一应答码见 {@link com.hrms.common.ResultCode}。
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@MapperScan("com.hrms.mapper")
public class HrmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(HrmsApplication.class, args);
    }
}
