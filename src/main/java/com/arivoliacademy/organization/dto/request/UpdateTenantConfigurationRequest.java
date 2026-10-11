package com.arivoliacademy.organization.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Sets the tenant's business domain and allowed types. When {@code types} is omitted the domain's template is used.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTenantConfigurationRequest {

    @NotBlank
    @Size(max = 40)
    private String businessDomainCode;

    @Valid
    private List<AllowedType> types;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AllowedType {

        @NotBlank
        @Size(max = 40)
        private String typeCode;

        @Size(max = 100)
        private String label;

        @Size(max = 100)
        private String pluralLabel;
    }
}
