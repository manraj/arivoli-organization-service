package com.arivoliacademy.organization.domain.repository;

import com.arivoliacademy.organization.domain.entity.OrganizationUnitEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface OrganizationUnitRepository extends JpaRepository<OrganizationUnitEntity, String>, JpaSpecificationExecutor<OrganizationUnitEntity> {

    Optional<OrganizationUnitEntity> findByOrganizationIdAndUnitCodeIgnoreCase(String organizationId, String unitCode);

    List<OrganizationUnitEntity> findByOrganizationId(String organizationId);

    Optional<OrganizationUnitEntity> findByTenantIdAndId(String tenantId, String id);

    boolean existsByOrganizationIdAndUnitCodeIgnoreCase(String organizationId, String unitCode);

    boolean existsByOrganizationIdAndUnitCodeIgnoreCaseAndIdNot(String organizationId, String unitCode, String id);

    boolean existsByTenantIdAndType(String tenantId, String type);
}
