package com.arivoliacademy.organization.dto.request;

import com.arivoliacademy.organization.domain.enums.OrganizationMemberStatus;
import com.arivoliacademy.organization.domain.enums.OrganizationMemberType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateOrganizationMemberRequest {

    private String organizationUnitId;

    @NotNull
    private OrganizationMemberType memberType;

    @NotNull
    private OrganizationMemberStatus status;
}
