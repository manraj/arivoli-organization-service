package com.arivoliacademy.organization.mapper;

import com.arivoliacademy.organization.domain.entity.LocationEntity;
import com.arivoliacademy.organization.dto.request.CreateLocationRequest;
import com.arivoliacademy.organization.dto.request.UpdateLocationRequest;
import com.arivoliacademy.organization.dto.response.LocationResponse;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface LocationMapper {

    LocationResponse toResponse(LocationEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "locationCode", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    LocationEntity toEntity(CreateLocationRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenantId", ignore = true)
    @Mapping(target = "organizationId", ignore = true)
    @Mapping(target = "locationCode", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntity(UpdateLocationRequest request, @MappingTarget LocationEntity entity);
}
