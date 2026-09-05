package com.arivoliacademy.organization.application;

import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.core.exception.BadRequestException;
import com.arivoliacademy.maan.core.exception.ConflictException;
import com.arivoliacademy.maan.core.exception.ResourceNotFoundException;
import com.arivoliacademy.organization.domain.entity.OrganizationEntity;
import com.arivoliacademy.organization.domain.entity.OrganizationMemberEntity;
import com.arivoliacademy.organization.domain.entity.OrganizationUnitEntity;
import com.arivoliacademy.organization.domain.enums.OrganizationMemberStatus;
import com.arivoliacademy.organization.domain.repository.OrganizationMemberRepository;
import com.arivoliacademy.organization.dto.request.CreateOrganizationMemberRequest;
import com.arivoliacademy.organization.dto.request.UpdateOrganizationMemberRequest;
import com.arivoliacademy.organization.dto.response.OrganizationMemberResponse;
import com.arivoliacademy.organization.mapper.OrganizationMemberMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrganizationMemberService {

    private final OrganizationMemberRepository organizationMemberRepository;
    private final OrganizationMemberMapper organizationMemberMapper;
    private final OrganizationService organizationService;
    private final OrganizationUnitService organizationUnitService;
    private final TenantService tenantService;

    @Transactional
    public OrganizationMemberResponse create(CreateOrganizationMemberRequest request) {
        tenantService.requireTenant(request.getTenantId());
        OrganizationEntity organization = organizationService.requireById(request.getOrganizationId());
        if (!organization.getTenantId().equals(request.getTenantId())) {
            throw new BadRequestException("Organization does not belong to the given tenant");
        }

        if (organizationMemberRepository.existsByOrganizationIdAndUserId(request.getOrganizationId(), request.getUserId())) {
            throw new ConflictException("User is already a member of this organization");
        }

        validateUnit(request.getOrganizationId(), request.getOrganizationUnitId());

        OrganizationMemberEntity entity = organizationMemberMapper.toEntity(request);
        entity.setStatus(request.getStatus() != null ? request.getStatus() : OrganizationMemberStatus.ACTIVE);
        entity.setJoinedAt(Instant.now());
        return organizationMemberMapper.toResponse(organizationMemberRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public OrganizationMemberResponse get(String id) {
        return organizationMemberMapper.toResponse(requireById(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<OrganizationMemberResponse> list(String organizationId, String userId, String tenantId, int page, int size) {
        Specification<OrganizationMemberEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (StringUtils.hasText(organizationId)) {
                predicates = cb.and(predicates, cb.equal(root.get("organizationId"), organizationId));
            }
            if (StringUtils.hasText(userId)) {
                predicates = cb.and(predicates, cb.equal(root.get("userId"), userId));
            }
            if (StringUtils.hasText(tenantId)) {
                predicates = cb.and(predicates, cb.equal(root.get("tenantId"), tenantId));
            }
            return predicates;
        };
        Page<OrganizationMemberEntity> result = organizationMemberRepository.findAll(spec, PageRequest.of(page, size));
        return PageResponse.of(
                result.getContent().stream().map(organizationMemberMapper::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements()
        );
    }

    @Transactional
    public OrganizationMemberResponse update(String id, UpdateOrganizationMemberRequest request) {
        OrganizationMemberEntity entity = requireById(id);
        validateUnit(entity.getOrganizationId(), request.getOrganizationUnitId());
        organizationMemberMapper.updateEntity(request, entity);
        return organizationMemberMapper.toResponse(organizationMemberRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<OrganizationMemberResponse> listByOrganization(String organizationId) {
        organizationService.requireById(organizationId);
        return organizationMemberRepository.findByOrganizationId(organizationId).stream()
                .map(organizationMemberMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrganizationMemberResponse> listByUser(String userId) {
        return organizationMemberRepository.findByUserId(userId).stream()
                .map(organizationMemberMapper::toResponse)
                .toList();
    }

    private OrganizationMemberEntity requireById(String id) {
        return organizationMemberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("OrganizationMember", id));
    }

    private void validateUnit(String organizationId, String organizationUnitId) {
        if (!StringUtils.hasText(organizationUnitId)) {
            return;
        }
        OrganizationUnitEntity unit = organizationUnitService.requireById(organizationUnitId);
        if (!organizationId.equals(unit.getOrganizationId())) {
            throw new BadRequestException("Organization unit must belong to the same organization");
        }
    }
}
