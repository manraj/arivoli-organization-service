package com.arivoliacademy.organization.dto.response;

import com.arivoliacademy.organization.domain.enums.OrganizationUnitStatus;
import com.arivoliacademy.organization.domain.enums.OrganizationUnitType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationUnitTreeResponse {

    private String id;
    private String tenantId;
    private String organizationId;
    private String parentUnitId;
    private String unitCode;
    private String name;
    private OrganizationUnitType type;
    private OrganizationUnitStatus status;

    @Builder.Default
    private List<OrganizationUnitTreeResponse> children = new ArrayList<>();
}
