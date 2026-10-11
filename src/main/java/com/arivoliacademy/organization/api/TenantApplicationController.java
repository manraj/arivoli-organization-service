package com.arivoliacademy.organization.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.security.access.AccessGuard;
import com.arivoliacademy.maan.security.annotation.RequireAccess;
import com.arivoliacademy.maan.security.role.PlatformRoles;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.organization.application.TenantApplicationService;
import com.arivoliacademy.organization.config.OrganizationPermissions;
import com.arivoliacademy.organization.domain.enums.ApplicationCode;
import com.arivoliacademy.organization.dto.request.CreateTenantApplicationRequest;
import com.arivoliacademy.organization.dto.request.PatchTenantApplicationStatusRequest;
import com.arivoliacademy.organization.dto.response.TenantApplicationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class TenantApplicationController {

    private final TenantApplicationService tenantApplicationService;
    private final AccessGuard accessGuard;

    /** Applications are tenant entitlements (D-9): only the platform owner grants or changes them; tenant admins read. */
    @PostMapping("/v1/tenant-applications")
    @RequireAccess(
            roles = {PlatformRoles.SUPER_ADMIN},
            permissions = {OrganizationPermissions.ORGANIZATION_APPLICATION_CREATE}
    )
    public ResponseEntity<ApiResponse<TenantApplicationResponse>> create(
            @Valid @RequestBody CreateTenantApplicationRequest request
    ) {
        request.setTenantId(accessGuard.resolveTenantIdForWrite(request.getTenantId()));
        return ApiResponseHelper.created(tenantApplicationService.create(request));
    }

    @GetMapping("/v1/tenant-applications/{id}")
    @RequireAccess(
            roles = {PlatformRoles.SUPER_ADMIN, PlatformRoles.TENANT_ADMIN},
            permissions = {OrganizationPermissions.ORGANIZATION_APPLICATION_VIEW}
    )
    public ApiResponse<TenantApplicationResponse> get(@PathVariable String id) {
        TenantApplicationResponse existing = tenantApplicationService.get(id);
        accessGuard.requireTenant(existing.getTenantId());
        return ApiResponse.success(existing);
    }

    @GetMapping("/v1/tenant-applications")
    @RequireAccess(
            roles = {PlatformRoles.SUPER_ADMIN, PlatformRoles.TENANT_ADMIN},
            permissions = {OrganizationPermissions.ORGANIZATION_APPLICATION_VIEW}
    )
    public ApiResponse<PageResponse<TenantApplicationResponse>> list(
            @RequestParam(required = false) String tenantId,
            @RequestParam(required = false) ApplicationCode applicationCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        String scopedTenant = accessGuard.resolveTenantFilter(tenantId);
        return ApiResponse.success(tenantApplicationService.list(scopedTenant, applicationCode, page, size));
    }

    @PatchMapping("/v1/tenant-applications/{id}/status")
    @RequireAccess(
            roles = {PlatformRoles.SUPER_ADMIN},
            permissions = {OrganizationPermissions.ORGANIZATION_APPLICATION_UPDATE, OrganizationPermissions.ORGANIZATION_APPLICATION_MANAGE}
    )
    public ApiResponse<TenantApplicationResponse> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody PatchTenantApplicationStatusRequest request
    ) {
        return ApiResponse.success(tenantApplicationService.updateStatus(id, request));
    }

    @GetMapping("/v1/tenants/{tenantId}/applications")
    @RequireAccess(
            roles = {PlatformRoles.SUPER_ADMIN, PlatformRoles.TENANT_ADMIN},
            permissions = {OrganizationPermissions.ORGANIZATION_APPLICATION_VIEW}
    )
    public ApiResponse<List<TenantApplicationResponse>> listByTenant(@PathVariable String tenantId) {
        accessGuard.requireTenant(tenantId);
        return ApiResponse.success(tenantApplicationService.listByTenant(tenantId));
    }

    /**
     * Any signed-in user of the tenant may learn which applications it has: orchestration gates modules and the
     * session on this, for store staff as much as for admins, so no role or permission applies.
     */
    @GetMapping("/v1/tenants/{tenantId}/applications/enabled")
    public ApiResponse<List<ApplicationCode>> listEnabledCodes(@PathVariable String tenantId) {
        accessGuard.requireTenant(tenantId);
        return ApiResponse.success(tenantApplicationService.listEnabledCodes(tenantId));
    }
}
