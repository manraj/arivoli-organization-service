package com.arivoliacademy.organization.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.security.access.AccessGuard;
import com.arivoliacademy.maan.security.annotation.RequireAccess;
import com.arivoliacademy.maan.security.role.PlatformRoles;
import com.arivoliacademy.organization.application.NodeTypeService;
import com.arivoliacademy.organization.config.OrganizationPermissions;
import com.arivoliacademy.organization.dto.request.UpdateTenantConfigurationRequest;
import com.arivoliacademy.organization.dto.response.TenantConfigurationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * A tenant's business domain and allowed types. Everyone in the tenant reads them (menus and labels);
 * only SUPER_ADMIN changes them.
 */
@RestController
@RequestMapping("/v1/tenants/{tenantId}/node-types")
@RequiredArgsConstructor
public class TenantNodeTypeController {

    private final NodeTypeService nodeTypeService;
    private final AccessGuard accessGuard;

    @GetMapping
    public ApiResponse<TenantConfigurationResponse> get(@PathVariable String tenantId) {
        accessGuard.requireTenant(tenantId);
        return ApiResponse.success(nodeTypeService.getConfiguration(tenantId));
    }

    @PutMapping
    @RequireAccess(roles = {PlatformRoles.SUPER_ADMIN}, permissions = {OrganizationPermissions.ORGANIZATION_TENANT_UPDATE})
    public ApiResponse<TenantConfigurationResponse> update(
            @PathVariable String tenantId,
            @Valid @RequestBody UpdateTenantConfigurationRequest request
    ) {
        return ApiResponse.success(nodeTypeService.updateConfiguration(tenantId, request));
    }
}
