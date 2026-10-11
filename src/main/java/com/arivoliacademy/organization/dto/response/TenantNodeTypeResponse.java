package com.arivoliacademy.organization.dto.response;

import com.arivoliacademy.organization.domain.enums.NodeLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * A type the tenant may create. {@code name} / {@code pluralName} are what the UI shows: the tenant's label
 * override when set, otherwise the platform default.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantNodeTypeResponse {

    private String typeCode;
    private NodeLevel level;
    private String name;
    private String pluralName;
    private String label;
    private String pluralLabel;
    private List<String> capabilities;
}
