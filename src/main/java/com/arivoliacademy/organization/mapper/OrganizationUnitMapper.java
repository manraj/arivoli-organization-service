package com.arivoliacademy.organization.mapper;

import com.arivoliacademy.organization.domain.entity.OrganizationUnitEntity;
import com.arivoliacademy.organization.dto.request.CreateOrganizationUnitRequest;
import com.arivoliacademy.organization.dto.request.UpdateOrganizationUnitRequest;
import com.arivoliacademy.organization.dto.response.OrganizationUnitResponse;
import com.arivoliacademy.organization.dto.response.OrganizationUnitTreeResponse;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface OrganizationUnitMapper {

    OrganizationUnitResponse toResponse(OrganizationUnitEntity entity);

    @Mapping(target = "children", ignore = true)
    OrganizationUnitTreeResponse toTreeNode(OrganizationUnitEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unitCode", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    OrganizationUnitEntity toEntity(CreateOrganizationUnitRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenantId", ignore = true)
    @Mapping(target = "organizationId", ignore = true)
    @Mapping(target = "unitCode", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntity(UpdateOrganizationUnitRequest request, @MappingTarget OrganizationUnitEntity entity);
}
