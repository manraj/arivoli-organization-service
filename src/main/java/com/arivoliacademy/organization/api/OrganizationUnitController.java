package com.arivoliacademy.organization.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.security.access.AccessGuard;
import com.arivoliacademy.maan.security.annotation.RequireAccess;
import com.arivoliacademy.maan.security.role.PlatformRoles;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.organization.application.OrganizationUnitService;
import com.arivoliacademy.organization.config.OrganizationPermissions;
import com.arivoliacademy.organization.dto.request.CreateOrganizationUnitRequest;
import com.arivoliacademy.organization.dto.request.UpdateOrganizationUnitRequest;
import com.arivoliacademy.organization.dto.response.OrganizationUnitResponse;
import com.arivoliacademy.organization.dto.response.OrganizationUnitTreeResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class OrganizationUnitController {

    private final OrganizationUnitService organizationUnitService;
    private final AccessGuard accessGuard;
    private final ActiveLevelFilter activeLevelFilter;

    @PostMapping("/v1/organization-units")
    @RequireAccess(
            roles = {
                    PlatformRoles.SUPER_ADMIN,
                    PlatformRoles.TENANT_ADMIN,
                    PlatformRoles.ORG_ADMIN,
                    PlatformRoles.ORG_MANAGER
            },
            permissions = {OrganizationPermissions.ORGANIZATION_UNIT_CREATE}
    )
    public ResponseEntity<ApiResponse<OrganizationUnitResponse>> create(
            @Valid @RequestBody CreateOrganizationUnitRequest request
    ) {
        request.setTenantId(accessGuard.resolveTenantIdForWrite(request.getTenantId()));
        accessGuard.requireOrganization(request.getOrganizationId());
        return ApiResponseHelper.created(organizationUnitService.create(request));
    }

    @GetMapping("/v1/organization-units/{id}")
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
            permissions = {OrganizationPermissions.ORGANIZATION_UNIT_VIEW}
    )
    public ApiResponse<OrganizationUnitResponse> get(@PathVariable String id) {
        OrganizationUnitResponse existing = organizationUnitService.get(id);
        accessGuard.requireTenant(existing.getTenantId());
        accessGuard.requireOrganization(existing.getOrganizationId());
        accessGuard.requireOrganizationUnit(existing.getId());
        return ApiResponse.success(existing);
    }

    @GetMapping("/v1/organization-units")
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
            permissions = {OrganizationPermissions.ORGANIZATION_UNIT_VIEW}
    )
    public ApiResponse<PageResponse<OrganizationUnitResponse>> list(
            @RequestParam(required = false) String organizationId,
            @RequestParam(required = false) String tenantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        String scopedOrganization = activeLevelFilter.organizationId(organizationId);
        return ApiResponse.success(organizationUnitService.list(
                scopedOrganization,
                activeLevelFilter.organizationUnitId(scopedOrganization),
                activeLevelFilter.tenantId(tenantId),
                page,
                size
        ));
    }

    @PutMapping("/v1/organization-units/{id}")
    @RequireAccess(
            roles = {
                    PlatformRoles.SUPER_ADMIN,
                    PlatformRoles.TENANT_ADMIN,
                    PlatformRoles.ORG_ADMIN,
                    PlatformRoles.ORG_UNIT_ADMIN,
                    PlatformRoles.ORG_MANAGER
            },
            permissions = {OrganizationPermissions.ORGANIZATION_UNIT_UPDATE}
    )
    public ApiResponse<OrganizationUnitResponse> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateOrganizationUnitRequest request
    ) {
        OrganizationUnitResponse existing = organizationUnitService.get(id);
        accessGuard.requireTenant(existing.getTenantId());
        accessGuard.requireOrganization(existing.getOrganizationId());
        accessGuard.requireOrganizationUnit(existing.getId());
        return ApiResponse.success(organizationUnitService.update(id, request));
    }

    @GetMapping("/v1/organizations/{organizationId}/units")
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
            permissions = {OrganizationPermissions.ORGANIZATION_UNIT_VIEW}
    )
    public ApiResponse<List<OrganizationUnitResponse>> listByOrganization(@PathVariable String organizationId) {
        accessGuard.requireOrganization(organizationId);
        activeLevelFilter.requireWithinActiveOrganization(organizationId);
        return ApiResponse.success(organizationUnitService.listByOrganization(
                organizationId,
                activeLevelFilter.organizationUnitId(organizationId)
        ));
    }

    @GetMapping("/v1/organizations/{organizationId}/units/tree")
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
            permissions = {OrganizationPermissions.ORGANIZATION_UNIT_VIEW}
    )
    public ApiResponse<List<OrganizationUnitTreeResponse>> tree(@PathVariable String organizationId) {
        accessGuard.requireOrganization(organizationId);
        activeLevelFilter.requireWithinActiveOrganization(organizationId);
        return ApiResponse.success(organizationUnitService.tree(
                organizationId,
                activeLevelFilter.organizationUnitId(organizationId)
        ));
    }
}
