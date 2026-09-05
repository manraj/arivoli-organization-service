package com.arivoliacademy.organization.domain.repository;

import com.arivoliacademy.organization.domain.entity.TenantEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface TenantRepository extends JpaRepository<TenantEntity, String>, JpaSpecificationExecutor<TenantEntity> {

    Optional<TenantEntity> findByTenantCodeIgnoreCase(String tenantCode);

    boolean existsByTenantCodeIgnoreCase(String tenantCode);

    boolean existsByTenantCodeIgnoreCaseAndIdNot(String tenantCode, String id);
}
