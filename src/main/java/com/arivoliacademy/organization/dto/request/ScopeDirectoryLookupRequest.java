package com.arivoliacademy.organization.dto.request;

import jakarta.validation.constraints.Size;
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
public class ScopeDirectoryLookupRequest {

    public static final int MAX_IDS_PER_TYPE = 100;

    @Builder.Default
    @Size(max = MAX_IDS_PER_TYPE)
    private List<String> tenantIds = new ArrayList<>();

    @Builder.Default
    @Size(max = MAX_IDS_PER_TYPE)
    private List<String> organizationIds = new ArrayList<>();

    @Builder.Default
    @Size(max = MAX_IDS_PER_TYPE)
    private List<String> organizationUnitIds = new ArrayList<>();
}
