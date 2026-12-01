package com.hrms.config;

import java.util.HashMap;
import java.util.Map;

import com.zaxxer.hikari.HikariDataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

/**
 * 构建动态数据源：每个分公司一个 Hikari 连接池，按租户 ID 注册。
 *
 * <p>启动时不连接数据库（Hikari 懒初始化），因此没有 MySQL 也能把应用跑起来。
 */
@Configuration
public class DataSourceConfig {

    @Bean
    @Primary
    public DataSource dataSource(HrmsProperties properties) {
        Map<Object, Object> targets = new HashMap<>();
        for (HrmsProperties.Tenant tenant : properties.getTenants()) {
            HikariDataSource ds = new HikariDataSource();
            ds.setPoolName("hrms-" + tenant.getId());
            ds.setJdbcUrl(tenant.getUrl());
            ds.setUsername(tenant.getUsername());
            ds.setPassword(tenant.getPassword());
            ds.setMaximumPoolSize(10);
            targets.put("hrms_" + tenant.getId(), ds);
        }
        if (targets.isEmpty()) {
            throw new IllegalStateException("hrms.tenants 为空：至少配置一个分公司数据库");
        }
        DynamicDataSource routing = new DynamicDataSource();
        routing.setTargetDataSources(targets);
        routing.setDefaultTargetDataSource(targets.values().iterator().next());
        routing.afterPropertiesSet();
        return routing;
    }
}
