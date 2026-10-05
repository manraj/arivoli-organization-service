package com.arivoliacademy.organization.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.organization.application.ScopeDirectoryService;
import com.arivoliacademy.organization.dto.request.ScopeDirectoryLookupRequest;
import com.arivoliacademy.organization.dto.response.ScopeDirectoryResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Any signed-in user may resolve names for the levels they hold roles in; the active token may
 * belong to a different level than the one being labelled, so no role or scope check applies.
 */
@RestController
@RequestMapping("/v1/scope-directory")
@RequiredArgsConstructor
public class ScopeDirectoryController {

    private final ScopeDirectoryService scopeDirectoryService;

    @PostMapping("/lookup")
    public ApiResponse<ScopeDirectoryResponse> lookup(@Valid @RequestBody ScopeDirectoryLookupRequest request) {
        return ApiResponse.success(scopeDirectoryService.lookup(request));
    }
}
