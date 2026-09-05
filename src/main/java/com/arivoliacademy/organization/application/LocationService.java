package com.arivoliacademy.organization.application;

import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.core.exception.BadRequestException;
import com.arivoliacademy.maan.core.exception.ConflictException;
import com.arivoliacademy.maan.core.exception.ResourceNotFoundException;
import com.arivoliacademy.organization.domain.entity.LocationEntity;
import com.arivoliacademy.organization.domain.entity.OrganizationEntity;
import com.arivoliacademy.organization.domain.enums.LocationStatus;
import com.arivoliacademy.organization.domain.repository.LocationRepository;
import com.arivoliacademy.organization.dto.request.CreateLocationRequest;
import com.arivoliacademy.organization.dto.request.UpdateLocationRequest;
import com.arivoliacademy.organization.dto.response.LocationResponse;
import com.arivoliacademy.organization.mapper.LocationMapper;
import com.arivoliacademy.organization.util.CodeNormalizer;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationService {

    private final LocationRepository locationRepository;
    private final LocationMapper locationMapper;
    private final OrganizationService organizationService;
    private final TenantService tenantService;

    @Transactional
    public LocationResponse create(CreateLocationRequest request) {
        tenantService.requireTenant(request.getTenantId());
        OrganizationEntity organization = organizationService.requireById(request.getOrganizationId());
        if (!organization.getTenantId().equals(request.getTenantId())) {
            throw new BadRequestException("Organization does not belong to the given tenant");
        }

        String locationCode = CodeNormalizer.normalize(request.getLocationCode());
        if (locationRepository.existsByOrganizationIdAndLocationCodeIgnoreCase(request.getOrganizationId(), locationCode)) {
            throw new ConflictException("Location code already exists for organization: " + locationCode);
        }

        LocationEntity entity = locationMapper.toEntity(request);
        entity.setLocationCode(locationCode);
        entity.setStatus(request.getStatus() != null ? request.getStatus() : LocationStatus.ACTIVE);
        return locationMapper.toResponse(locationRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public LocationResponse get(String id) {
        return locationMapper.toResponse(requireById(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<LocationResponse> list(String organizationId, String tenantId, int page, int size) {
        Specification<LocationEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (StringUtils.hasText(organizationId)) {
                predicates = cb.and(predicates, cb.equal(root.get("organizationId"), organizationId));
            }
            if (StringUtils.hasText(tenantId)) {
                predicates = cb.and(predicates, cb.equal(root.get("tenantId"), tenantId));
            }
            return predicates;
        };
        Page<LocationEntity> result = locationRepository.findAll(spec, PageRequest.of(page, size));
        return PageResponse.of(
                result.getContent().stream().map(locationMapper::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements()
        );
    }

    @Transactional
    public LocationResponse update(String id, UpdateLocationRequest request) {
        LocationEntity entity = requireById(id);
        locationMapper.updateEntity(request, entity);
        return locationMapper.toResponse(locationRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<LocationResponse> listByOrganization(String organizationId) {
        organizationService.requireById(organizationId);
        return locationRepository.findByOrganizationId(organizationId).stream()
                .map(locationMapper::toResponse)
                .toList();
    }

    private LocationEntity requireById(String id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location", id));
    }
}
