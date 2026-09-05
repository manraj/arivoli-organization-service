package com.arivoliacademy.organization.dto.request;

import com.arivoliacademy.organization.domain.enums.ApplicationCode;
import com.arivoliacademy.organization.domain.enums.TenantApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateTenantApplicationRequest {

    @NotBlank
    private String tenantId;

    @NotNull
    private ApplicationCode applicationCode;

    private TenantApplicationStatus status;
}
