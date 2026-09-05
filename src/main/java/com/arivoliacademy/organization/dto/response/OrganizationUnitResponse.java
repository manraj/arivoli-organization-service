package com.arivoliacademy.organization.dto.response;

import com.arivoliacademy.organization.domain.enums.OrganizationUnitStatus;
import com.arivoliacademy.organization.domain.enums.OrganizationUnitType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationUnitResponse {

    private String id;
    private String tenantId;
    private String organizationId;
    private String parentUnitId;
    private String unitCode;
    private String name;
    private OrganizationUnitType type;
    private OrganizationUnitStatus status;
    private Instant createdDate;
    private Instant updatedDate;
    private Long version;
}
