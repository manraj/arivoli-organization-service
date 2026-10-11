package com.arivoliacademy.organization.dto.response;

import com.arivoliacademy.organization.domain.enums.OrganizationUnitStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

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
    private String type;
    private OrganizationUnitStatus status;
    private String locationId;
    private Map<String, Object> attributes;
    private Instant createdDate;
    private Instant updatedDate;
    private Long version;
}
