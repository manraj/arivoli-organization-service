package com.arivoliacademy.organization.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScopeDirectoryEntry {

    private String id;
    private String name;
    private String tenantId;
    private String organizationId;
    private String status;
}
