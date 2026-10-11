package com.arivoliacademy.organization.application;

import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.core.exception.BadRequestException;
import com.arivoliacademy.maan.core.exception.ConflictException;
import com.arivoliacademy.maan.core.exception.ResourceNotFoundException;
import com.arivoliacademy.organization.domain.entity.OrganizationEntity;
import com.arivoliacademy.organization.domain.enums.OrganizationStatus;
import com.arivoliacademy.organization.domain.repository.OrganizationRepository;
import com.arivoliacademy.organization.dto.request.CreateOrganizationRequest;
import com.arivoliacademy.organization.dto.request.PatchOrganizationStatusRequest;
import com.arivoliacademy.organization.dto.request.UpdateOrganizationRequest;
import com.arivoliacademy.organization.dto.response.OrganizationResponse;
import com.arivoliacademy.organization.mapper.OrganizationMapper;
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
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationMapper organizationMapper;
    private final TenantService tenantService;

    @Transactional
    public OrganizationResponse create(CreateOrganizationRequest request) {
        tenantService.requireTenant(request.getTenantId());
        String organizationCode = CodeNormalizer.normalize(request.getOrganizationCode());
        if (organizationRepository.existsByTenantIdAndOrganizationCodeIgnoreCase(request.getTenantId(), organizationCode)) {
            throw new ConflictException("Organization code already exists for tenant: " + organizationCode);
        }

        validateParent(request.getTenantId(), null, request.getParentOrganizationId());

        OrganizationEntity entity = organizationMapper.toEntity(request);
        entity.setOrganizationCode(organizationCode);
        entity.setStatus(request.getStatus() != null ? request.getStatus() : OrganizationStatus.ACTIVE);
        return organizationMapper.toResponse(organizationRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public OrganizationResponse get(String tenantId, String id) {
        return organizationMapper.toResponse(requireOrganization(tenantId, id));
    }

    @Transactional(readOnly = true)
    public OrganizationResponse getById(String id) {
        return organizationMapper.toResponse(requireById(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<OrganizationResponse> list(String tenantId, OrganizationStatus status, String search, int page, int size) {
        return listScoped(tenantId, null, status, search, page, size);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrganizationResponse> listScoped(
            String tenantId,
            String organizationId,
            OrganizationStatus status,
            String search,
            int page,
            int size
    ) {
        Specification<OrganizationEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (StringUtils.hasText(tenantId)) {
                predicates = cb.and(predicates, cb.equal(root.get("tenantId"), tenantId));
            }
            if (StringUtils.hasText(organizationId)) {
                predicates = cb.and(predicates, cb.equal(root.get("id"), organizationId));
            }
            if (status != null) {
                predicates = cb.and(predicates, cb.equal(root.get("status"), status));
            }
            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("displayName")), pattern),
                        cb.like(cb.lower(root.get("organizationCode")), pattern)
                ));
            }
            return predicates;
        };
        Page<OrganizationEntity> result = organizationRepository.findAll(spec, PageRequest.of(page, size));
        return PageResponse.of(
                result.getContent().stream().map(organizationMapper::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements()
        );
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> listByTenant(String tenantId, String organizationId) {
        tenantService.requireTenant(tenantId);
        return organizationRepository.findByTenantId(tenantId).stream()
                .filter(organization -> !StringUtils.hasText(organizationId) || organizationId.equals(organization.getId()))
                .map(organizationMapper::toResponse)
                .toList();
    }

    @Transactional
    public OrganizationResponse update(String id, UpdateOrganizationRequest request) {
        OrganizationEntity entity = requireById(id);
        validateParent(entity.getTenantId(), entity.getId(), request.getParentOrganizationId());
        organizationMapper.updateEntity(request, entity);
        return organizationMapper.toResponse(organizationRepository.save(entity));
    }

    @Transactional
    public OrganizationResponse patchStatus(String id, PatchOrganizationStatusRequest request) {
        OrganizationEntity entity = requireById(id);
        entity.setStatus(request.getStatus());
        return organizationMapper.toResponse(organizationRepository.save(entity));
    }

    public OrganizationEntity requireById(String id) {
        return organizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", id));
    }

    public OrganizationEntity requireOrganization(String tenantId, String id) {
        return organizationRepository.findByTenantIdAndId(tenantId, id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", id));
    }

    private void validateParent(String tenantId, String organizationId, String parentOrganizationId) {
        if (!StringUtils.hasText(parentOrganizationId)) {
            return;
        }
        if (organizationId != null && organizationId.equals(parentOrganizationId)) {
            throw new BadRequestException("Organization cannot be its own parent");
        }
        OrganizationEntity parent = organizationRepository.findById(parentOrganizationId)
                .orElseThrow(() -> new BadRequestException("Parent organization was not found"));
        if (!tenantId.equals(parent.getTenantId())) {
            throw new BadRequestException("Parent organization must belong to the same tenant");
        }
    }
}
