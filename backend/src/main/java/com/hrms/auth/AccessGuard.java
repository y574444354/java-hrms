package com.hrms.auth;

import java.util.Objects;

import com.hrms.common.ForbiddenException;
import com.hrms.config.TenantContext;

import org.springframework.stereotype.Component;

/**
 * 行级校验：接口级（能不能调）在 {@link AuthorizationInterceptor}，
 * 这里管「能调，但只能动自己的」。
 */
@Component
public class AccessGuard {

    private static final String SUPER = "supersys";
    private static final String NORMAL = "normal";

    public boolean isSuper() {
        return SUPER.equals(TenantContext.role());
    }

    public boolean isNormal() {
        return NORMAL.equals(TenantContext.role());
    }

    /** normal 只能动自己那条；sys / supersys 不受限。 */
    public void requireSelfIfNormal(String staffId) {
        if (isNormal()) {
            requireSelf(staffId);
        }
    }

    /** 任何角色都只能动自己的，supersys 例外。 */
    public void requireSelf(String staffId) {
        if (isSuper()) {
            return;
        }
        if (!Objects.equals(staffId, TenantContext.staffId())) {
            throw new ForbiddenException("只能操作自己的数据");
        }
    }

    /**
     * 列表接口的 staffId 参数：normal 传空 / all 时收窄成自己，传别人就 403；其它角色原样。
     */
    public String restrictToList(String requested) {
        if (!isNormal()) {
            return requested;
        }
        if (requested == null || requested.isBlank() || "all".equals(requested)) {
            return TenantContext.staffId();
        }
        requireSelf(requested);
        return requested;
    }
}
