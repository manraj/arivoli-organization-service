package com.arivoliacademy.organization.dto.response;

import com.arivoliacademy.organization.domain.enums.ApplicationCode;
import com.arivoliacademy.organization.domain.enums.TenantApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantApplicationResponse {

    private String id;
    private String tenantId;
    private ApplicationCode applicationCode;
    private TenantApplicationStatus status;
    private Instant enabledAt;
    private Instant disabledAt;
    private Instant createdDate;
    private Instant updatedDate;
    private Long version;
}
