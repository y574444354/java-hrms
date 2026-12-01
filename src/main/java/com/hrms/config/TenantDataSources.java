package com.hrms.config;

import java.util.Collections;
import java.util.Map;

import javax.sql.DataSource;

/**
 * 所有分公司数据源与「默认库」的引用。
 *
 * <p>默认库对应 go 版的 resource.DefaultDb：跨分公司的表（如 branch_company）从它读。
 */
public class TenantDataSources {

    private final Map<String, DataSource> targets;

    private final String defaultKey;

    public TenantDataSources(Map<String, DataSource> targets, String defaultKey) {
        this.targets = Collections.unmodifiableMap(targets);
        this.defaultKey = defaultKey;
    }

    /** 库名 → 数据源，键形如 hrms_C001。 */
    public Map<String, DataSource> all() {
        return targets;
    }

    /** 默认库的数据源，等价于 go 版 resource.DefaultDb。 */
    public DataSource defaultDataSource() {
        return targets.get(defaultKey);
    }

    public String defaultKey() {
        return defaultKey;
    }
}
