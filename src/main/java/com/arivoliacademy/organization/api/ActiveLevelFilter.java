package com.arivoliacademy.organization.api;

import com.arivoliacademy.maan.security.access.AccessGuard;
import com.arivoliacademy.maan.security.context.CurrentUserContext;
import com.arivoliacademy.maan.security.exception.MaanAccessDeniedException;
import com.arivoliacademy.maan.security.model.AuthenticatedUser;
import com.arivoliacademy.maan.security.role.PlatformRoles;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Narrows list queries to the session's active level (D-9). The token carries only that level's ids, so a session
 * working in an organization or store lists only that organization or store, whatever roles it holds above it.
 * The platform owner may still name another organization explicitly.
 */
@Component
@RequiredArgsConstructor
class ActiveLevelFilter {

    private final AccessGuard accessGuard;

    /** Tenant to list: the requested one when allowed, otherwise the active tenant (null at platform level). */
    String tenantId(String requestedTenantId) {
        String scoped = accessGuard.resolveTenantFilter(requestedTenantId);
        return scoped != null ? scoped : textOrNull(CurrentUserContext.getRequiredUser().tenantId());
    }

    /** Organization to list, or null above organization level when none was requested. */
    String organizationId(String requestedOrganizationId) {
        AuthenticatedUser user = CurrentUserContext.getRequiredUser();
        String requested = textOrNull(requestedOrganizationId);
        String active = textOrNull(user.organizationId());
        if (active == null || (requested != null && user.hasRole(PlatformRoles.SUPER_ADMIN))) {
            return requested;
        }
        if (requested != null && !requested.equals(active)) {
            throw new MaanAccessDeniedException("Cannot list outside the active organization");
        }
        return active;
    }

    void requireWithinActiveOrganization(String organizationId) {
        organizationId(organizationId);
    }

    /**
     * Store (organization unit) to list within {@code listedOrganizationId}: the active store when the list is of the
     * active organization (or unrestricted), otherwise null.
     */
    String organizationUnitId(String listedOrganizationId) {
        AuthenticatedUser user = CurrentUserContext.getRequiredUser();
        String listed = textOrNull(listedOrganizationId);
        if (listed != null && !listed.equals(textOrNull(user.organizationId()))) {
            return null;
        }
        return textOrNull(user.organizationUnitId());
    }

    private static String textOrNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
