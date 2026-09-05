package com.arivoliacademy.organization.dto.request;

import com.arivoliacademy.organization.domain.enums.OrganizationUnitStatus;
import com.arivoliacademy.organization.domain.enums.OrganizationUnitType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrganizationUnitRequest {

    @NotBlank
    private String tenantId;

    @NotBlank
    private String organizationId;

    private String parentUnitId;

    @NotBlank
    @Size(max = 50)
    private String unitCode;

    @NotBlank
    @Size(max = 150)
    private String name;

    @NotNull
    private OrganizationUnitType type;

    private OrganizationUnitStatus status;
}
