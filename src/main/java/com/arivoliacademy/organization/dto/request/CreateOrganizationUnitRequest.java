package com.arivoliacademy.organization.dto.request;

import com.arivoliacademy.organization.domain.enums.OrganizationUnitStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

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

    @NotBlank
    @Size(max = 40)
    private String type;

    private OrganizationUnitStatus status;

    private String locationId;

    private Map<String, Object> attributes;
}
