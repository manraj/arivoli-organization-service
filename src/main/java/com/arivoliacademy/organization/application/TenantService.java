package com.arivoliacademy.organization.application;

import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.core.exception.ConflictException;
import com.arivoliacademy.maan.core.exception.ResourceNotFoundException;
import com.arivoliacademy.maan.security.context.CurrentUserContext;
import com.arivoliacademy.maan.security.model.AuthenticatedUser;
import com.arivoliacademy.maan.security.role.PlatformRoles;
import com.arivoliacademy.organization.domain.entity.TenantEntity;
import com.arivoliacademy.organization.domain.enums.TenantStatus;
import com.arivoliacademy.organization.domain.repository.TenantRepository;
import com.arivoliacademy.organization.dto.request.CreateTenantRequest;
import com.arivoliacademy.organization.dto.request.PatchTenantStatusRequest;
import com.arivoliacademy.organization.dto.request.UpdateTenantRequest;
import com.arivoliacademy.organization.dto.response.TenantResponse;
import com.arivoliacademy.organization.mapper.TenantMapper;
import com.arivoliacademy.organization.util.CodeNormalizer;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;
    private final TenantMapper tenantMapper;
    private final NodeTypeService nodeTypeService;

    @Transactional
    public TenantResponse create(CreateTenantRequest request) {
        String tenantCode = CodeNormalizer.normalize(request.getTenantCode());
        if (tenantRepository.existsByTenantCodeIgnoreCase(tenantCode)) {
            throw new ConflictException("Tenant code already exists: " + tenantCode);
        }

        String businessDomainCode = nodeTypeService.requireBusinessDomain(
                StringUtils.hasText(request.getBusinessDomainCode())
                        ? request.getBusinessDomainCode()
                        : NodeTypeService.DEFAULT_BUSINESS_DOMAIN
        ).getCode();

        TenantEntity entity = tenantMapper.toEntity(request);
        entity.setTenantCode(tenantCode);
        entity.setStatus(request.getStatus() != null ? request.getStatus() : TenantStatus.ACTIVE);
        entity.setBusinessDomainCode(businessDomainCode);
        TenantEntity saved = tenantRepository.save(entity);
        nodeTypeService.applyTemplate(saved.getId(), businessDomainCode);
        return tenantMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public TenantResponse get(String id) {
        return tenantMapper.toResponse(requireTenant(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<TenantResponse> list(String tenantCode, TenantStatus status, String search, int page, int size) {
        Specification<TenantEntity> spec = buildSpec(tenantCode, status, search);
        Page<TenantEntity> result = tenantRepository.findAll(spec, PageRequest.of(page, size));
        return PageResponse.of(
                result.getContent().stream().map(tenantMapper::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements()
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<TenantResponse> listScoped(String tenantCode, TenantStatus status, String search, int page, int size) {
        AuthenticatedUser user = CurrentUserContext.getRequiredUser();
        String scopedTenantId = null;
        if (!user.hasRole(PlatformRoles.SUPER_ADMIN)) {
            scopedTenantId = user.tenantId();
            if (!StringUtils.hasText(scopedTenantId)) {
                return PageResponse.of(java.util.List.of(), page, size, 0);
            }
        }
        Specification<TenantEntity> spec = buildSpec(tenantCode, status, search);
        if (StringUtils.hasText(scopedTenantId)) {
            String tenantFilter = scopedTenantId;
            spec = spec.and((root, query, cb) -> cb.equal(root.get("id"), tenantFilter));
        }
        Page<TenantEntity> result = tenantRepository.findAll(spec, PageRequest.of(page, size));
        return PageResponse.of(
                result.getContent().stream().map(tenantMapper::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements()
        );
    }

    @Transactional
    public TenantResponse update(String id, UpdateTenantRequest request) {
        TenantEntity entity = requireTenant(id);
        tenantMapper.updateEntity(request, entity);
        return tenantMapper.toResponse(tenantRepository.save(entity));
    }

    @Transactional
    public TenantResponse patchStatus(String id, PatchTenantStatusRequest request) {
        TenantEntity entity = requireTenant(id);
        entity.setStatus(request.getStatus());
        return tenantMapper.toResponse(tenantRepository.save(entity));
    }

    public TenantEntity requireTenant(String id) {
        return tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", id));
    }

    private Specification<TenantEntity> buildSpec(String tenantCode, TenantStatus status, String search) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (StringUtils.hasText(tenantCode)) {
                predicates = cb.and(predicates, cb.equal(cb.upper(root.get("tenantCode")), CodeNormalizer.normalize(tenantCode)));
            }
            if (status != null) {
                predicates = cb.and(predicates, cb.equal(root.get("status"), status));
            }
            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates = cb.and(predicates, cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("displayName")), pattern),
                        cb.like(cb.lower(root.get("tenantCode")), pattern)
                ));
            }
            return predicates;
        };
    }
}
