package com.arivoliacademy.organization.mapper;

import com.arivoliacademy.organization.domain.entity.TenantEntity;
import com.arivoliacademy.organization.dto.request.CreateTenantRequest;
import com.arivoliacademy.organization.dto.request.UpdateTenantRequest;
import com.arivoliacademy.organization.dto.response.TenantResponse;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface TenantMapper {

    TenantResponse toResponse(TenantEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenantCode", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "businessDomainCode", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    TenantEntity toEntity(CreateTenantRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenantCode", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "businessDomainCode", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntity(UpdateTenantRequest request, @MappingTarget TenantEntity entity);
}
