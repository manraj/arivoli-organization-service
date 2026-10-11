package com.arivoliacademy.organization.dto.response;

import com.arivoliacademy.organization.domain.enums.OrganizationUnitStatus;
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
    private String type;
    private OrganizationUnitStatus status;
    private String locationId;

    @Builder.Default
    private List<OrganizationUnitTreeResponse> children = new ArrayList<>();
}
