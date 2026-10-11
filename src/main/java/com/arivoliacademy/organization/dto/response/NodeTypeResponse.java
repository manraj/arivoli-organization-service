package com.arivoliacademy.organization.dto.response;

import com.arivoliacademy.organization.domain.enums.NodeLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NodeTypeResponse {

    private String code;
    private NodeLevel level;
    private String name;
    private String pluralName;
    private List<String> capabilities;
}
