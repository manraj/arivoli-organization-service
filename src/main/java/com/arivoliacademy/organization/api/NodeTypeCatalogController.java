package com.arivoliacademy.organization.api;

import com.arivoliacademy.maan.core.api.ApiResponse;
import com.arivoliacademy.organization.application.NodeTypeService;
import com.arivoliacademy.organization.dto.response.BusinessDomainResponse;
import com.arivoliacademy.organization.dto.response.NodeTypeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class NodeTypeCatalogController {

    private final NodeTypeService nodeTypeService;

    @GetMapping("/business-domains")
    public ApiResponse<List<BusinessDomainResponse>> listBusinessDomains() {
        return ApiResponse.success(nodeTypeService.listBusinessDomains());
    }

    @GetMapping("/node-types")
    public ApiResponse<List<NodeTypeResponse>> listNodeTypes() {
        return ApiResponse.success(nodeTypeService.listNodeTypes());
    }
}
