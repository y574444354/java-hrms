package com.hrms.config;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import com.zaxxer.hikari.HikariDataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

/**
 * 构建多分公司数据源。
 *
 * <p>每个分公司一个 Hikari 连接池；{@link DynamicDataSource} 按当前租户路由，
 * {@link TenantDataSources} 另外保留默认库供跨分公司查询使用。
 * 启动时不连接数据库（Hikari 懒初始化），没有 MySQL 也能起服务。
 */
@Configuration
public class DataSourceConfig {

    @Bean
    public TenantDataSources tenantDataSources(HrmsProperties properties) {
        Map<String, DataSource> targets = new LinkedHashMap<>();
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
        String defaultKey = "hrms_" + properties.getTenants().get(0).getId();
        return new TenantDataSources(targets, defaultKey);
    }

    @Bean
    @Primary
    public DataSource dataSource(TenantDataSources sources) {
        DynamicDataSource routing = new DynamicDataSource();
        routing.setTargetDataSources(new HashMap<>(sources.all()));
        routing.setDefaultTargetDataSource(sources.defaultDataSource());
        routing.afterPropertiesSet();
        return routing;
    }
}
