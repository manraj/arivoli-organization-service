package com.arivoliacademy.organization.mapper;

import com.arivoliacademy.organization.domain.entity.TenantApplicationEntity;
import com.arivoliacademy.organization.dto.request.CreateTenantApplicationRequest;
import com.arivoliacademy.organization.dto.response.TenantApplicationResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TenantApplicationMapper {

    TenantApplicationResponse toResponse(TenantApplicationEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "enabledAt", ignore = true)
    @Mapping(target = "disabledAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    TenantApplicationEntity toEntity(CreateTenantApplicationRequest request);
}
