package com.arivoliacademy.organization.application;

import com.arivoliacademy.organization.domain.repository.OrganizationRepository;
import com.arivoliacademy.organization.domain.repository.OrganizationUnitRepository;
import com.arivoliacademy.organization.domain.repository.TenantRepository;
import com.arivoliacademy.organization.dto.request.ScopeDirectoryLookupRequest;
import com.arivoliacademy.organization.dto.response.ScopeDirectoryEntry;
import com.arivoliacademy.organization.dto.response.ScopeDirectoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

/**
 * Names and parent ids of tenants, organizations and units, used to label and validate the
 * caller's access levels. Only identifiers, names and status are exposed.
 */
@Service
@RequiredArgsConstructor
public class ScopeDirectoryService {

    private final TenantRepository tenantRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationUnitRepository organizationUnitRepository;

    @Transactional(readOnly = true)
    public ScopeDirectoryResponse lookup(ScopeDirectoryLookupRequest request) {
        return ScopeDirectoryResponse.builder()
                .tenants(tenantRepository.findAllById(distinctIds(request.getTenantIds())).stream()
                        .map(tenant -> ScopeDirectoryEntry.builder()
                                .id(tenant.getId())
                                .name(preferredName(tenant.getDisplayName(), tenant.getName()))
                                .tenantId(tenant.getId())
                                .status(tenant.getStatus().name())
                                .build())
                        .toList())
                .organizations(organizationRepository.findAllById(distinctIds(request.getOrganizationIds())).stream()
                        .map(organization -> ScopeDirectoryEntry.builder()
                                .id(organization.getId())
                                .name(preferredName(organization.getDisplayName(), organization.getName()))
                                .tenantId(organization.getTenantId())
                                .organizationId(organization.getId())
                                .status(organization.getStatus().name())
                                .build())
                        .toList())
                .organizationUnits(organizationUnitRepository.findAllById(distinctIds(request.getOrganizationUnitIds()))
                        .stream()
                        .map(unit -> ScopeDirectoryEntry.builder()
                                .id(unit.getId())
                                .name(unit.getName())
                                .tenantId(unit.getTenantId())
                                .organizationId(unit.getOrganizationId())
                                .status(unit.getStatus().name())
                                .build())
                        .toList())
                .build();
    }

    private static List<String> distinctIds(List<String> ids) {
        if (ids == null) {
            return List.of();
        }
        return ids.stream().filter(Objects::nonNull).filter(StringUtils::hasText).distinct().toList();
    }

    private static String preferredName(String displayName, String name) {
        return StringUtils.hasText(displayName) ? displayName : name;
    }
}
