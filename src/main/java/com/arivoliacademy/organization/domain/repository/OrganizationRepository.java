package com.arivoliacademy.organization.domain.repository;

import com.arivoliacademy.organization.domain.entity.OrganizationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<OrganizationEntity, String>, JpaSpecificationExecutor<OrganizationEntity> {

    Optional<OrganizationEntity> findByTenantIdAndOrganizationCodeIgnoreCase(String tenantId, String organizationCode);

    Optional<OrganizationEntity> findByTenantIdAndId(String tenantId, String id);

    boolean existsByTenantIdAndOrganizationCodeIgnoreCase(String tenantId, String organizationCode);

    boolean existsByTenantIdAndOrganizationCodeIgnoreCaseAndIdNot(String tenantId, String organizationCode, String id);

    List<OrganizationEntity> findByTenantId(String tenantId);

    boolean existsByTenantIdAndType(String tenantId, String type);
}
