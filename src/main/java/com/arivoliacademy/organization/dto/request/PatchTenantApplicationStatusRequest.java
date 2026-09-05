package com.arivoliacademy.organization.dto.request;

import com.arivoliacademy.organization.domain.enums.TenantApplicationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatchTenantApplicationStatusRequest {

    @NotNull
    private TenantApplicationStatus status;
}
