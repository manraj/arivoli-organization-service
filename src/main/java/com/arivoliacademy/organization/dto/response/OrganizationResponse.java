package com.arivoliacademy.organization.dto.response;

import com.arivoliacademy.organization.domain.enums.OrganizationStatus;
import com.arivoliacademy.organization.domain.enums.OrganizationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationResponse {

    private String id;
    private String tenantId;
    private String organizationCode;
    private String name;
    private String displayName;
    private OrganizationType type;
    private OrganizationStatus status;
    private String parentOrganizationId;
    private Instant createdDate;
    private Instant updatedDate;
    private Long version;
}
