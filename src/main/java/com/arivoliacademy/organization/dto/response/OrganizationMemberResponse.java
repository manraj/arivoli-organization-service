package com.arivoliacademy.organization.dto.response;

import com.arivoliacademy.organization.domain.enums.OrganizationMemberStatus;
import com.arivoliacademy.organization.domain.enums.OrganizationMemberType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationMemberResponse {

    private String id;
    private String tenantId;
    private String organizationId;
    private String organizationUnitId;
    private String userId;
    private OrganizationMemberType memberType;
    private OrganizationMemberStatus status;
    private Instant joinedAt;
    private Instant createdDate;
    private Instant updatedDate;
    private Long version;
}
