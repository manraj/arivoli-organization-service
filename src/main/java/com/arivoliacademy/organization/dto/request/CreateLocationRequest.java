package com.arivoliacademy.organization.dto.request;

import com.arivoliacademy.organization.domain.enums.LocationStatus;
import com.arivoliacademy.organization.domain.enums.LocationType;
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
public class CreateLocationRequest {

    @NotBlank
    private String tenantId;

    @NotBlank
    private String organizationId;

    @NotBlank
    @Size(max = 50)
    private String locationCode;

    @NotBlank
    @Size(max = 150)
    private String name;

    @NotNull
    private LocationType type;

    @Size(max = 255)
    private String addressLine1;

    @Size(max = 255)
    private String addressLine2;

    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String state;

    @Size(max = 20)
    private String postalCode;

    @Size(max = 10)
    private String countryCode;

    @Size(max = 64)
    private String timezone;

    private LocationStatus status;
}
