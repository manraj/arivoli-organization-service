package com.arivoliacademy.organization.application;

import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.core.exception.BadRequestException;
import com.arivoliacademy.maan.core.exception.ConflictException;
import com.arivoliacademy.maan.core.exception.ResourceNotFoundException;
import com.arivoliacademy.organization.domain.entity.OrganizationEntity;
import com.arivoliacademy.organization.domain.entity.OrganizationUnitEntity;
import com.arivoliacademy.organization.domain.enums.NodeLevel;
import com.arivoliacademy.organization.domain.enums.OrganizationUnitStatus;
import com.arivoliacademy.organization.domain.repository.LocationRepository;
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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrganizationUnitService {

    private final OrganizationUnitRepository organizationUnitRepository;
    private final OrganizationUnitMapper organizationUnitMapper;
    private final OrganizationService organizationService;
    private final TenantService tenantService;
    private final NodeTypeService nodeTypeService;
    private final LocationRepository locationRepository;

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
        validateLocation(request.getOrganizationId(), request.getLocationId());
        String type = nodeTypeService.requireAllowedType(request.getTenantId(), request.getType(), NodeLevel.ORGANIZATION_UNIT);

        OrganizationUnitEntity entity = organizationUnitMapper.toEntity(request);
        entity.setUnitCode(unitCode);
        entity.setType(type);
        entity.setStatus(request.getStatus() != null ? request.getStatus() : OrganizationUnitStatus.ACTIVE);
        return organizationUnitMapper.toResponse(organizationUnitRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public OrganizationUnitResponse get(String id) {
        return organizationUnitMapper.toResponse(requireById(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<OrganizationUnitResponse> list(String organizationId, String tenantId, int page, int size) {
        return list(organizationId, null, tenantId, page, size);
    }

    /**
     * Lists units; when {@code withinUnitId} is set, only that unit and the units beneath it.
     */
    @Transactional(readOnly = true)
    public PageResponse<OrganizationUnitResponse> list(
            String organizationId,
            String withinUnitId,
            String tenantId,
            int page,
            int size
    ) {
        Set<String> subtreeIds = StringUtils.hasText(withinUnitId) ? subtreeIds(withinUnitId) : null;
        Specification<OrganizationUnitEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (StringUtils.hasText(organizationId)) {
                predicates = cb.and(predicates, cb.equal(root.get("organizationId"), organizationId));
            }
            if (StringUtils.hasText(tenantId)) {
                predicates = cb.and(predicates, cb.equal(root.get("tenantId"), tenantId));
            }
            if (subtreeIds != null) {
                predicates = cb.and(predicates, subtreeIds.isEmpty() ? cb.disjunction() : root.get("id").in(subtreeIds));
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
        validateLocation(entity.getOrganizationId(), request.getLocationId());
        String type = nodeTypeService.requireAllowedType(entity.getTenantId(), request.getType(), NodeLevel.ORGANIZATION_UNIT);
        organizationUnitMapper.updateEntity(request, entity);
        entity.setType(type);
        return organizationUnitMapper.toResponse(organizationUnitRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<OrganizationUnitResponse> listByOrganization(String organizationId, String withinUnitId) {
        organizationService.requireById(organizationId);
        return unitsWithin(organizationId, withinUnitId).stream()
                .map(organizationUnitMapper::toResponse)
                .toList();
    }

    /** Unit tree of the organization; rooted at {@code withinUnitId} when set. */
    @Transactional(readOnly = true)
    public List<OrganizationUnitTreeResponse> tree(String organizationId, String withinUnitId) {
        organizationService.requireById(organizationId);
        List<OrganizationUnitEntity> units = unitsWithin(organizationId, withinUnitId);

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

    private List<OrganizationUnitEntity> unitsWithin(String organizationId, String withinUnitId) {
        List<OrganizationUnitEntity> units = organizationUnitRepository.findByOrganizationId(organizationId);
        if (!StringUtils.hasText(withinUnitId)) {
            return units;
        }
        Set<String> subtree = subtreeIds(units, withinUnitId);
        return units.stream().filter(unit -> subtree.contains(unit.getId())).toList();
    }

    private Set<String> subtreeIds(String unitId) {
        return organizationUnitRepository.findById(unitId)
                .map(unit -> subtreeIds(organizationUnitRepository.findByOrganizationId(unit.getOrganizationId()), unitId))
                .orElseGet(Set::of);
    }

    private static Set<String> subtreeIds(List<OrganizationUnitEntity> organizationUnits, String rootUnitId) {
        Map<String, List<String>> childrenByParent = new HashMap<>();
        for (OrganizationUnitEntity unit : organizationUnits) {
            if (StringUtils.hasText(unit.getParentUnitId())) {
                childrenByParent.computeIfAbsent(unit.getParentUnitId(), parent -> new ArrayList<>()).add(unit.getId());
            }
        }
        Set<String> subtree = new HashSet<>();
        if (organizationUnits.stream().noneMatch(unit -> unit.getId().equals(rootUnitId))) {
            return subtree;
        }
        Deque<String> pending = new ArrayDeque<>(List.of(rootUnitId));
        while (!pending.isEmpty()) {
            String id = pending.pop();
            if (subtree.add(id)) {
                pending.addAll(childrenByParent.getOrDefault(id, List.of()));
            }
        }
        return subtree;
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

    private void validateLocation(String organizationId, String locationId) {
        if (!StringUtils.hasText(locationId)) {
            return;
        }
        boolean sameOrganization = locationRepository.findById(locationId)
                .map(location -> organizationId.equals(location.getOrganizationId()))
                .orElse(false);
        if (!sameOrganization) {
            throw new BadRequestException("Location must belong to the same organization");
        }
    }
}
