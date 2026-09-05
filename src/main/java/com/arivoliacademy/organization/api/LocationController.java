package com.arivoliacademy.organization.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.organization.application.LocationService;
import com.arivoliacademy.organization.config.OrganizationPermissions;
import com.arivoliacademy.organization.dto.request.CreateLocationRequest;
import com.arivoliacademy.organization.dto.request.UpdateLocationRequest;
import com.arivoliacademy.organization.dto.response.LocationResponse;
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
public class LocationController {

    private final LocationService locationService;

    @PostMapping("/v1/locations")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_LOCATION_CREATE + "')")
    public ResponseEntity<ApiResponse<LocationResponse>> create(@Valid @RequestBody CreateLocationRequest request) {
        return ApiResponseHelper.created(locationService.create(request));
    }

    @GetMapping("/v1/locations/{id}")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_LOCATION_VIEW + "')")
    public ApiResponse<LocationResponse> get(@PathVariable String id) {
        return ApiResponse.success(locationService.get(id));
    }

    @GetMapping("/v1/locations")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_LOCATION_VIEW + "')")
    public ApiResponse<PageResponse<LocationResponse>> list(
            @RequestParam(required = false) String organizationId,
            @RequestParam(required = false) String tenantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.success(locationService.list(organizationId, tenantId, page, size));
    }

    @PutMapping("/v1/locations/{id}")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_LOCATION_UPDATE + "')")
    public ApiResponse<LocationResponse> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateLocationRequest request
    ) {
        return ApiResponse.success(locationService.update(id, request));
    }

    @GetMapping("/v1/organizations/{organizationId}/locations")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_LOCATION_VIEW + "')")
    public ApiResponse<List<LocationResponse>> listByOrganization(@PathVariable String organizationId) {
        return ApiResponse.success(locationService.listByOrganization(organizationId));
    }
}
