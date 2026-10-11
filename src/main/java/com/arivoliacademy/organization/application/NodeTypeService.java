package com.arivoliacademy.organization.application;

import com.arivoliacademy.maan.core.exception.BadRequestException;
import com.arivoliacademy.maan.core.exception.ConflictException;
import com.arivoliacademy.maan.core.exception.ResourceNotFoundException;
import com.arivoliacademy.organization.domain.entity.BusinessDomainEntity;
import com.arivoliacademy.organization.domain.entity.NodeTypeEntity;
import com.arivoliacademy.organization.domain.entity.TenantEntity;
import com.arivoliacademy.organization.domain.entity.TenantNodeTypeEntity;
import com.arivoliacademy.organization.domain.enums.NodeLevel;
import com.arivoliacademy.organization.domain.repository.BusinessDomainRepository;
import com.arivoliacademy.organization.domain.repository.NodeTypeRepository;
import com.arivoliacademy.organization.domain.repository.OrganizationRepository;
import com.arivoliacademy.organization.domain.repository.OrganizationUnitRepository;
import com.arivoliacademy.organization.domain.repository.TenantNodeTypeRepository;
import com.arivoliacademy.organization.domain.repository.TenantRepository;
import com.arivoliacademy.organization.dto.request.UpdateTenantConfigurationRequest;
import com.arivoliacademy.organization.dto.response.BusinessDomainResponse;
import com.arivoliacademy.organization.dto.response.NodeTypeResponse;
import com.arivoliacademy.organization.dto.response.TenantConfigurationResponse;
import com.arivoliacademy.organization.dto.response.TenantNodeTypeResponse;
import com.arivoliacademy.organization.util.CodeNormalizer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Platform catalog of business domains and node types, and each tenant's allowed types (D-10).
 */
@Service
@RequiredArgsConstructor
public class NodeTypeService {

    public static final String DEFAULT_BUSINESS_DOMAIN = "GENERAL";

    private final BusinessDomainRepository businessDomainRepository;
    private final NodeTypeRepository nodeTypeRepository;
    private final TenantNodeTypeRepository tenantNodeTypeRepository;
    private final TenantRepository tenantRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationUnitRepository organizationUnitRepository;

