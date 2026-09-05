package com.arivoliacademy.organization.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.organization.application.TenantService;
import com.arivoliacademy.organization.config.OrganizationPermissions;
import com.arivoliacademy.organization.domain.enums.TenantStatus;
import com.arivoliacademy.organization.dto.request.CreateTenantRequest;
import com.arivoliacademy.organization.dto.request.PatchTenantStatusRequest;
import com.arivoliacademy.organization.dto.request.UpdateTenantRequest;
import com.arivoliacademy.organization.dto.response.TenantResponse;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    @PostMapping
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_TENANT_CREATE + "')")
    public ResponseEntity<ApiResponse<TenantResponse>> create(@Valid @RequestBody CreateTenantRequest request) {
        return ApiResponseHelper.created(tenantService.create(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_TENANT_VIEW + "')")
    public ApiResponse<TenantResponse> get(@PathVariable String id) {
        return ApiResponse.success(tenantService.get(id));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_TENANT_VIEW + "')")
    public ApiResponse<PageResponse<TenantResponse>> list(
            @RequestParam(required = false) String tenantCode,
            @RequestParam(required = false) TenantStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.success(tenantService.list(tenantCode, status, search, page, size));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_TENANT_UPDATE + "')")
    public ApiResponse<TenantResponse> update(@PathVariable String id, @Valid @RequestBody UpdateTenantRequest request) {
        return ApiResponse.success(tenantService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_TENANT_UPDATE + "')")
    public ApiResponse<TenantResponse> patchStatus(
            @PathVariable String id,
            @Valid @RequestBody PatchTenantStatusRequest request
    ) {
        return ApiResponse.success(tenantService.patchStatus(id, request));
    }
}
