package com.arivoliacademy.organization.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.security.access.AccessGuard;
import com.arivoliacademy.maan.security.annotation.RequireAccess;
import com.arivoliacademy.maan.security.role.PlatformRoles;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.organization.application.LocationService;
import com.arivoliacademy.organization.config.OrganizationPermissions;
import com.arivoliacademy.organization.dto.request.CreateLocationRequest;
import com.arivoliacademy.organization.dto.request.UpdateLocationRequest;
import com.arivoliacademy.organization.dto.response.LocationResponse;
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
public class LocationController {

    private final LocationService locationService;
    private final AccessGuard accessGuard;
    private final ActiveLevelFilter activeLevelFilter;

    @PostMapping("/v1/locations")
    @RequireAccess(
            roles = {
                    PlatformRoles.SUPER_ADMIN,
                    PlatformRoles.TENANT_ADMIN,
                    PlatformRoles.ORG_ADMIN,
                    PlatformRoles.ORG_UNIT_ADMIN,
                    PlatformRoles.ORG_MANAGER,
                    PlatformRoles.ECOM_ADMIN
            },
            permissions = {OrganizationPermissions.ORGANIZATION_LOCATION_CREATE}
    )
    public ResponseEntity<ApiResponse<LocationResponse>> create(@Valid @RequestBody CreateLocationRequest request) {
        request.setTenantId(accessGuard.resolveTenantIdForWrite(request.getTenantId()));
        accessGuard.requireOrganization(request.getOrganizationId());
        return ApiResponseHelper.created(locationService.create(request));
    }

    @GetMapping("/v1/locations/{id}")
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
            permissions = {OrganizationPermissions.ORGANIZATION_LOCATION_VIEW}
    )
    public ApiResponse<LocationResponse> get(@PathVariable String id) {
        LocationResponse existing = locationService.get(id);
        accessGuard.requireTenant(existing.getTenantId());
        accessGuard.requireOrganization(existing.getOrganizationId());
        return ApiResponse.success(existing);
    }

    @GetMapping("/v1/locations")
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
            permissions = {OrganizationPermissions.ORGANIZATION_LOCATION_VIEW}
    )
    public ApiResponse<PageResponse<LocationResponse>> list(
            @RequestParam(required = false) String organizationId,
            @RequestParam(required = false) String tenantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.success(locationService.list(
                activeLevelFilter.organizationId(organizationId),
                activeLevelFilter.tenantId(tenantId),
                page,
                size
        ));
    }

    @PutMapping("/v1/locations/{id}")
    @RequireAccess(
            roles = {
                    PlatformRoles.SUPER_ADMIN,
                    PlatformRoles.TENANT_ADMIN,
                    PlatformRoles.ORG_ADMIN,
                    PlatformRoles.ORG_UNIT_ADMIN,
                    PlatformRoles.ORG_MANAGER,
                    PlatformRoles.ECOM_ADMIN
            },
            permissions = {OrganizationPermissions.ORGANIZATION_LOCATION_UPDATE}
    )
    public ApiResponse<LocationResponse> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateLocationRequest request
    ) {
        LocationResponse existing = locationService.get(id);
        accessGuard.requireTenant(existing.getTenantId());
        accessGuard.requireOrganization(existing.getOrganizationId());
        return ApiResponse.success(locationService.update(id, request));
    }

    @GetMapping("/v1/organizations/{organizationId}/locations")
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
            permissions = {OrganizationPermissions.ORGANIZATION_LOCATION_VIEW}
    )
    public ApiResponse<List<LocationResponse>> listByOrganization(@PathVariable String organizationId) {
        accessGuard.requireOrganization(organizationId);
        activeLevelFilter.requireWithinActiveOrganization(organizationId);
        return ApiResponse.success(locationService.listByOrganization(organizationId));
    }
}
