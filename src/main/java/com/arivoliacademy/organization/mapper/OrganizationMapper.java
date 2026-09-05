package com.arivoliacademy.organization.mapper;

import com.arivoliacademy.organization.domain.entity.OrganizationEntity;
import com.arivoliacademy.organization.dto.request.CreateOrganizationRequest;
import com.arivoliacademy.organization.dto.request.UpdateOrganizationRequest;
import com.arivoliacademy.organization.dto.response.OrganizationResponse;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface OrganizationMapper {

    OrganizationResponse toResponse(OrganizationEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organizationCode", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    OrganizationEntity toEntity(CreateOrganizationRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenantId", ignore = true)
    @Mapping(target = "organizationCode", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntity(UpdateOrganizationRequest request, @MappingTarget OrganizationEntity entity);
}
