package com.arivoliacademy.organization.application;

import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.core.exception.BadRequestException;
import com.arivoliacademy.maan.core.exception.ConflictException;
import com.arivoliacademy.maan.core.exception.ResourceNotFoundException;
import com.arivoliacademy.organization.domain.entity.OrganizationEntity;
import com.arivoliacademy.organization.domain.entity.OrganizationUnitEntity;
import com.arivoliacademy.organization.domain.enums.OrganizationUnitStatus;
import com.arivoliacademy.organization.domain.repository.OrganizationUnitRepository;
import com.arivoliacademy.organization.dto.request.CreateOrganizationUnitRequest;
import com.arivoliacademy.organization.dto.request.UpdateOrganizationUnitRequest;
import com.arivoliacademy.organization.dto.response.OrganizationUnitResponse;
import com.arivoliacademy.organization.dto.response.OrganizationUnitTreeResponse;
import com.arivoliacademy.organization.mapper.OrganizationUnitMapper;
import com.arivoliacademy.organization.util.CodeNormalizer;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrganizationUnitService {

    private final OrganizationUnitRepository organizationUnitRepository;
    private final OrganizationUnitMapper organizationUnitMapper;
    private final OrganizationService organizationService;
    private final TenantService tenantService;

    @Transactional
    public OrganizationUnitResponse create(CreateOrganizationUnitRequest request) {
        tenantService.requireTenant(request.getTenantId());
        OrganizationEntity organization = organizationService.requireById(request.getOrganizationId());
        if (!organization.getTenantId().equals(request.getTenantId())) {
            throw new BadRequestException("Organization does not belong to the given tenant");
        }

        String unitCode = CodeNormalizer.normalize(request.getUnitCode());
        if (organizationUnitRepository.existsByOrganizationIdAndUnitCodeIgnoreCase(request.getOrganizationId(), unitCode)) {
            throw new ConflictException("Unit code already exists for organization: " + unitCode);
        }

        validateParentUnit(request.getOrganizationId(), null, request.getParentUnitId());

        OrganizationUnitEntity entity = organizationUnitMapper.toEntity(request);
        entity.setUnitCode(unitCode);
        entity.setStatus(request.getStatus() != null ? request.getStatus() : OrganizationUnitStatus.ACTIVE);
        return organizationUnitMapper.toResponse(organizationUnitRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public OrganizationUnitResponse get(String id) {
        return organizationUnitMapper.toResponse(requireById(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<OrganizationUnitResponse> list(String organizationId, String tenantId, int page, int size) {
        Specification<OrganizationUnitEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (StringUtils.hasText(organizationId)) {
                predicates = cb.and(predicates, cb.equal(root.get("organizationId"), organizationId));
            }
            if (StringUtils.hasText(tenantId)) {
                predicates = cb.and(predicates, cb.equal(root.get("tenantId"), tenantId));
            }
            return predicates;
        };
        Page<OrganizationUnitEntity> result = organizationUnitRepository.findAll(spec, PageRequest.of(page, size));
        return PageResponse.of(
                result.getContent().stream().map(organizationUnitMapper::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements()
        );
    }

    @Transactional
    public OrganizationUnitResponse update(String id, UpdateOrganizationUnitRequest request) {
        OrganizationUnitEntity entity = requireById(id);
        validateParentUnit(entity.getOrganizationId(), entity.getId(), request.getParentUnitId());
        organizationUnitMapper.updateEntity(request, entity);
        return organizationUnitMapper.toResponse(organizationUnitRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<OrganizationUnitResponse> listByOrganization(String organizationId) {
        organizationService.requireById(organizationId);
        return organizationUnitRepository.findByOrganizationId(organizationId).stream()
                .map(organizationUnitMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrganizationUnitTreeResponse> tree(String organizationId) {
        organizationService.requireById(organizationId);
        List<OrganizationUnitEntity> units = organizationUnitRepository.findByOrganizationId(organizationId);

        Map<String, OrganizationUnitTreeResponse> nodes = new HashMap<>();
        for (OrganizationUnitEntity unit : units) {
            OrganizationUnitTreeResponse node = organizationUnitMapper.toTreeNode(unit);
            node.setChildren(new ArrayList<>());
            nodes.put(unit.getId(), node);
        }

        List<OrganizationUnitTreeResponse> roots = new ArrayList<>();
        for (OrganizationUnitEntity unit : units) {
            OrganizationUnitTreeResponse node = nodes.get(unit.getId());
            if (!StringUtils.hasText(unit.getParentUnitId())) {
                roots.add(node);
            } else {
                OrganizationUnitTreeResponse parent = nodes.get(unit.getParentUnitId());
                if (parent != null) {
                    parent.getChildren().add(node);
                } else {
                    roots.add(node);
                }
            }
        }
        return roots;
    }

    public OrganizationUnitEntity requireById(String id) {
        return organizationUnitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrganizationUnit", id));
    }

    private void validateParentUnit(String organizationId, String unitId, String parentUnitId) {
        if (!StringUtils.hasText(parentUnitId)) {
            return;
        }
        if (unitId != null && unitId.equals(parentUnitId)) {
            throw new BadRequestException("Organization unit cannot be its own parent");
        }
        OrganizationUnitEntity parent = organizationUnitRepository.findById(parentUnitId)
                .orElseThrow(() -> new BadRequestException("Parent organization unit was not found"));
        if (!organizationId.equals(parent.getOrganizationId())) {
            throw new BadRequestException("Parent unit must belong to the same organization");
        }
    }
}
