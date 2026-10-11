package com.arivoliacademy.organization.application;

import com.arivoliacademy.maan.core.api.PageResponse;
import com.arivoliacademy.maan.core.exception.ConflictException;
import com.arivoliacademy.maan.core.exception.ResourceNotFoundException;
import com.arivoliacademy.organization.domain.entity.TenantApplicationEntity;
import com.arivoliacademy.organization.domain.enums.ApplicationCode;
import com.arivoliacademy.organization.domain.enums.TenantApplicationStatus;
import com.arivoliacademy.organization.domain.repository.TenantApplicationRepository;
import com.arivoliacademy.organization.dto.request.CreateTenantApplicationRequest;
import com.arivoliacademy.organization.dto.request.PatchTenantApplicationStatusRequest;
import com.arivoliacademy.organization.dto.response.TenantApplicationResponse;
import com.arivoliacademy.organization.mapper.TenantApplicationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TenantApplicationService {

    private final TenantApplicationRepository tenantApplicationRepository;
    private final TenantApplicationMapper tenantApplicationMapper;
    private final TenantService tenantService;

    @Transactional
    public TenantApplicationResponse create(CreateTenantApplicationRequest request) {
        tenantService.requireTenant(request.getTenantId());
        if (tenantApplicationRepository.existsByTenantIdAndApplicationCode(request.getTenantId(), request.getApplicationCode())) {
            throw new ConflictException("Application already enabled for tenant: " + request.getApplicationCode());
        }

        TenantApplicationStatus status = request.getStatus() != null ? request.getStatus() : TenantApplicationStatus.ENABLED;
        TenantApplicationEntity entity = tenantApplicationMapper.toEntity(request);
        entity.setStatus(status);
        applyStatusTimestamps(entity, status, true);
        return tenantApplicationMapper.toResponse(tenantApplicationRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public TenantApplicationResponse get(String id) {
        return tenantApplicationMapper.toResponse(requireApplication(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<TenantApplicationResponse> list(String tenantId, ApplicationCode applicationCode, int page, int size) {
        Specification<TenantApplicationEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (tenantId != null && !tenantId.isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.get("tenantId"), tenantId));
            }
            if (applicationCode != null) {
                predicates = cb.and(predicates, cb.equal(root.get("applicationCode"), applicationCode));
            }
            return predicates;
        };
        Page<TenantApplicationEntity> result = tenantApplicationRepository.findAll(spec, PageRequest.of(page, size));
        return PageResponse.of(
                result.getContent().stream().map(tenantApplicationMapper::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements()
        );
    }

    @Transactional
    public TenantApplicationResponse updateStatus(String id, PatchTenantApplicationStatusRequest request) {
        TenantApplicationEntity entity = requireApplication(id);
        applyStatusTimestamps(entity, request.getStatus(), false);
        entity.setStatus(request.getStatus());
        return tenantApplicationMapper.toResponse(tenantApplicationRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<TenantApplicationResponse> listByTenant(String tenantId) {
        tenantService.requireTenant(tenantId);
        return tenantApplicationRepository.findByTenantId(tenantId).stream()
                .map(tenantApplicationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationCode> listEnabledCodes(String tenantId) {
        return tenantApplicationRepository.findByTenantId(tenantId).stream()
                .filter(application -> application.getStatus() == TenantApplicationStatus.ENABLED)
                .map(TenantApplicationEntity::getApplicationCode)
                .sorted()
                .toList();
    }

    private TenantApplicationEntity requireApplication(String id) {
        return tenantApplicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TenantApplication", id));
    }

    private void applyStatusTimestamps(TenantApplicationEntity entity, TenantApplicationStatus status, boolean creating) {
        Instant now = Instant.now();
        if (status == TenantApplicationStatus.ENABLED) {
            entity.setEnabledAt(now);
            if (!creating) {
                entity.setDisabledAt(null);
            }
        } else if (status == TenantApplicationStatus.DISABLED) {
            entity.setDisabledAt(now);
        }
    }
}
