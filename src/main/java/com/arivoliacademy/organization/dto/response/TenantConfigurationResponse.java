package com.arivoliacademy.organization.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantConfigurationResponse {

    private String tenantId;
    private String businessDomainCode;
    private List<TenantNodeTypeResponse> types;
}
