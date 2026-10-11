package com.arivoliacademy.organization.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.security.access.AccessGuard;
import com.arivoliacademy.maan.security.annotation.RequireAccess;
import com.arivoliacademy.maan.security.role.PlatformRoles;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.organization.application.OrganizationService;
import com.arivoliacademy.organization.config.OrganizationPermissions;
import com.arivoliacademy.organization.domain.enums.OrganizationStatus;
import com.arivoliacademy.organization.dto.request.CreateOrganizationRequest;
import com.arivoliacademy.organization.dto.request.PatchOrganizationStatusRequest;
import com.arivoliacademy.organization.dto.request.UpdateOrganizationRequest;
import com.arivoliacademy.organization.dto.response.OrganizationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationService organizationService;
    private final AccessGuard accessGuard;
    private final ActiveLevelFilter activeLevelFilter;

    @PostMapping("/v1/organizations")
    @RequireAccess(
            roles = {PlatformRoles.SUPER_ADMIN, PlatformRoles.TENANT_ADMIN},
            permissions = {OrganizationPermissions.ORGANIZATION_CREATE}
    )
    public ResponseEntity<ApiResponse<OrganizationResponse>> create(@Valid @RequestBody CreateOrganizationRequest request) {
        request.setTenantId(accessGuard.resolveTenantIdForWrite(request.getTenantId()));
        return ApiResponseHelper.created(organizationService.create(request));
    }

    @GetMapping("/v1/organizations/{id}")
    @RequireAccess(
            roles = {
                    PlatformRoles.SUPER_ADMIN,
                    PlatformRoles.TENANT_ADMIN,
                    PlatformRoles.ORG_ADMIN,
                    PlatformRoles.ORG_UNIT_ADMIN,
                    PlatformRoles.ORG_MANAGER,
                    PlatformRoles.ECOM_ADMIN,
                    PlatformRoles.ECOM_MANAGER,
                    PlatformRoles.STAFF
            },
            permissions = {OrganizationPermissions.ORGANIZATION_VIEW}
    )
    public ApiResponse<OrganizationResponse> get(
            @PathVariable String id,
            @RequestParam(required = false) String tenantId
    ) {
        OrganizationResponse response = tenantId != null && !tenantId.isBlank()
                ? organizationService.get(tenantId, id)
                : organizationService.getById(id);
        accessGuard.requireTenant(response.getTenantId());
        accessGuard.requireOrganization(response.getId());
        return ApiResponse.success(response);
    }

    @GetMapping("/v1/organizations")
    @RequireAccess(
            roles = {
                    PlatformRoles.SUPER_ADMIN,
                    PlatformRoles.TENANT_ADMIN,
                    PlatformRoles.ORG_ADMIN,
                    PlatformRoles.ORG_UNIT_ADMIN,
                    PlatformRoles.ORG_MANAGER,
                    PlatformRoles.ECOM_ADMIN,
                    PlatformRoles.ECOM_MANAGER,
                    PlatformRoles.STAFF
            },
            permissions = {OrganizationPermissions.ORGANIZATION_VIEW}
    )
    public ApiResponse<PageResponse<OrganizationResponse>> list(
            @RequestParam(required = false) String tenantId,
            @RequestParam(required = false) OrganizationStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.success(organizationService.listScoped(
                activeLevelFilter.tenantId(tenantId),
                activeLevelFilter.organizationId(null),
                status,
                search,
                page,
                size
        ));
    }

    @PutMapping("/v1/organizations/{id}")
    @RequireAccess(
            roles = {PlatformRoles.SUPER_ADMIN, PlatformRoles.TENANT_ADMIN, PlatformRoles.ORG_ADMIN},
            permissions = {OrganizationPermissions.ORGANIZATION_UPDATE}
    )
    public ApiResponse<OrganizationResponse> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateOrganizationRequest request
    ) {
        OrganizationResponse existing = organizationService.getById(id);
        accessGuard.requireTenant(existing.getTenantId());
        accessGuard.requireOrganization(existing.getId());
        return ApiResponse.success(organizationService.update(id, request));
    }

    @PatchMapping("/v1/organizations/{id}/status")
    @RequireAccess(
            roles = {PlatformRoles.SUPER_ADMIN, PlatformRoles.TENANT_ADMIN, PlatformRoles.ORG_ADMIN},
            permissions = {OrganizationPermissions.ORGANIZATION_UPDATE, OrganizationPermissions.ORGANIZATION_STATUS_UPDATE}
    )
    public ApiResponse<OrganizationResponse> patchStatus(
            @PathVariable String id,
            @Valid @RequestBody PatchOrganizationStatusRequest request
    ) {
        OrganizationResponse existing = organizationService.getById(id);
        accessGuard.requireTenant(existing.getTenantId());
        accessGuard.requireOrganization(existing.getId());
        return ApiResponse.success(organizationService.patchStatus(id, request));
    }

    @GetMapping("/v1/tenants/{tenantId}/organizations")
    @RequireAccess(
            roles = {
                    PlatformRoles.SUPER_ADMIN,
                    PlatformRoles.TENANT_ADMIN,
                    PlatformRoles.ORG_ADMIN,
                    PlatformRoles.ORG_UNIT_ADMIN,
                    PlatformRoles.ORG_MANAGER,
                    PlatformRoles.ECOM_ADMIN,
                    PlatformRoles.ECOM_MANAGER,
                    PlatformRoles.STAFF
            },
            permissions = {OrganizationPermissions.ORGANIZATION_VIEW}
    )
    public ApiResponse<List<OrganizationResponse>> listByTenant(@PathVariable String tenantId) {
        accessGuard.requireTenant(tenantId);
        return ApiResponse.success(organizationService.listByTenant(tenantId, activeLevelFilter.organizationId(null)));
    }
}
