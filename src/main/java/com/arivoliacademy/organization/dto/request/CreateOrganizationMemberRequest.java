package com.arivoliacademy.organization.dto.request;

import com.arivoliacademy.organization.domain.enums.OrganizationMemberStatus;
import com.arivoliacademy.organization.domain.enums.OrganizationMemberType;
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
public class CreateOrganizationMemberRequest {

    @NotBlank
    private String tenantId;

    @NotBlank
    private String organizationId;

    private String organizationUnitId;

    @NotBlank
    private String userId;

    @NotNull
    private OrganizationMemberType memberType;

    private OrganizationMemberStatus status;
}
