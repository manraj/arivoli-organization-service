package com.arivoliacademy.organization.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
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
import org.springframework.security.access.prepost.PreAuthorize;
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

    @PostMapping("/v1/organizations")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_CREATE + "')")
    public ResponseEntity<ApiResponse<OrganizationResponse>> create(@Valid @RequestBody CreateOrganizationRequest request) {
        return ApiResponseHelper.created(organizationService.create(request));
    }

    @GetMapping("/v1/organizations/{id}")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_VIEW + "')")
    public ApiResponse<OrganizationResponse> get(
            @PathVariable String id,
            @RequestParam(required = false) String tenantId
    ) {
        if (tenantId != null && !tenantId.isBlank()) {
            return ApiResponse.success(organizationService.get(tenantId, id));
        }
        return ApiResponse.success(organizationService.getById(id));
    }

    @GetMapping("/v1/organizations")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_VIEW + "')")
    public ApiResponse<PageResponse<OrganizationResponse>> list(
            @RequestParam(required = false) String tenantId,
            @RequestParam(required = false) OrganizationStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.success(organizationService.list(tenantId, status, search, page, size));
    }

    @PutMapping("/v1/organizations/{id}")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_UPDATE + "')")
    public ApiResponse<OrganizationResponse> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateOrganizationRequest request
    ) {
        return ApiResponse.success(organizationService.update(id, request));
    }

    @PatchMapping("/v1/organizations/{id}/status")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_UPDATE + "')")
    public ApiResponse<OrganizationResponse> patchStatus(
            @PathVariable String id,
            @Valid @RequestBody PatchOrganizationStatusRequest request
    ) {
        return ApiResponse.success(organizationService.patchStatus(id, request));
    }

    @GetMapping("/v1/tenants/{tenantId}/organizations")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_VIEW + "')")
    public ApiResponse<List<OrganizationResponse>> listByTenant(@PathVariable String tenantId) {
        return ApiResponse.success(organizationService.listByTenant(tenantId));
    }
}
