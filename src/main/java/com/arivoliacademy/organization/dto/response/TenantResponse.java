package com.arivoliacademy.organization.dto.response;

import com.arivoliacademy.organization.domain.enums.TenantStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantResponse {

    private String id;
    private String tenantCode;
    private String name;
    private String displayName;
    private TenantStatus status;
    private String timezone;
    private String defaultLocale;
    private String businessDomainCode;
    private Instant createdDate;
    private Instant updatedDate;
    private Long version;
}
