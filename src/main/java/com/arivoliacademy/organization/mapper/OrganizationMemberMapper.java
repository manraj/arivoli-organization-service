package com.arivoliacademy.organization.mapper;

import com.arivoliacademy.organization.domain.entity.OrganizationMemberEntity;
import com.arivoliacademy.organization.dto.request.CreateOrganizationMemberRequest;
import com.arivoliacademy.organization.dto.request.UpdateOrganizationMemberRequest;
import com.arivoliacademy.organization.dto.response.OrganizationMemberResponse;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface OrganizationMemberMapper {

    OrganizationMemberResponse toResponse(OrganizationMemberEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "joinedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    OrganizationMemberEntity toEntity(CreateOrganizationMemberRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenantId", ignore = true)
    @Mapping(target = "organizationId", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "joinedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntity(UpdateOrganizationMemberRequest request, @MappingTarget OrganizationMemberEntity entity);
}
