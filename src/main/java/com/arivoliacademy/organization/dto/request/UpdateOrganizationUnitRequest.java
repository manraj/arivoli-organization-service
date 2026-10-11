package com.arivoliacademy.organization.dto.request;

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
public class UpdateOrganizationUnitRequest {

    private String parentUnitId;

    @NotBlank
    @Size(max = 150)
    private String name;

    @NotBlank
    @Size(max = 40)
    private String type;

    private String locationId;

    private Map<String, Object> attributes;
}
