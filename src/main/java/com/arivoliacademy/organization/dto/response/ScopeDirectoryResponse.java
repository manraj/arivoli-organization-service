package com.arivoliacademy.organization.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScopeDirectoryResponse {

    @Builder.Default
    private List<ScopeDirectoryEntry> tenants = new ArrayList<>();

    @Builder.Default
    private List<ScopeDirectoryEntry> organizations = new ArrayList<>();

    @Builder.Default
    private List<ScopeDirectoryEntry> organizationUnits = new ArrayList<>();
}