    @Transactional(readOnly = true)
    public List<BusinessDomainResponse> listBusinessDomains() {
        return businessDomainRepository.findAllByOrderBySortOrderAsc().stream()
                .map(domain -> BusinessDomainResponse.builder()
                        .code(domain.getCode())
                        .name(domain.getName())
                        .description(domain.getDescription())
                        .typeCodes(domain.getTypeCodes().stream().sorted().toList())
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NodeTypeResponse> listNodeTypes() {
        return nodeTypeRepository.findAllByOrderByLevelAscSortOrderAsc().stream()
                .map(type -> NodeTypeResponse.builder()
                        .code(type.getCode())
                        .level(type.getLevel())
                        .name(type.getName())
                        .pluralName(type.getPluralName())
                        .capabilities(type.getCapabilities().stream().sorted().toList())
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public TenantConfigurationResponse getConfiguration(String tenantId) {
        return toConfiguration(requireTenant(tenantId));
    }

    @Transactional
    public TenantConfigurationResponse updateConfiguration(String tenantId, UpdateTenantConfigurationRequest request) {
        TenantEntity tenant = requireTenant(tenantId);
        BusinessDomainEntity domain = requireBusinessDomain(request.getBusinessDomainCode());
        List<UpdateTenantConfigurationRequest.AllowedType> requested = request.getTypes() != null
                ? request.getTypes()
                : templateOf(domain);

        Map<String, UpdateTenantConfigurationRequest.AllowedType> requestedByCode = new LinkedHashMap<>();
        for (UpdateTenantConfigurationRequest.AllowedType type : requested) {
            String code = CodeNormalizer.normalize(type.getTypeCode());
            if (requestedByCode.putIfAbsent(code, type) != null) {
                throw new BadRequestException("Type listed more than once: " + code);
            }
        }
        Map<String, NodeTypeEntity> catalog = catalogByCode();
        requestedByCode.keySet().stream()
                .filter(code -> !catalog.containsKey(code))
                .findFirst()
                .ifPresent(code -> {
                    throw new BadRequestException("Unknown type: " + code);
                });

        Map<String, TenantNodeTypeEntity> existingByCode = tenantNodeTypeRepository.findByTenantId(tenantId).stream()
                .collect(Collectors.toMap(TenantNodeTypeEntity::getTypeCode, Function.identity()));
        for (TenantNodeTypeEntity existing : existingByCode.values()) {
            if (!requestedByCode.containsKey(existing.getTypeCode())) {
                requireNotInUse(tenantId, catalog.get(existing.getTypeCode()));
                tenantNodeTypeRepository.delete(existing);
            }
        }
        requestedByCode.forEach((code, type) -> {
            TenantNodeTypeEntity entity = existingByCode.getOrDefault(
                    code,
                    TenantNodeTypeEntity.builder().tenantId(tenantId).typeCode(code).build()
            );
            entity.setLabel(trimToNull(type.getLabel()));
            entity.setPluralLabel(trimToNull(type.getPluralLabel()));
            tenantNodeTypeRepository.save(entity);
        });

        tenant.setBusinessDomainCode(domain.getCode());
        tenantRepository.save(tenant);
        tenantNodeTypeRepository.flush();
        return toConfiguration(tenant);
    }

    /**
     * Gives a newly created tenant the domain's starter types.
     */
    @Transactional
    public void applyTemplate(String tenantId, String businessDomainCode) {
        BusinessDomainEntity domain = requireBusinessDomain(businessDomainCode);
        domain.getTypeCodes().forEach(code -> tenantNodeTypeRepository.save(
                TenantNodeTypeEntity.builder().tenantId(tenantId).typeCode(code).build()
        ));
    }

    public BusinessDomainEntity requireBusinessDomain(String code) {
        if (!StringUtils.hasText(code)) {
            throw new BadRequestException("Business domain is required");
        }
        return businessDomainRepository.findById(CodeNormalizer.normalize(code))
                .orElseThrow(() -> new BadRequestException("Unknown business domain: " + code));
    }

    /**
     * Returns the normalized type code, or rejects one that is not among the tenant's allowed types at this level.
     */
    @Transactional(readOnly = true)
    public String requireAllowedType(String tenantId, String typeCode, NodeLevel level) {
        String code = CodeNormalizer.normalize(typeCode);
        boolean allowed = code != null
                && nodeTypeRepository.findById(code).filter(type -> type.getLevel() == level).isPresent()
                && tenantNodeTypeRepository.existsByTenantIdAndTypeCode(tenantId, code);
        if (!allowed) {
            throw new BadRequestException("Type '" + typeCode + "' is not available for this tenant");
        }
        return code;
    }

    private void requireNotInUse(String tenantId, NodeTypeEntity type) {
        boolean inUse = type.getLevel() == NodeLevel.ORGANIZATION
                ? organizationRepository.existsByTenantIdAndType(tenantId, type.getCode())
                : organizationUnitRepository.existsByTenantIdAndType(tenantId, type.getCode());
        if (inUse) {
            throw new ConflictException("Type " + type.getCode() + " is in use and cannot be removed");
        }
    }

    private TenantConfigurationResponse toConfiguration(TenantEntity tenant) {
        Map<String, NodeTypeEntity> catalog = catalogByCode();
        List<TenantNodeTypeResponse> types = tenantNodeTypeRepository.findByTenantId(tenant.getId()).stream()
                .map(allowed -> toTenantType(allowed, catalog.get(allowed.getTypeCode())))
                .sorted(Comparator.comparing(TenantNodeTypeResponse::getLevel)
                        .thenComparing(response -> catalog.get(response.getTypeCode()).getSortOrder()))
                .toList();
        return TenantConfigurationResponse.builder()
                .tenantId(tenant.getId())
                .businessDomainCode(tenant.getBusinessDomainCode())
                .types(types)
                .build();
    }

    private TenantNodeTypeResponse toTenantType(TenantNodeTypeEntity allowed, NodeTypeEntity type) {
        return TenantNodeTypeResponse.builder()
                .typeCode(type.getCode())
                .level(type.getLevel())
                .name(StringUtils.hasText(allowed.getLabel()) ? allowed.getLabel() : type.getName())
                .pluralName(StringUtils.hasText(allowed.getPluralLabel()) ? allowed.getPluralLabel() : type.getPluralName())
                .label(allowed.getLabel())
                .pluralLabel(allowed.getPluralLabel())
                .capabilities(type.getCapabilities().stream().sorted().toList())
                .build();
    }

    private List<UpdateTenantConfigurationRequest.AllowedType> templateOf(BusinessDomainEntity domain) {
        return domain.getTypeCodes().stream()
                .map(code -> UpdateTenantConfigurationRequest.AllowedType.builder().typeCode(code).build())
                .toList();
    }

    private Map<String, NodeTypeEntity> catalogByCode() {
        return nodeTypeRepository.findAll().stream()
                .collect(Collectors.toMap(NodeTypeEntity::getCode, Function.identity()));
    }

    private TenantEntity requireTenant(String tenantId) {
        return tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", tenantId));
    }

    private static String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
