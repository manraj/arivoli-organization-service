package com.arivoliacademy.organization.dto.response;

import com.arivoliacademy.organization.domain.enums.OrganizationStatus;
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
public class OrganizationResponse {

    private String id;
    private String tenantId;
    private String organizationCode;
    private String name;
    private String displayName;
    private String type;
    private OrganizationStatus status;
    private Map<String, Object> attributes;
    private Instant createdDate;
    private Instant updatedDate;
    private Long version;
}
