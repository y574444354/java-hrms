package com.hrms.config;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

/**
 * 按 {@link TenantContext} 路由到对应分公司的库，等价于 go 版的 resource.HrmsDB(c)。
 *
 * <p>路由键是库名 {@code hrms_<分公司ID>}，与配置里的 tenant id 保持一致。
 */
public class DynamicDataSource extends AbstractRoutingDataSource {

    @Override
    protected Object determineCurrentLookupKey() {
        String branch = TenantContext.current();
        return branch == null ? null : "hrms_" + branch;
    }
}
