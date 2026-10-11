package com.arivoliacademy.organization.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusinessDomainResponse {

    private String code;
    private String name;
    private String description;
    private List<String> typeCodes;
}
