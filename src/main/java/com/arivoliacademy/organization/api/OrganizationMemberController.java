package com.arivoliacademy.organization.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.web.helper.ApiResponseHelper;
import com.arivoliacademy.organization.application.OrganizationMemberService;
import com.arivoliacademy.organization.config.OrganizationPermissions;
import com.arivoliacademy.organization.dto.request.CreateOrganizationMemberRequest;
import com.arivoliacademy.organization.dto.request.UpdateOrganizationMemberRequest;
import com.arivoliacademy.organization.dto.response.OrganizationMemberResponse;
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
public class OrganizationMemberController {

    private final OrganizationMemberService organizationMemberService;

    @PostMapping("/v1/organization-members")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_MEMBER_CREATE + "')")
    public ResponseEntity<ApiResponse<OrganizationMemberResponse>> create(
            @Valid @RequestBody CreateOrganizationMemberRequest request
    ) {
        return ApiResponseHelper.created(organizationMemberService.create(request));
    }

    @GetMapping("/v1/organization-members/{id}")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_MEMBER_VIEW + "')")
    public ApiResponse<OrganizationMemberResponse> get(@PathVariable String id) {
        return ApiResponse.success(organizationMemberService.get(id));
    }

    @GetMapping("/v1/organization-members")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_MEMBER_VIEW + "')")
    public ApiResponse<PageResponse<OrganizationMemberResponse>> list(
            @RequestParam(required = false) String organizationId,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String tenantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.success(organizationMemberService.list(organizationId, userId, tenantId, page, size));
    }

    @PutMapping("/v1/organization-members/{id}")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_MEMBER_UPDATE + "')")
    public ApiResponse<OrganizationMemberResponse> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateOrganizationMemberRequest request
    ) {
        return ApiResponse.success(organizationMemberService.update(id, request));
    }

    @GetMapping("/v1/organizations/{organizationId}/members")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_MEMBER_VIEW + "')")
    public ApiResponse<List<OrganizationMemberResponse>> listByOrganization(@PathVariable String organizationId) {
        return ApiResponse.success(organizationMemberService.listByOrganization(organizationId));
    }

    @GetMapping("/v1/users/{userId}/organization-memberships")
    @PreAuthorize("hasAuthority('" + OrganizationPermissions.ORGANIZATION_MEMBER_VIEW + "')")
    public ApiResponse<List<OrganizationMemberResponse>> listByUser(@PathVariable String userId) {
        return ApiResponse.success(organizationMemberService.listByUser(userId));
    }
}
