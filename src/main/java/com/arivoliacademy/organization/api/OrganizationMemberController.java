package com.arivoliacademy.organization.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.security.access.AccessGuard;
import com.arivoliacademy.maan.security.annotation.RequireAccess;
import com.arivoliacademy.maan.security.role.PlatformRoles;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.organization.application.OrganizationMemberService;
import com.arivoliacademy.organization.config.OrganizationPermissions;
import com.arivoliacademy.organization.dto.request.CreateOrganizationMemberRequest;
import com.arivoliacademy.organization.dto.request.UpdateOrganizationMemberRequest;
import com.arivoliacademy.organization.dto.response.OrganizationMemberResponse;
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
public class OrganizationMemberController {

    private final OrganizationMemberService organizationMemberService;
    private final AccessGuard accessGuard;
    private final ActiveLevelFilter activeLevelFilter;

    @PostMapping("/v1/organization-members")
    @RequireAccess(
            roles = {PlatformRoles.SUPER_ADMIN, PlatformRoles.TENANT_ADMIN, PlatformRoles.ORG_ADMIN},
            permissions = {OrganizationPermissions.ORGANIZATION_MEMBER_CREATE}
    )
    public ResponseEntity<ApiResponse<OrganizationMemberResponse>> create(
            @Valid @RequestBody CreateOrganizationMemberRequest request
    ) {
        request.setTenantId(accessGuard.resolveTenantIdForWrite(request.getTenantId()));
        accessGuard.requireOrganization(request.getOrganizationId());
        return ApiResponseHelper.created(organizationMemberService.create(request));
    }

    @GetMapping("/v1/organization-members/{id}")
    @RequireAccess(
            roles = {
                    PlatformRoles.SUPER_ADMIN,
                    PlatformRoles.TENANT_ADMIN,
                    PlatformRoles.ORG_ADMIN,
                    PlatformRoles.ORG_UNIT_ADMIN,
                    PlatformRoles.ORG_MANAGER,
                    PlatformRoles.ECOM_ADMIN,
                    PlatformRoles.ECOM_MANAGER
            },
            permissions = {OrganizationPermissions.ORGANIZATION_MEMBER_VIEW}
    )
    public ApiResponse<OrganizationMemberResponse> get(@PathVariable String id) {
        OrganizationMemberResponse existing = organizationMemberService.get(id);
        accessGuard.requireTenant(existing.getTenantId());
        accessGuard.requireOrganization(existing.getOrganizationId());
        return ApiResponse.success(existing);
    }

    @GetMapping("/v1/organization-members")
    @RequireAccess(
            roles = {
                    PlatformRoles.SUPER_ADMIN,
                    PlatformRoles.TENANT_ADMIN,
                    PlatformRoles.ORG_ADMIN,
                    PlatformRoles.ORG_UNIT_ADMIN,
                    PlatformRoles.ORG_MANAGER,
                    PlatformRoles.ECOM_ADMIN,
                    PlatformRoles.ECOM_MANAGER
            },
            permissions = {OrganizationPermissions.ORGANIZATION_MEMBER_VIEW}
    )
    public ApiResponse<PageResponse<OrganizationMemberResponse>> list(
            @RequestParam(required = false) String organizationId,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String tenantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.success(organizationMemberService.list(
                activeLevelFilter.organizationId(organizationId),
                userId,
                activeLevelFilter.tenantId(tenantId),
                page,
                size
        ));
    }

    @PutMapping("/v1/organization-members/{id}")
    @RequireAccess(
            roles = {PlatformRoles.SUPER_ADMIN, PlatformRoles.TENANT_ADMIN, PlatformRoles.ORG_ADMIN},
            permissions = {OrganizationPermissions.ORGANIZATION_MEMBER_UPDATE}
    )
    public ApiResponse<OrganizationMemberResponse> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateOrganizationMemberRequest request
    ) {
        OrganizationMemberResponse existing = organizationMemberService.get(id);
        accessGuard.requireTenant(existing.getTenantId());
        accessGuard.requireOrganization(existing.getOrganizationId());
        return ApiResponse.success(organizationMemberService.update(id, request));
    }

    @GetMapping("/v1/organizations/{organizationId}/members")
    @RequireAccess(
            roles = {
                    PlatformRoles.SUPER_ADMIN,
                    PlatformRoles.TENANT_ADMIN,
                    PlatformRoles.ORG_ADMIN,
                    PlatformRoles.ORG_UNIT_ADMIN,
                    PlatformRoles.ORG_MANAGER,
                    PlatformRoles.ECOM_ADMIN,
                    PlatformRoles.ECOM_MANAGER
            },
            permissions = {OrganizationPermissions.ORGANIZATION_MEMBER_VIEW}
    )
    public ApiResponse<List<OrganizationMemberResponse>> listByOrganization(@PathVariable String organizationId) {
        accessGuard.requireOrganization(organizationId);
        activeLevelFilter.requireWithinActiveOrganization(organizationId);
        return ApiResponse.success(organizationMemberService.listByOrganization(organizationId));
    }

    @GetMapping("/v1/users/{userId}/organization-memberships")
    @RequireAccess(
            roles = {
                    PlatformRoles.SUPER_ADMIN,
                    PlatformRoles.TENANT_ADMIN,
                    PlatformRoles.ORG_ADMIN,
                    PlatformRoles.ORG_UNIT_ADMIN,
                    PlatformRoles.ORG_MANAGER,
                    PlatformRoles.ECOM_ADMIN,
                    PlatformRoles.ECOM_MANAGER
            },
            permissions = {OrganizationPermissions.ORGANIZATION_MEMBER_VIEW}
    )
    public ApiResponse<List<OrganizationMemberResponse>> listByUser(@PathVariable String userId) {
        return ApiResponse.success(organizationMemberService.listByUser(userId));
    }
}
