package com.arivoliacademy.organization.dto.response;

import com.arivoliacademy.organization.domain.enums.LocationStatus;
import com.arivoliacademy.organization.domain.enums.LocationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationResponse {

    private String id;
    private String tenantId;
    private String organizationId;
    private String locationCode;
    private String name;
    private LocationType type;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String postalCode;
    private String countryCode;
    private String timezone;
    private LocationStatus status;
    private Instant createdDate;
    private Instant updatedDate;
    private Long version;
}
