package com.hrms.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 分公司数据库配置：一个分公司一个库，等价于 go 版 config 里的 db.dbName 逗号列表。
 */
@ConfigurationProperties(prefix = "hrms")
public class HrmsProperties {

    private List<Tenant> tenants = new ArrayList<>();

    public List<Tenant> getTenants() {
        return tenants;
    }

    public void setTenants(List<Tenant> tenants) {
        this.tenants = tenants;
    }

    /** 单个分公司。id 如 C001，最终库名为 hrms_C001。 */
    public static class Tenant {

        private String id;
        private String url;
        private String username;
        private String password;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
