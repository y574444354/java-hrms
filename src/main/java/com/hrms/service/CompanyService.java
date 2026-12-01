package com.hrms.service;

import java.util.List;

import com.hrms.config.TenantDataSources;
import com.hrms.entity.BranchCompany;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * 分公司查询。
 *
 * <p>branch_company 是跨分公司的表，go 版从 resource.DefaultDb 读；
 * 这里用默认库的数据源直连，不走按租户路由的数据源。
 */
@Service
public class CompanyService {

    private final JdbcTemplate defaultJdbc;

    public CompanyService(TenantDataSources sources) {
        this.defaultJdbc = new JdbcTemplate(sources.defaultDataSource());
    }

    public List<BranchCompany> list() {
        return defaultJdbc.query(
                "select id, branch_id, name, `desc` from branch_company order by id",
                (rs, rowNum) -> {
                    BranchCompany company = new BranchCompany();
                    company.setId(rs.getLong("id"));
                    company.setBranchId(rs.getString("branch_id"));
                    company.setName(rs.getString("name"));
                    company.setDesc(rs.getString("desc"));
                    return company;
                });
    }
}
