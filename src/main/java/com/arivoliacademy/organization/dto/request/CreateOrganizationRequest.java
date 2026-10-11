package com.arivoliacademy.organization.dto.request;

import com.arivoliacademy.organization.domain.enums.OrganizationStatus;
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
public class CreateOrganizationRequest {

    @NotBlank
    private String tenantId;

    @NotBlank
    @Size(max = 50)
    private String organizationCode;

    @NotBlank
    @Size(max = 150)
    private String name;

    @Size(max = 200)
    private String displayName;

    @NotBlank
    @Size(max = 40)
    private String type;

    private OrganizationStatus status;

    private Map<String, Object> attributes;
}
