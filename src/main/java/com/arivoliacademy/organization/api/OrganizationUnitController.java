package com.arivoliacademy.organization.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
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
import org.springframework.security.access.prepost.PreAuthorize;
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

    @PostMapping("/v1/organization-units")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_UNIT_CREATE + "')")
    public ResponseEntity<ApiResponse<OrganizationUnitResponse>> create(
            @Valid @RequestBody CreateOrganizationUnitRequest request
    ) {
        return ApiResponseHelper.created(organizationUnitService.create(request));
    }

    @GetMapping("/v1/organization-units/{id}")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_UNIT_VIEW + "')")
    public ApiResponse<OrganizationUnitResponse> get(@PathVariable String id) {
        return ApiResponse.success(organizationUnitService.get(id));
    }

    @GetMapping("/v1/organization-units")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_UNIT_VIEW + "')")
    public ApiResponse<PageResponse<OrganizationUnitResponse>> list(
            @RequestParam(required = false) String organizationId,
            @RequestParam(required = false) String tenantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.success(organizationUnitService.list(organizationId, tenantId, page, size));
    }

    @PutMapping("/v1/organization-units/{id}")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_UNIT_UPDATE + "')")
    public ApiResponse<OrganizationUnitResponse> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateOrganizationUnitRequest request
    ) {
        return ApiResponse.success(organizationUnitService.update(id, request));
    }

    @GetMapping("/v1/organizations/{organizationId}/units")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_UNIT_VIEW + "')")
    public ApiResponse<List<OrganizationUnitResponse>> listByOrganization(@PathVariable String organizationId) {
        return ApiResponse.success(organizationUnitService.listByOrganization(organizationId));
    }

    @GetMapping("/v1/organizations/{organizationId}/units/tree")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_UNIT_VIEW + "')")
    public ApiResponse<List<OrganizationUnitTreeResponse>> tree(@PathVariable String organizationId) {
        return ApiResponse.success(organizationUnitService.tree(organizationId));
    }
}
